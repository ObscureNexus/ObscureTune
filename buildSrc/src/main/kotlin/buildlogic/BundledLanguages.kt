package buildlogic

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/** Derives the bundled UI languages from the `values-*` resource directories, so no language list is hardcoded. */
object BundledLanguages {
    private val regionQualifier = Regex("-r(?=[A-Z]{2}(?:$|-))")

    /** Sorted, distinct BCP 47 tags of every `values-*` directory whose `strings.xml` holds at least one string or plural. */
    fun tags(composeResources: File): List<String> {
        val parser =
            DocumentBuilderFactory
                .newInstance()
                .apply { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
                .newDocumentBuilder()
        return composeResources
            .listFiles()
            .orEmpty()
            .asSequence()
            .filter { it.isDirectory && it.name.startsWith("values-") && it.name != "values-xml" }
            .filter { directory ->
                val catalog = File(directory, "strings.xml").takeIf(File::isFile) ?: return@filter false
                val root = parser.parse(catalog).documentElement
                root.getElementsByTagName("string").length > 0 || root.getElementsByTagName("plurals").length > 0
            }.map { toLanguageTag(it.name.removePrefix("values-")) }
            .filter { it.isNotBlank() && it != "und" }
            .distinct()
            .sorted()
            .toList()
    }

    /** Converts an Android resource qualifier such as `pt-rBR` or `b+sr+Latn` to a BCP 47 tag. */
    fun toLanguageTag(qualifier: String): String {
        val languageTag =
            if (qualifier.startsWith("b+")) {
                qualifier.removePrefix("b+").replace('+', '-')
            } else {
                qualifier.replace(regionQualifier, "-")
            }
        return Locale.forLanguageTag(languageTag).toLanguageTag()
    }
}

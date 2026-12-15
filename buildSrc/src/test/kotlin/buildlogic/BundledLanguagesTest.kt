package buildlogic

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BundledLanguagesTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private fun catalog(
        directory: String,
        body: String,
    ) {
        val folder = temporary.newFolder(directory)
        java.io.File(folder, "strings.xml").writeText("<resources>$body</resources>")
    }

    @Test
    fun readsQualifiersFromResourceDirectories() {
        catalog("values", "<string name=\"a\">A</string>")
        catalog("values-de", "<string name=\"a\">A</string>")
        catalog("values-pt-rBR", "<plurals name=\"p\"><item quantity=\"one\">1</item></plurals>")
        catalog("values-b+sr+Latn", "<string name=\"a\">A</string>")
        catalog("values-fr", "")
        catalog("values-xml", "<string name=\"a\">A</string>")

        assertEquals(listOf("de", "pt-BR", "sr-Latn"), BundledLanguages.tags(temporary.root))
    }
}

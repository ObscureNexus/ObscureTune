package com.metrolist.shared.utils

/** Removes combining marks so that "iné" becomes "ine". */
internal expect fun String.withoutDiacritics(): String

/** Case-insensitive containment that treats accented and plain letters as equal, so "ine" finds "iné kafe". */
internal fun String.containsIgnoringDiacritics(term: String): Boolean =
    contains(term, ignoreCase = true) || withoutDiacritics().contains(term.withoutDiacritics(), ignoreCase = true)

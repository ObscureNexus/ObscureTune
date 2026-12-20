package com.metrolist.shared.utils

import java.text.Normalizer

private val combiningMarks = Regex("\\p{Mn}+")

internal actual fun String.withoutDiacritics(): String = Normalizer.normalize(this, Normalizer.Form.NFD).replace(combiningMarks, "")

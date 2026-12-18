/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.theme_color_accent
import com.metrolist.shared.generated.resources.theme_color_accent_alt
import com.metrolist.shared.generated.resources.theme_color_background
import com.metrolist.shared.generated.resources.theme_color_border
import com.metrolist.shared.generated.resources.theme_color_brightness
import com.metrolist.shared.generated.resources.theme_color_error
import com.metrolist.shared.generated.resources.theme_color_hue
import com.metrolist.shared.generated.resources.theme_color_layer01
import com.metrolist.shared.generated.resources.theme_color_layer02
import com.metrolist.shared.generated.resources.theme_color_layer03
import com.metrolist.shared.generated.resources.theme_color_saturation
import com.metrolist.shared.generated.resources.theme_color_text
import com.metrolist.shared.generated.resources.theme_color_text_secondary
import com.metrolist.shared.generated.resources.theme_colors
import com.metrolist.shared.generated.resources.theme_colors_desc
import com.metrolist.shared.generated.resources.theme_colors_hide
import com.metrolist.shared.generated.resources.theme_colors_reset
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.ThemeMode
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource

/**
 * The colours of a flat theme that the user can change, stored per theme as JSON in the settings
 * ([Settings.themeColorOverrides]): theme name to (colour key to ARGB). Whatever is not stored keeps the colour of the theme.
 */
object AhuThemeColors {
    /** The editable colours, in the order of the editor. The text on the accent follows the accent by itself. */
    val KEYS = listOf("background", "layer01", "layer02", "layer03", "border", "text", "textSecondary", "accent", "accentAlt", "error")

    /** Set by the host: the colours (ARGB) of a theme as it ships; empty for a theme that cannot be edited. */
    var defaults: (ThemeMode) -> Map<String, Long> = { emptyMap() }

    private val json = Json { ignoreUnknownKeys = true }

    fun editable(mode: ThemeMode): Boolean = defaults(mode).isNotEmpty()

    private fun all(): Map<String, Map<String, Long>> =
        runCatching { json.decodeFromString<Map<String, Map<String, Long>>>(Settings.shared.themeColorOverrides.ifBlank { "{}" }) }
            .getOrDefault(emptyMap())

    /** The colours the user changed in [mode]. */
    fun overrides(mode: ThemeMode): Map<String, Long> = all()[mode.name].orEmpty()

    fun set(
        mode: ThemeMode,
        key: String,
        argb: Long?,
    ) {
        val updated = overrides(mode).toMutableMap()
        if (argb == null) updated.remove(key) else updated[key] = argb
        write(mode, updated)
    }

    fun reset(mode: ThemeMode) = write(mode, emptyMap())

    private fun write(
        mode: ThemeMode,
        colours: Map<String, Long>,
    ) {
        val everything = all().toMutableMap()
        if (colours.isEmpty()) everything.remove(mode.name) else everything[mode.name] = colours
        Settings.shared.themeColorOverrides = if (everything.isEmpty()) "" else json.encodeToString(everything)
    }

    /** "#RRGGBB" or "#AARRGGBB" (the # is optional) as an opaque ARGB value; null when the text is not a colour. */
    fun parse(text: String): Long? {
        val digits = text.trim().removePrefix("#")
        if (digits.length != 6 && digits.length != 8) return null
        val value = digits.toLongOrNull(16) ?: return null
        return if (digits.length == 6) 0xFF000000L or value else value
    }

    fun format(argb: Long): String = "#" + (argb and 0xFFFFFFL).toString(16).padStart(6, '0').uppercase()
}

/** Inline editor: one row per colour with a swatch and the hex value; a valid value applies at once. */
@Composable
fun AhuThemeColorsEditor(mode: ThemeMode) {
    var open by remember { mutableStateOf(false) }
    val defaults = AhuThemeColors.defaults(mode)
    val changed = AhuThemeColors.overrides(mode)
    val labels =
        mapOf(
            "background" to stringResource(Res.string.theme_color_background),
            "layer01" to stringResource(Res.string.theme_color_layer01),
            "layer02" to stringResource(Res.string.theme_color_layer02),
            "layer03" to stringResource(Res.string.theme_color_layer03),
            "border" to stringResource(Res.string.theme_color_border),
            "text" to stringResource(Res.string.theme_color_text),
            "textSecondary" to stringResource(Res.string.theme_color_text_secondary),
            "accent" to stringResource(Res.string.theme_color_accent),
            "accentAlt" to stringResource(Res.string.theme_color_accent_alt),
            "error" to stringResource(Res.string.theme_color_error),
        )
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.theme_colors),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (!open) {
            Text(
                stringResource(Res.string.theme_colors_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AhuThemeColors.KEYS.forEach { key ->
                val argb = changed[key] ?: defaults[key] ?: return@forEach
                Box(Modifier.size(22.dp).background(Color(argb.toInt())).border(1.dp, MaterialTheme.colorScheme.outline))
            }
        }
        if (open) {
            AhuThemeColors.KEYS.forEach { key ->
                val current = changed[key] ?: defaults[key] ?: return@forEach
                ColorRow(
                    label = labels.getValue(key),
                    argb = current,
                    isChanged = key in changed,
                    onChange = { AhuThemeColors.set(mode, key, it) },
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { AhuThemeColors.reset(mode) }, enabled = changed.isNotEmpty(), shapes = ahuButtonShapes()) {
                    Text(stringResource(Res.string.theme_colors_reset))
                }
                TextButton(onClick = { open = false }, shapes = ahuButtonShapes()) {
                    Text(stringResource(Res.string.theme_colors_hide))
                }
            }
        }
    }
}

@Composable
private fun ColorRow(
    label: String,
    argb: Long,
    isChanged: Boolean,
    onChange: (Long) -> Unit,
) {
    var text by remember(argb) { mutableStateOf(AhuThemeColors.format(argb)) }
    var picking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(Color(argb.toInt()))
                    .border(
                        if (isChanged || picking) 2.dp else 1.dp,
                        if (isChanged || picking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ).clickable { picking = !picking }
                    .semantics { contentDescription = label },
            )
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            OutlinedTextField(
                value = text,
                onValueChange = { value ->
                    text = value.take(9)
                    AhuThemeColors.parse(value)?.let(onChange)
                },
                singleLine = true,
                isError = AhuThemeColors.parse(text) == null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.weight(1f),
            )
        }
        if (picking) ColorPicker(argb = argb, onChange = onChange)
    }
}

/** Hue, saturation and brightness sliders for one colour; every move applies at once. */
@Composable
private fun ColorPicker(
    argb: Long,
    onChange: (Long) -> Unit,
) {
    val initial = remember(argb) { toHsv(argb) }
    var hue by remember { mutableFloatStateOf(initial[0]) }
    var saturation by remember { mutableFloatStateOf(initial[1]) }
    var brightness by remember { mutableFloatStateOf(initial[2]) }
    // Grey and black carry no hue; keep the last one while the sliders move.
    LaunchedEffect(argb) {
        val hsv = toHsv(argb)
        if (hsv[1] > 0f && hsv[2] > 0f) hue = hsv[0]
        saturation = hsv[1]
        brightness = hsv[2]
    }

    fun apply() = onChange(0xFF000000L or (Color.hsv(hue, saturation, brightness).toArgb().toLong() and 0xFFFFFFL))
    Column(Modifier.fillMaxWidth()) {
        PickerSlider(stringResource(Res.string.theme_color_hue), hue / 360f) {
            hue = it * 360f
            apply()
        }
        PickerSlider(stringResource(Res.string.theme_color_saturation), saturation) {
            saturation = it
            apply()
        }
        PickerSlider(stringResource(Res.string.theme_color_brightness), brightness) {
            brightness = it
            apply()
        }
    }
}

@Composable
private fun PickerSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp),
        )
        Slider(value = value.coerceIn(0f, 1f), onValueChange = onValueChange, modifier = Modifier.weight(1f))
    }
}

/** Hue (0 to 360), saturation and brightness (0 to 1) of an ARGB colour. */
private fun toHsv(argb: Long): FloatArray {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val delta = max - minOf(r, g, b)
    val hue =
        when {
            delta == 0f -> 0f
            max == r -> 60f * (((g - b) / delta) % 6f)
            max == g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }.let { if (it < 0f) it + 360f else it }
    return floatArrayOf(hue, if (max == 0f) 0f else delta / max, max)
}

/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_queue_jump_to_current
import com.metrolist.shared.generated.resources.ahu_queue_search_hint
import com.metrolist.shared.generated.resources.ahu_queue_search_results
import com.metrolist.shared.generated.resources.clear_search
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.QueueTrack
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val SCORE_MATCH = 10
private const val SCORE_CONSECUTIVE = 15
private const val SCORE_WORD_START = 20
private const val SCORE_GAP = -1

private val ACCENT_GROUPS =
    mapOf(
        'a' to "àáâãäåāą",
        'c' to "çćč",
        'd' to "ď",
        'e' to "èéêëēęě",
        'g' to "ğ",
        'i' to "ìíîïīı",
        'l' to "ł",
        'n' to "ñńň",
        'o' to "òóôõöøōő",
        'r' to "ř",
        's' to "śšş",
        't' to "ť",
        'u' to "ùúûüūůű",
        'y' to "ýÿ",
        'z' to "źżž",
    )
private val ACCENT_TO_PLAIN: Map<Char, Char> = ACCENT_GROUPS.flatMap { (plain, accented) -> accented.map { it to plain } }.toMap()

/** Replaces accented Latin letters by their plain form, one character for one character, so positions stay valid. */
internal fun foldAccents(text: String): String =
    buildString(text.length) {
        for (c in text) append(ACCENT_TO_PLAIN[c] ?: c)
    }

/**
 * Subsequence match like a fuzzy finder: the characters of [query] must appear in [text] in order, not
 * necessarily next to each other. Consecutive hits and hits at the start of a word score higher.
 * Returns null when [query] does not match.
 */
internal fun fuzzyScore(
    query: String,
    text: String,
): Int? {
    val q = foldAccents(query.trim().lowercase())
    val t = foldAccents(text.lowercase())
    if (q.isEmpty()) return 0
    var score = 0
    var from = 0
    var previous = -2
    for (c in q) {
        val index = t.indexOf(c, from)
        if (index < 0) return null
        score += SCORE_MATCH
        if (index == previous + 1) score += SCORE_CONSECUTIVE
        if (index == 0 || !t[index - 1].isLetterOrDigit()) score += SCORE_WORD_START
        score += SCORE_GAP * (index - from)
        previous = index
        from = index + 1
    }
    return score
}

/** The tracks that match every word of [query], best match first. */
internal fun fuzzyRankTracks(
    query: String,
    tracks: List<QueueTrack>,
): List<QueueTrack> {
    val words = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return tracks
    return tracks
        .mapNotNull { track ->
            val text = "${track.title} ${track.artist}"
            var total = 0
            for (word in words) total += fuzzyScore(word, text) ?: return@mapNotNull null
            track to total
        }.sortedByDescending { it.second }
        .map { it.first }
}

/**
 * Search line of the queue: flat field with a clear button. With [onClose] the button always closes the line (and
 * clears the query), and the field takes the focus when the line appears. [atTop] draws its rule below instead of above.
 */
@Composable
fun AhuQueueSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    resultCount: Int? = null,
    onClose: (() -> Unit)? = null,
    atTop: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(onClose != null) { if (onClose != null) focusRequester.requestFocus() }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(Ahu.MIN_TOUCH_DP.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .ahuEdges(MaterialTheme.colorScheme.outlineVariant, top = !atTop, bottom = atTop),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            MetrolistIcons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = AhuSpacing.M).size(20.dp),
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(Res.string.ahu_queue_search_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
        }
        if (resultCount != null) {
            Text(
                text = pluralStringResource(Res.plurals.ahu_queue_search_results, resultCount, resultCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = AhuSpacing.S),
            )
        }
        if (onClose != null || query.isNotEmpty()) {
            IconButton(onClick = { if (onClose != null) onClose() else onQueryChange("") }, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                Icon(
                    MetrolistIcons.Default.Clear,
                    contentDescription = stringResource(Res.string.clear_search),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** A search symbol that floats over the queue; a tap opens the search line. */
@Composable
fun AhuFloatingSearchButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.outline
    Box(
        modifier =
            modifier
                .size(Ahu.MIN_TOUCH_DP.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, outline)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            MetrolistIcons.Outlined.Search,
            contentDescription = stringResource(Res.string.ahu_queue_search_hint),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Smaller companion of the search symbol: scrolls the queue back to the running song. */
@Composable
fun AhuFloatingJumpButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = MaterialTheme.colorScheme.outline
    Box(
        modifier =
            modifier
                .size(JUMP_BUTTON_SIZE)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, outline)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            MetrolistIcons.Outlined.MusicNote,
            contentDescription = stringResource(Res.string.ahu_queue_jump_to_current),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}

private val JUMP_BUTTON_SIZE = 40.dp

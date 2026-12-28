/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_comments
import com.metrolist.shared.generated.resources.ahu_maximize
import com.metrolist.shared.generated.resources.ahu_restore_size
import com.metrolist.shared.generated.resources.ahu_tab_codecs
import com.metrolist.shared.generated.resources.ahu_tab_cover
import com.metrolist.shared.generated.resources.ahu_tab_queue
import com.metrolist.shared.generated.resources.ahu_tab_related
import com.metrolist.shared.generated.resources.ahu_tab_video
import com.metrolist.shared.generated.resources.lyrics
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/** What the cover area of the player pane shows. */
enum class PlayerPaneTab {
    COVER,
    QUEUE,
    COMMENTS,
    LYRICS,
    RELATED,
    VIDEO,
    CODECS,
    ;

    companion object {
        /** The tabs in the order the user chose; unknown and repeated names are dropped, tabs not in the list keep their default place at the end. */
        fun ordered(saved: String = Settings.shared.playerPaneTabOrder): List<PlayerPaneTab> {
            val chosen = saved.split(',').mapNotNull { name -> entries.firstOrNull { it.name == name.trim() } }.distinct()
            return chosen + entries.filter { it !in chosen }
        }

        /** The tabs the user switched off; the cover tab cannot be hidden so that one tab always remains. */
        fun hidden(saved: String = Settings.shared.playerPaneTabsHidden): Set<PlayerPaneTab> =
            saved.split(',').mapNotNull { name -> entries.firstOrNull { it.name == name.trim() } }.toSet() - COVER
    }
}

@Composable
internal fun PlayerPaneTab.label(): String =
    when (this) {
        PlayerPaneTab.COVER -> stringResource(Res.string.ahu_tab_cover)
        PlayerPaneTab.QUEUE -> stringResource(Res.string.ahu_tab_queue)
        PlayerPaneTab.LYRICS -> stringResource(Res.string.lyrics)
        PlayerPaneTab.CODECS -> stringResource(Res.string.ahu_tab_codecs)
        PlayerPaneTab.RELATED -> stringResource(Res.string.ahu_tab_related)
        PlayerPaneTab.VIDEO -> stringResource(Res.string.ahu_tab_video)
        PlayerPaneTab.COMMENTS -> stringResource(Res.string.ahu_comments)
    }

/** Cover, queue, lyrics (when switched on), codecs, related songs and (when the song has one) the music video as flat tabs above the cover area; the active tab carries a line in the accent colour. */
@Composable
fun AhuPaneTabs(
    selected: PlayerPaneTab,
    onSelect: (PlayerPaneTab) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<PlayerPaneTab> = PlayerPaneTab.ordered(),
    swipeProgress: () -> Float = { 0f },
    maximized: Boolean = false,
    onToggleMaximize: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val labels = PlayerPaneTab.entries.associateWith { it.label() }
    // The bar has the colour of the headers of the start page, library and search, full screen and next to the queue.
    val ground = Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
    Row(
        modifier
            .fillMaxWidth()
            .height(AhuSpacing.Header)
            .then(ground)
            .ahuRowDivider(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            EdgeDivider()
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
            // When the tabs do not fit next to the edge buttons (seven with comments on a phone), they scroll sideways at the width of their label.
            val scrolls = maxWidth < MIN_TAB_WIDTH * tabs.size
            val scrollState = rememberScrollState()
            val tabBounds = remember { mutableMapOf<PlayerPaneTab, Pair<Int, Int>>() }
            val viewportPx = with(LocalDensity.current) { maxWidth.roundToPx() }
            // The chosen tab, also after a swipe of the pane, moves to the middle of the bar instead of staying out of sight.
            LaunchedEffect(selected, scrolls, viewportPx) {
                val (start, width) = tabBounds[selected] ?: return@LaunchedEffect
                if (scrolls) scrollState.animateScrollTo((start + width / 2 - viewportPx / 2).coerceIn(0, scrollState.maxValue))
            }
            Row(Modifier.fillMaxSize().then(if (scrolls) Modifier.horizontalScroll(scrollState) else Modifier)) {
                // While the pane is dragged sideways the mark fades from the selected tab to its neighbour.
                val progress = swipeProgress()
                val neighbour = tabs.getOrNull(tabs.indexOf(selected) + if (progress > 0f) 1 else -1)?.takeIf { progress != 0f }
                tabs.forEach { tab ->
                    val active = tab == selected
                    val weight =
                        when (tab) {
                            selected -> 1f - abs(progress)
                            neighbour -> abs(progress)
                            else -> 0f
                        }
                    Box(
                        modifier =
                            Modifier
                                // A scrolling row leaves the width open, and the mark under the label needs a fixed one to fill.
                                .then(if (scrolls) Modifier.width(IntrinsicSize.Max).widthIn(min = MIN_TAB_WIDTH) else Modifier.weight(1f))
                                .fillMaxHeight()
                                .onPlaced { tabBounds[tab] = it.positionInParent().x.toInt() to it.size.width }
                                .clickable { onSelect(tab) }
                                .semantics {
                                    role = Role.Tab
                                    this.selected = active
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = labels.getValue(tab),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = if (scrolls) 12.dp else 0.dp),
                            color = lerp(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.onSurface, weight),
                        )
                        if (weight > 0f) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = weight)),
                            )
                        }
                    }
                }
            }
        }
        if (onToggleMaximize != null) {
            EdgeDivider()
            Box(Modifier.fillMaxHeight().padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                FilledTonalIconToggleButton(
                    checked = maximized,
                    onCheckedChange = { onToggleMaximize() },
                    modifier = Modifier.size(48.dp),
                    shapes = ahuToggleableShapes(),
                    colors = ahuHeaderToggleColors(),
                ) {
                    Icon(
                        imageVector = if (maximized) MetrolistIcons.Outlined.FullscreenExit else MetrolistIcons.Outlined.Fullscreen,
                        contentDescription = stringResource(if (maximized) Res.string.ahu_restore_size else Res.string.ahu_maximize),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        if (trailing != null) {
            EdgeDivider()
            trailing()
        }
    }
}

private val MIN_TAB_WIDTH = 84.dp

@Composable
private fun EdgeDivider() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
}

/** Collapse and menu buttons at the ends of the tab bar when the pane stands alone. */
@Composable
internal fun PaneEdgeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(Modifier.width(Ahu.MIN_TOUCH_DP.dp).fillMaxHeight().clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.onSurface)
    }
}

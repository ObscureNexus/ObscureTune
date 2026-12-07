/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_comments
import com.metrolist.shared.generated.resources.ahu_tab_codecs
import com.metrolist.shared.generated.resources.ahu_tab_cover
import com.metrolist.shared.generated.resources.ahu_tab_queue
import com.metrolist.shared.generated.resources.ahu_tab_related
import com.metrolist.shared.generated.resources.ahu_tab_video
import com.metrolist.shared.generated.resources.lyrics
import org.jetbrains.compose.resources.stringResource

/** What the cover area of the player pane shows. */
enum class PlayerPaneTab { COVER, QUEUE, COMMENTS, LYRICS, RELATED, VIDEO, CODECS }

/** Cover, queue, lyrics (when switched on), codecs, related songs and (when the song has one) the music video as flat tabs above the cover area; the active tab carries a line in the accent colour. */
@Composable
fun AhuPaneTabs(
    selected: PlayerPaneTab,
    onSelect: (PlayerPaneTab) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<PlayerPaneTab> = PlayerPaneTab.entries,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val labels =
        mapOf(
            PlayerPaneTab.COVER to stringResource(Res.string.ahu_tab_cover),
            PlayerPaneTab.QUEUE to stringResource(Res.string.ahu_tab_queue),
            PlayerPaneTab.LYRICS to stringResource(Res.string.lyrics),
            PlayerPaneTab.CODECS to stringResource(Res.string.ahu_tab_codecs),
            PlayerPaneTab.RELATED to stringResource(Res.string.ahu_tab_related),
            PlayerPaneTab.VIDEO to stringResource(Res.string.ahu_tab_video),
            PlayerPaneTab.COMMENTS to stringResource(Res.string.ahu_comments),
        )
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
            Row(Modifier.fillMaxSize().then(if (scrolls) Modifier.horizontalScroll(rememberScrollState()) else Modifier)) {
                tabs.forEach { tab ->
                    val active = tab == selected
                    Box(
                        modifier =
                            Modifier
                                .then(if (scrolls) Modifier.widthIn(min = MIN_TAB_WIDTH) else Modifier.weight(1f))
                                .fillMaxHeight()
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
                            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (active) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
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

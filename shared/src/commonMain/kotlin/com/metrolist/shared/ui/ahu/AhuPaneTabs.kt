/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.metrolist.shared.generated.resources.ahu_tab_codecs
import com.metrolist.shared.generated.resources.ahu_tab_cover
import com.metrolist.shared.generated.resources.ahu_tab_queue
import com.metrolist.shared.generated.resources.ahu_tab_related
import com.metrolist.shared.generated.resources.ahu_tab_video
import org.jetbrains.compose.resources.stringResource

/** What the cover area of the player pane shows. */
enum class PlayerPaneTab { COVER, QUEUE, CODECS, RELATED, VIDEO }

/** Cover, codecs, related songs and (when the song has one) the music video as flat tabs above the cover area; the active tab carries a line in the accent colour. */
@Composable
fun AhuPaneTabs(
    selected: PlayerPaneTab,
    onSelect: (PlayerPaneTab) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<PlayerPaneTab> = PlayerPaneTab.entries,
) {
    val labels =
        mapOf(
            PlayerPaneTab.COVER to stringResource(Res.string.ahu_tab_cover),
            PlayerPaneTab.QUEUE to stringResource(Res.string.ahu_tab_queue),
            PlayerPaneTab.CODECS to stringResource(Res.string.ahu_tab_codecs),
            PlayerPaneTab.RELATED to stringResource(Res.string.ahu_tab_related),
            PlayerPaneTab.VIDEO to stringResource(Res.string.ahu_tab_video),
        )
    Row(modifier.fillMaxWidth().height(Ahu.MIN_TOUCH_DP.dp).ahuRowDivider()) {
        tabs.forEach { tab ->
            val active = tab == selected
            Box(
                modifier =
                    Modifier
                        .weight(1f)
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
                    style = MaterialTheme.typography.titleSmall,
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

/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_keys_clear
import com.metrolist.shared.generated.resources.ahu_keys_none
import com.metrolist.shared.generated.resources.ahu_keys_press
import com.metrolist.shared.generated.resources.ahu_keys_reset
import com.metrolist.shared.generated.resources.ahu_player_bottom_row
import com.metrolist.shared.generated.resources.ahu_player_second_row
import com.metrolist.shared.generated.resources.ahu_player_second_row_desc
import com.metrolist.shared.generated.resources.ahu_video_tab_desc
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.mini_player_video_prerequisite
import com.metrolist.shared.generated.resources.move_down
import com.metrolist.shared.generated.resources.move_up
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ExpressiveSwitch
import com.metrolist.shared.ui.components.HelpIconButton
import com.metrolist.shared.ui.components.SwitchRowWithHelp
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** Settings editor for the bottom row of the player: the five buttons as in the player, tap one to choose its function. */
@Composable
internal fun AhuPlayerButtonsEditor() =
    SettingsContentColor {
        var cells by remember { mutableStateOf(AhuPlayerCells.current()) }
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val pick: (Int, AhuCell) -> Unit = { slot, option ->
                AhuPlayerCells.assign(slot, option)
                cells = AhuPlayerCells.current()
            }
            var bottomRow by remember { mutableStateOf(Settings.shared.ahuPlayerBottomRow) }
            var secondRow by remember { mutableStateOf(Settings.shared.ahuPlayerSecondRow) }
            // The switches come first: below the preview the second one is off screen on a short display.
            SwitchRowWithHelp(stringResource(Res.string.ahu_player_bottom_row), bottomRow, {
                bottomRow = it
                Settings.shared.ahuPlayerBottomRow = it
            })
            SwitchRowWithHelp(stringResource(Res.string.ahu_player_second_row), secondRow, {
                secondRow = it
                Settings.shared.ahuPlayerSecondRow = it
            }, help = stringResource(Res.string.ahu_player_second_row_desc))
            // The preview has the layout of the player: transport block (left grid, large centre, right grid), then the bottom row.
            Row(Modifier.fillMaxWidth().height(112.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    PlayerButtonSlot(0, cells[0], pick, Modifier.weight(1f).fillMaxWidth())
                    PlayerButtonSlot(1, cells[1], pick, Modifier.weight(1f).fillMaxWidth())
                }
                PlayerButtonSlot(AhuPlayerCells.CENTER_SLOT, cells[AhuPlayerCells.CENTER_SLOT], pick, Modifier.weight(1.6f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    PlayerButtonSlot(3, cells[3], pick, Modifier.weight(1f).fillMaxWidth())
                    PlayerButtonSlot(4, cells[4], pick, Modifier.weight(1f).fillMaxWidth())
                }
            }
            if (bottomRow) {
                Row(Modifier.fillMaxWidth().height(56.dp)) {
                    for (slot in AhuPlayerCells.TRANSPORT_SLOTS until AhuPlayerCells.SLOTS) {
                        PlayerButtonSlot(slot, cells[slot], pick, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
            if (secondRow) {
                Row(Modifier.fillMaxWidth().height(56.dp)) {
                    for (slot in AhuPlayerCells.SLOTS until AhuPlayerCells.TOTAL_SLOTS) {
                        PlayerButtonSlot(slot, cells[slot], pick, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
            TextButton(
                onClick = {
                    AhuPlayerCells.reset()
                    Settings.shared.ahuPlayerBottomRow = true
                    Settings.shared.ahuPlayerSecondRow = false
                    bottomRow = true
                    secondRow = false
                    cells = AhuPlayerCells.current()
                },
                shapes = ahuButtonShapes(),
            ) { Text(stringResource(Res.string.ahu_keys_reset)) }
        }
    }

/** Settings editor for the order of the tabs above the player cover: one row per tab with buttons to move it. */
@Composable
internal fun AhuPlayerTabsEditor() =
    SettingsContentColor {
        var order by remember { mutableStateOf(PlayerPaneTab.ordered()) }
        val save: (List<PlayerPaneTab>) -> Unit = {
            order = it
            Settings.shared.playerPaneTabOrder = it.joinToString(",") { tab -> tab.name }
        }
        var hidden by remember { mutableStateOf(PlayerPaneTab.hidden()) }
        val saveHidden: (Set<PlayerPaneTab>) -> Unit = {
            hidden = it
            Settings.shared.playerPaneTabsHidden = it.joinToString(",") { tab -> tab.name }
        }
        var videoHelpOpen by remember { mutableStateOf(false) }
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            order.forEachIndexed { index, tab ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(tab.label(), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    // Without music videos there is no tab to switch; the help says where to turn them on.
                    val videosOff = tab == PlayerPaneTab.VIDEO && !Settings.shared.musicVideoPlaybackEnabled
                    if (tab == PlayerPaneTab.VIDEO) {
                        HelpIconButton(videoHelpOpen, { videoHelpOpen = !videoHelpOpen })
                    }
                    if (tab != PlayerPaneTab.COVER) {
                        // The Comments tab also has to be on in the settings of the comments themselves, so one switch sets both.
                        val comments = tab == PlayerPaneTab.COMMENTS
                        ExpressiveSwitch(
                            checked = tab !in hidden && !videosOff && (!comments || Settings.shared.showComments),
                            enabled = !videosOff,
                            onCheckedChange = { shown ->
                                if (comments) Settings.shared.showComments = shown
                                saveHidden(if (shown) hidden - tab else hidden + tab)
                            },
                        )
                    }
                    IconButton(
                        onClick = { save(order.toMutableList().apply { add(index - 1, removeAt(index)) }) },
                        enabled = index > 0,
                    ) { Icon(MetrolistIcons.Outlined.KeyboardArrowUp, stringResource(Res.string.move_up)) }
                    IconButton(
                        onClick = { save(order.toMutableList().apply { add(index + 1, removeAt(index)) }) },
                        enabled = index < order.lastIndex,
                    ) { Icon(MetrolistIcons.Outlined.KeyboardArrowDown, stringResource(Res.string.move_down)) }
                }
                if (tab == PlayerPaneTab.VIDEO && videoHelpOpen) {
                    Text(
                        stringResource(
                            if (Settings.shared.musicVideoPlaybackEnabled) {
                                Res.string.ahu_video_tab_desc
                            } else {
                                Res.string.mini_player_video_prerequisite
                            },
                        ),
                        Modifier.padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(
                onClick = {
                    save(PlayerPaneTab.entries)
                    saveHidden(emptySet())
                },
                modifier = Modifier.padding(horizontal = 8.dp),
                shapes = ahuButtonShapes(),
            ) { Text(stringResource(Res.string.ahu_keys_reset)) }
        }
    }

@Composable
private fun PlayerButtonSlot(
    slot: Int,
    cell: AhuCell,
    onPick: (Int, AhuCell) -> Unit,
    modifier: Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(
        modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant).clickable { open = true },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            cell.icon,
            contentDescription = cell.title(),
            modifier = Modifier.size(26.dp).graphicsLayer { scaleX = if (cell == AhuCell.REWIND) -1f else 1f },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            AhuCell.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.title()) },
                    leadingIcon = {
                        Icon(
                            option.icon,
                            contentDescription = null,
                            modifier = Modifier.graphicsLayer { scaleX = if (option == AhuCell.REWIND) -1f else 1f },
                        )
                    },
                    onClick = {
                        onPick(slot, option)
                        open = false
                    },
                )
            }
        }
    }
}

/** Settings editor for keys and steering wheel buttons: one row per action, tap to press the key that should trigger it. */
@Composable
internal fun AhuKeyBindingsEditor() {
    val host = LocalAhuKeyHost.current ?: return
    SettingsContentColor { KeyBindingsContent(host) }
}

@Composable
private fun SettingsContentColor(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
}

@Composable
private fun KeyBindingsContent(host: AhuKeyHost) {
    var version by remember { mutableIntStateOf(0) }
    var capturing by remember { mutableStateOf<AhuAction?>(null) }
    val bindings = remember(version) { AhuKeyBindings.bindings() }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        AhuAction.entries.forEach { action ->
            val code = bindings.entries.firstOrNull { it.value == action }?.key
            Row(
                Modifier.fillMaxWidth().clickable { capturing = action }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(action.title(), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Text(
                    code?.let(host::name) ?: stringResource(Res.string.ahu_keys_none),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (code == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                )
            }
        }
        TextButton(
            onClick = {
                AhuKeyBindings.reset()
                version++
            },
            modifier = Modifier.padding(horizontal = 8.dp),
            shapes = ahuButtonShapes(),
        ) { Text(stringResource(Res.string.ahu_keys_reset)) }
    }
    capturing?.let { action ->
        val focus = remember { FocusRequester() }
        Dialog(onDismissRequest = { capturing = null }) {
            LaunchedEffect(Unit) { focus.requestFocus() }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier =
                    Modifier
                        .focusRequester(focus)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                AhuKeyBindings.assign(action, host.codeOf(event))
                                version++
                                capturing = null
                            }
                            true
                        },
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(action.title(), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(Res.string.ahu_keys_press), style = MaterialTheme.typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { capturing = null }) { Text(stringResource(Res.string.cancel)) }
                        TextButton(onClick = {
                            AhuKeyBindings.assign(action, null)
                            version++
                            capturing = null
                        }) { Text(stringResource(Res.string.ahu_keys_clear)) }
                    }
                }
            }
        }
    }
}

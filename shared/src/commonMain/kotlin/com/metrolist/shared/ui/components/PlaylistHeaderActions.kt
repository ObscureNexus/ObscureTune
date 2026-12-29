@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.edit_playlist
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.AhuCircle
import com.metrolist.shared.ui.ahu.ahuEdges
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaylistHeaderActions(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    buttonHeight: Dp,
    onEdit: (() -> Unit)? = null,
) {
    if (Ahu.carbon) {
        FlatHeaderActions(onPlayAll, onShuffle, playLabel, shuffleLabel, showPlayback, isFavorite, onFavorite, onEdit)
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPlayback) {
            HeaderPlaybackButtons(onPlayAll, onShuffle, playLabel, shuffleLabel, buttonHeight, Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onFavorite != null) {
            ToggleButton(
                checked = isFavorite,
                onCheckedChange = { onFavorite() },
                modifier = Modifier.height(buttonHeight).width(48.dp).tvFocusHighlight(AhuCircle),
                shapes = ToggleButtonDefaults.shapesFor(buttonHeight).withStaticCorners(),
                contentPadding = PaddingValues(0.dp),
            ) {
                Icon(
                    if (isFavorite) MetrolistIcons.Filled.Favorite else MetrolistIcons.Default.FavoriteBorder,
                    stringResource(if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                    Modifier.size(20.dp),
                )
            }
        }
    }
}

/** One row of equally wide cells, ruled like the player's buttons; play is the only filled one. */
@Composable
private fun FlatHeaderActions(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    onEdit: (() -> Unit)?,
) {
    val line = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.fillMaxWidth().ahuEdges(line, top = true, bottom = true)) {
        @Composable
        fun cell(
            icon: ImageVector,
            label: String,
            onClick: () -> Unit,
            filled: Boolean = false,
        ) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(56.dp)
                        .tvFocusHighlight(RectangleShape)
                        .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                        .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
                        .ahuEdges(line, end = true),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (showPlayback) {
            cell(MetrolistIcons.Default.PlayArrow, playLabel, onPlayAll, filled = true)
            cell(MetrolistIcons.Rounded.Shuffle, shuffleLabel, onShuffle)
        }
        if (onFavorite != null) {
            cell(
                if (isFavorite) MetrolistIcons.Filled.Favorite else MetrolistIcons.Default.FavoriteBorder,
                stringResource(if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                onFavorite,
            )
        }
        if (onEdit != null) {
            cell(MetrolistIcons.Default.Edit, stringResource(Res.string.edit_playlist), onEdit)
        }
    }
}

@Composable
internal fun HeaderPlaybackButtons(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    buttonHeight: Dp,
    modifier: Modifier = Modifier,
    playFirst: Boolean = false,
    tonalShuffle: Boolean = false,
    enabled: Boolean = true,
) {
    val labels = if (playFirst) listOf(playLabel, shuffleLabel) else listOf(shuffleLabel, playLabel)
    val icons =
        if (playFirst) {
            listOf(
                MetrolistIcons.Default.PlayArrow,
                MetrolistIcons.Rounded.Shuffle,
            )
        } else {
            listOf(MetrolistIcons.Rounded.Shuffle, MetrolistIcons.Default.PlayArrow)
        }
    val callbacks = if (playFirst) listOf(onPlayAll, onShuffle) else listOf(onShuffle, onPlayAll)
    ButtonGroup(
        overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
        modifier = modifier,
        expandedRatio = 1f,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    val shapes =
                        if (index == 0) {
                            ButtonGroupDefaults.connectedLeadingButtonShapes()
                        } else {
                            ButtonGroupDefaults.connectedTrailingButtonShapes()
                        }.withStaticCorners()
                    val buttonModifier =
                        Modifier
                            .weight(1f)
                            .animateWidth(interactionSource, 12.dp)
                            .height(buttonHeight)
                            .tvFocusHighlight(shapes.shape)
                    val buttonShapes = ButtonDefaults.shapes(shape = shapes.shape, pressedShape = shapes.pressedShape)
                    val content: @Composable RowScope.() -> Unit = {
                        Icon(icons[index], null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    if (tonalShuffle && index == if (playFirst) 1 else 0) {
                        FilledTonalButton(
                            onClick = callbacks[index],
                            enabled = enabled,
                            interactionSource = interactionSource,
                            modifier = buttonModifier,
                            shapes = buttonShapes,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            content = content,
                        )
                    } else {
                        Button(
                            onClick = callbacks[index],
                            enabled = enabled,
                            interactionSource = interactionSource,
                            modifier = buttonModifier,
                            shapes = buttonShapes,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            content = content,
                        )
                    }
                },
                menuContent = {
                    DropdownMenuItem(text = { Text(label) }, onClick = callbacks[index], enabled = enabled)
                },
            )
        }
    }
}

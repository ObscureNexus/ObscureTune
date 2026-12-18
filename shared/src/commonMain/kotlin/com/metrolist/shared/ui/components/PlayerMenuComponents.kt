package com.metrolist.shared.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.ahu.destructiveColor
import com.metrolist.shared.ui.ahu.isDestructive
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.tv.tvFocusHighlight

data class PlayerMenuAction(
    val icon: ImageVector,
    val title: String,
    val description: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean? = null,
    val prominent: Boolean = false,
    val onLongClick: (() -> Unit)? = null,
    val isLoading: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun PlayerMenuActionGroup(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (Ahu.carbon) 0.dp else 2.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val shape =
                when {
                    actions.size == 1 -> menuCorner(28.dp)
                    index == 0 -> menuCorner(28.dp, 6.dp, vertical = true)
                    index == actions.lastIndex -> menuCorner(6.dp, 28.dp, vertical = true)
                    else -> menuCorner(6.dp)
                }
            Card(
                onClick = action.onClick,
                enabled = action.enabled,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .alpha(if (action.enabled) 1f else 0.6f)
                        .tvFocusHighlight(shape)
                        .navigationPopupSource(shape),
                shape = shape,
                colors =
                    CardDefaults.cardColors(
                        // Carbon lists are flat: the rows sit on the sheet without a fill.
                        containerColor = if (Ahu.carbon) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = if (Ahu.carbon) 10.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerMenuActionIcon(action, Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = action.title,
                            color = if (action.isDestructive()) destructiveColor() else Color.Unspecified,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        action.description?.takeUnless { Ahu.carbon }?.let { description ->
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerMenuPrimaryActions(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val shape =
                when {
                    actions.size == 1 -> menuCorner(28.dp)
                    index == 0 -> menuCorner(28.dp, 6.dp, vertical = false)
                    index == actions.lastIndex -> menuCorner(6.dp, 28.dp, vertical = false)
                    else -> menuCorner(6.dp)
                }
            Surface(
                shape = shape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier =
                    Modifier
                        .weight(1f)
                        .height(86.dp)
                        .semantics { role = Role.Button }
                        .tvFocusHighlight(shape)
                        .navigationPopupSource(shape)
                        .clip(shape)
                        .then(
                            if (action.enabled) {
                                if (action.onLongClick != null) {
                                    Modifier.combinedClickable(
                                        onClick = action.onClick,
                                        onLongClick = {
                                            action.onLongClick.invoke()
                                        },
                                    )
                                } else {
                                    Modifier.clickable(onClick = action.onClick)
                                }
                            } else {
                                Modifier
                            },
                        ),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PlayerMenuActionIcon(action, Modifier.size(28.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerMenuActionIcon(
    action: PlayerMenuAction,
    modifier: Modifier = Modifier,
) {
    if (action.isLoading) {
        ContainedLoadingIndicator(modifier)
    } else {
        Icon(
            action.icon,
            contentDescription = null,
            tint = if (action.isDestructive()) destructiveColor() else LocalContentColor.current,
            modifier = modifier,
        )
    }
}

/** Corner shape for grouped menu entries; square in the Carbon theme. [first] rounds the leading edge, [last] the trailing one. */
private fun menuCorner(
    first: Dp,
    last: Dp = first,
    vertical: Boolean = true,
): Shape =
    when {
        Ahu.carbon -> RectangleShape
        first == last -> ahuRounded(first)
        vertical -> ahuRounded(topStart = first, topEnd = first, bottomStart = last, bottomEnd = last)
        else -> ahuRounded(topStart = first, bottomStart = first, topEnd = last, bottomEnd = last)
    }

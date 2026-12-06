/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.android.ui.icon
import com.metrolist.android.ui.iconFilled
import com.metrolist.android.ui.labelRes
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.navigation.Screen
import org.jetbrains.compose.resources.stringResource

/** True while the header tabs are visible, so full-bleed screens can leave room for them. */
internal val LocalAhuHeaderNav = staticCompositionLocalOf { false }

/**
 * Top-level destinations as tabs in the header. Replaces the side rail so the content keeps the
 * full window width. The selected tab carries the selection fill; labels can be dropped to icon-only when space is tight.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AhuNavTabs(
    screens: List<Screen>,
    selected: Screen?,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
) {
    Row(
        // Icon-only tabs share the width, so a narrow column squeezes none of them down to a dot.
        modifier = if (showLabels) modifier else modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        screens.forEach { screen ->
            val label = screen.labelRes?.let { stringResource(it) } ?: return@forEach
            val isSelected = screen == selected
            val contentColor =
                if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            val icon = if (isSelected) screen.iconFilled ?: screen.icon else screen.icon ?: screen.iconFilled
            val tab: @Composable (Modifier) -> Unit = { tabModifier ->
                Row(
                    modifier =
                        tabModifier
                            .heightIn(min = Ahu.MIN_TOUCH_DP.dp)
                            .clip(ahuRounded(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                            .clickable { onSelect(screen) }
                            .semantics {
                                role = Role.Tab
                                this.selected = isSelected
                            }.padding(horizontal = if (showLabels) 16.dp else 0.dp),
                    horizontalArrangement = if (showLabels) Arrangement.spacedBy(8.dp) else Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label.takeUnless { showLabels },
                            modifier = Modifier.size(28.dp),
                            tint = contentColor,
                        )
                    }
                    if (showLabels) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = contentColor,
                        )
                    }
                }
            }
            if (showLabels) {
                tab(Modifier)
            } else {
                // Icon-only tabs name themselves on long press, mouse hover and in the accessibility tree.
                Box(Modifier.weight(1f)) {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                        tooltip = { PlainTooltip { Text(label) } },
                        state = rememberTooltipState(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        tab(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

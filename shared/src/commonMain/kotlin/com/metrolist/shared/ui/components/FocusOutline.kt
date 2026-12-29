package com.metrolist.shared.ui.components

import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.RippleDefaults
import androidx.compose.material3.RippleThemeConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.theme.contrastRatio
import kotlinx.coroutines.launch

/**
 * Keyboard and D-pad focus ring for every clickable below it. With [enabled] (TV) the ring replaces the ripple; with
 * [ringOnly] (flat themes on touch devices, head units and keyboards) the ripple stays and the ring is added on top.
 */
@Composable
fun FocusOutlineProvider(
    enabled: Boolean,
    ringOnly: Boolean = false,
    content: @Composable () -> Unit,
) {
    val fallback = LocalIndication.current
    val colors = MaterialTheme.colorScheme
    val inputModeManager = LocalInputModeManager.current
    val carbon = Ahu.carbon
    // Retain focus interactions while artwork theme colors animate.
    val ring = if (carbon) focusRingColors(colors) else colors.primary to colors.onPrimary
    val color = rememberUpdatedState(ring.first)
    val contrastColor = rememberUpdatedState(ring.second)
    val indication =
        remember(enabled, ringOnly, fallback, inputModeManager, carbon) {
            if (enabled) {
                FocusOutlineIndication(color, contrastColor, inputModeManager, carbon)
            } else if (ringOnly && fallback is IndicationNodeFactory) {
                FocusRingIndication(fallback, color, contrastColor, inputModeManager, carbon)
            } else {
                fallback
            }
        }
    if (!enabled && !ringOnly) {
        CompositionLocalProvider(LocalIndication provides indication, content = content)
        return
    }
    // Material components bring their own ripple and ignore LocalIndication. Its two-tone inset ring keeps focus
    // visible on filled buttons, where the plain focus layer all but disappears.
    // A remote needs no touch targets. Without their padding, a component's ring and an outer focusOutline coincide.
    val minimumSize = if (enabled) Dp.Unspecified else LocalMinimumInteractiveComponentSize.current
    CompositionLocalProvider(
        LocalIndication provides indication,
        LocalMinimumInteractiveComponentSize provides minimumSize,
        LocalRippleThemeConfiguration provides if (enabled) TvFocusRing else RippleDefaults.InsetFocusRingThemeConfiguration,
        LocalRippleConfiguration provides
            RippleConfiguration(focus = RippleConfiguration.Focus.InsetRing(ring.first, ring.second)),
        content = content,
    )
}

/**
 * Carbon draws the ring in the accent colour and falls back to the text colour when the accent has too little contrast
 * against the surface (3:1, as for any non-text indicator). The inner line takes the opposite tone.
 */
internal fun focusRingColors(colors: ColorScheme): Pair<Color, Color> =
    if (contrastRatio(colors.primary, colors.surface) >= MIN_RING_CONTRAST) {
        colors.primary to colors.onPrimary
    } else {
        colors.onSurface to colors.surface
    }

private const val MIN_RING_CONTRAST = 3.0

/** Wider than the Material default, to read from across the room. The inner stroke starts under the outer one. */
private val TvFocusRing =
    RippleThemeConfiguration(
        RippleThemeConfiguration.Focus.InsetRing(
            outerStrokeInset = 0.dp,
            outerStrokeWidth = 3.dp,
            innerStrokeInset = 2.dp,
            innerStrokeWidth = 5.dp,
        ),
    )

@Composable
fun Modifier.focusOutline(
    shape: Shape = ahuRounded(12.dp),
    color: Color = MaterialTheme.colorScheme.primary,
    borderWidth: Dp = 3.dp,
    focused: Boolean? = null,
): Modifier {
    val colors = MaterialTheme.colorScheme
    val ringShape = if (Ahu.carbon) RectangleShape else shape
    val ringWidth = if (Ahu.carbon) 2.dp else borderWidth
    val contrastColor =
        if (contrastRatio(color, colors.primary) > contrastRatio(color, colors.onPrimary)) {
            colors.primary
        } else {
            colors.onPrimary
        }
    val inputModeManager = LocalInputModeManager.current
    var targetFocused by remember { mutableStateOf(false) }
    val carbon = Ahu.carbon
    return onFocusChanged { targetFocused = it.isFocused }
        .drawWithContent {
            drawContent()
            if ((focused ?: targetFocused) && inputModeManager.inputMode == InputMode.Keyboard) {
                drawFocusOutline(ringShape, color, contrastColor, ringWidth, carbon)
            }
        }
}

private fun DrawScope.drawFocusOutline(
    shape: Shape,
    color: Color,
    contrastColor: Color,
    borderWidth: Dp = 3.dp,
    carbon: Boolean = false,
) {
    if (carbon) {
        drawCarbonFocusRing(shape, color, contrastColor)
        return
    }
    // Keep both strokes inside the target so scroll containers cannot clip the ring.
    val width = borderWidth.coerceAtLeast(3.dp).toPx()
    val outerWidth = width + 2.dp.toPx()
    if (size.minDimension <= outerWidth) return
    inset(outerWidth / 2) {
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(outline, contrastColor, style = Stroke(outerWidth))
        drawOutline(outline, color, style = Stroke(width))
    }
}

/** Carbon focus: 2 dp ring on the edge, inside it a 1 dp line in the opposite tone so it reads on filled surfaces. */
private fun DrawScope.drawCarbonFocusRing(
    shape: Shape,
    color: Color,
    contrastColor: Color,
) {
    val ring = CARBON_RING.toPx()
    val inner = CARBON_RING_INSET.toPx()
    if (size.minDimension <= (ring + inner) * 2) return
    inset(ring / 2) {
        drawOutline(shape.createOutline(size, layoutDirection, this), color, style = Stroke(ring))
    }
    inset(ring + inner / 2) {
        drawOutline(shape.createOutline(size, layoutDirection, this), contrastColor, style = Stroke(inner))
    }
}

private val CARBON_RING = 2.dp
private val CARBON_RING_INSET = 1.dp

private data class FocusOutlineIndication(
    val color: State<Color>,
    val contrastColor: State<Color>,
    val inputModeManager: InputModeManager,
    val carbon: Boolean,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        FocusOutlineIndicationNode(interactionSource, color, contrastColor, inputModeManager, carbon)
}

/** The ripple of [fallback] plus the focus ring on top; nothing else about touch feedback changes. */
private data class FocusRingIndication(
    val fallback: IndicationNodeFactory,
    val color: State<Color>,
    val contrastColor: State<Color>,
    val inputModeManager: InputModeManager,
    val carbon: Boolean,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        FocusRingNode(interactionSource, fallback, color, contrastColor, inputModeManager, carbon)
}

private class FocusRingNode(
    private val interactionSource: InteractionSource,
    fallback: Indication,
    private val color: State<Color>,
    private val contrastColor: State<Color>,
    private val inputModeManager: InputModeManager,
    private val carbon: Boolean,
) : DelegatingNode(),
    DrawModifierNode {
    private val focusInteractions = mutableSetOf<FocusInteraction.Focus>()
    private val shape = ahuRounded(12.dp)

    init {
        (fallback as? IndicationNodeFactory)?.let { delegate(it.create(interactionSource)) }
    }

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focusInteractions += interaction
                    is FocusInteraction.Unfocus -> focusInteractions -= interaction.focus
                }
                invalidateDraw()
            }
        }
    }

    override fun onDetach() {
        focusInteractions.clear()
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (focusInteractions.isNotEmpty() && inputModeManager.inputMode == InputMode.Keyboard) {
            drawFocusOutline(shape, color.value, contrastColor.value, carbon = carbon)
        }
    }
}

private class FocusOutlineIndicationNode(
    private val interactionSource: InteractionSource,
    private val color: State<Color>,
    private val contrastColor: State<Color>,
    private val inputModeManager: InputModeManager,
    private val carbon: Boolean,
) : Modifier.Node(),
    DrawModifierNode {
    private val focusInteractions = mutableSetOf<FocusInteraction.Focus>()
    private val pressInteractions = mutableSetOf<PressInteraction.Press>()
    private val shape = ahuRounded(12.dp)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focusInteractions += interaction
                    is FocusInteraction.Unfocus -> focusInteractions -= interaction.focus
                    is PressInteraction.Press -> pressInteractions += interaction
                    is PressInteraction.Release -> pressInteractions -= interaction.press
                    is PressInteraction.Cancel -> pressInteractions -= interaction.press
                }
                invalidateDraw()
            }
        }
    }

    override fun onDetach() {
        focusInteractions.clear()
        pressInteractions.clear()
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (pressInteractions.isNotEmpty()) {
            drawRoundRect(color.value.copy(alpha = 0.18f), cornerRadius = CornerRadius(12.dp.toPx()))
        }
        if (focusInteractions.isNotEmpty() && inputModeManager.inputMode == InputMode.Keyboard) {
            drawFocusOutline(shape, color.value, contrastColor.value, carbon = carbon)
        }
    }
}

/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.loading_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.ContainedLoadingIndicator as MaterialContainedLoadingIndicator

private val FlipEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val FLIP_MILLIS = 1000
private const val FLIP_HALF_TURN_AT = 250
private const val FLIP_BACK_AT = 500
private const val CONTAINED_LOGO_SHARE = 0.55f

/** The logo turning around its vertical axis in the given colour: the shared indeterminate loading animation. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = LoadingIndicatorDefaults.indicatorColor,
) {
    val flip by rememberInfiniteTransition(label = "loadingLogo").animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                keyframes {
                    durationMillis = FLIP_MILLIS
                    1f at 0
                    -1f at FLIP_HALF_TURN_AT using FlipEasing
                    1f at FLIP_BACK_AT using FlipEasing
                    1f at FLIP_MILLIS
                },
            ),
        label = "loadingLogoFlip",
    )
    Image(
        painter = painterResource(Res.drawable.loading_logo),
        contentDescription = null,
        modifier = modifier.size(38.dp).graphicsLayer { scaleX = flip },
        colorFilter = ColorFilter.tint(color),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    containerColor: Color = LoadingIndicatorDefaults.containedContainerColor,
    indicatorColor: Color = LoadingIndicatorDefaults.containedIndicatorColor,
    label: String = stringResource(Res.string.loading),
) {
    Box(
        modifier =
            modifier
                .semantics {
                    contentDescription = label
                    liveRegion = LiveRegionMode.Polite
                }.size(48.dp)
                .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator(Modifier.fillMaxSize(CONTAINED_LOGO_SHARE), indicatorColor)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContainedLoadingIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    containerColor: Color = LoadingIndicatorDefaults.containedContainerColor,
    indicatorColor: Color = LoadingIndicatorDefaults.containedIndicatorColor,
    label: String = stringResource(Res.string.loading),
) {
    MaterialContainedLoadingIndicator(
        progress = progress,
        modifier =
            modifier.semantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        containerColor = containerColor,
        indicatorColor = indicatorColor,
    )
}

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier,
    label: String = stringResource(Res.string.loading),
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        ContainedLoadingIndicator(label = label)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WavyCircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    animate: Boolean = true,
) {
    CircularWavyProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        waveSpeed = if (animate) WavyProgressIndicatorDefaults.CircularWavelength else 0.dp,
    )
}

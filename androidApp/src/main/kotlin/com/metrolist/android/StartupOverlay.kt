package com.metrolist.android

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.core.content.ContextCompat

private const val BAR_WIDTH_DP = 192
private const val BAR_HEIGHT_DP = 4

/**
 * Start screen drawn over the window until the first screen is ready: the colour of the system splash with a thin
 * indeterminate bar in the middle. A plain view, so it appears before Compose and the app settings are loaded, and it
 * stays in place when the content replaces the content view.
 */
internal fun createStartupOverlay(context: Context): FrameLayout {
    val density = context.resources.displayMetrics.density
    val bar =
        ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            indeterminateTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.startup_progress))
        }
    return FrameLayout(context).apply {
        setBackgroundColor(ContextCompat.getColor(context, R.color.startup_background))
        // Taps must not reach the content below while the overlay is up.
        isClickable = true
        addView(
            bar,
            FrameLayout.LayoutParams((BAR_WIDTH_DP * density).toInt(), (BAR_HEIGHT_DP * density).toInt(), Gravity.CENTER),
        )
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }
}

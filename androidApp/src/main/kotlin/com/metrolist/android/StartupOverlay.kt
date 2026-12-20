package com.metrolist.android

import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.content.ContextCompat

private const val LOGO_SIZE_DP = 96
private const val FLIP_MILLIS = 1000L
private const val FLIP_HALF_TURN_AT = 0.25f
private const val FLIP_BACK_AT = 0.5f

/**
 * Start screen drawn over the window until the first screen is ready: the colour of the system splash with the logo
 * turning around its vertical axis in the middle, the same animation as the loading indicator. A plain view, so it
 * appears before Compose and the app settings are loaded, and it stays in place when the content replaces the content view.
 */
internal fun createStartupOverlay(context: Context): FrameLayout {
    val density = context.resources.displayMetrics.density
    val logo =
        ImageView(context).apply {
            setImageResource(R.drawable.startup_logo)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.startup_progress))
        }
    val easing = PathInterpolator(0.22f, 1f, 0.36f, 1f)
    val flip =
        ObjectAnimator
            .ofPropertyValuesHolder(
                logo,
                PropertyValuesHolder.ofKeyframe(
                    View.SCALE_X,
                    Keyframe.ofFloat(0f, 1f),
                    Keyframe.ofFloat(FLIP_HALF_TURN_AT, -1f).apply { interpolator = easing },
                    Keyframe.ofFloat(FLIP_BACK_AT, 1f).apply { interpolator = easing },
                    Keyframe.ofFloat(1f, 1f),
                ),
            ).apply {
                duration = FLIP_MILLIS
                repeatCount = ValueAnimator.INFINITE
            }
    return FrameLayout(context).apply {
        setBackgroundColor(ContextCompat.getColor(context, R.color.startup_background))
        // Taps must not reach the content below while the overlay is up.
        isClickable = true
        addView(
            logo,
            FrameLayout.LayoutParams((LOGO_SIZE_DP * density).toInt(), (LOGO_SIZE_DP * density).toInt(), Gravity.CENTER),
        )
        addOnAttachStateChangeListener(
            object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) = flip.start()

                override fun onViewDetachedFromWindow(v: View) = flip.cancel()
            },
        )
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }
}

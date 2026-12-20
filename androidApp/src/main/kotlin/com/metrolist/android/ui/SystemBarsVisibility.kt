package com.metrolist.android.ui

import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.metrolist.shared.settings.Settings

/** Shows the system bars except those the user chose to keep hidden in the display settings. */
fun WindowInsetsControllerCompat.applyConfiguredSystemBars() {
    val hideStatus = Settings.shared.hideStatusBar
    val hideNavigation = Settings.shared.hideNavigationBar
    systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if (hideStatus) hide(WindowInsetsCompat.Type.statusBars()) else show(WindowInsetsCompat.Type.statusBars())
    if (hideNavigation) hide(WindowInsetsCompat.Type.navigationBars()) else show(WindowInsetsCompat.Type.navigationBars())
}

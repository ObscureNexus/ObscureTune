/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import com.metrolist.shared.settings.Settings

/**
 * Rarely needed features that the large-screen layout keeps switched off until the user enables them under
 * Settings, Legacy features. With the standard layout every feature stays on, as upstream ships it.
 *
 * "Off" has two parts: the entry points disappear from the interface, and [sync] turns the feature's own master
 * switch off, so its services, connections and background work do not start. Stored data is never deleted.
 */
object Legacy {
    private fun on(enabled: Boolean) = !Ahu.active || enabled

    val listenTogether get() = on(Settings.shared.legacyListenTogether)
    val deviceConnect get() = on(Settings.shared.legacyDeviceConnect)
    val discord get() = on(Settings.shared.legacyDiscord)
    val scrobbling get() = on(Settings.shared.legacyScrobbling)
    val imports get() = on(Settings.shared.legacyImports)
    val wrapped get() = on(Settings.shared.legacyWrapped)
    val statistics get() = on(Settings.shared.legacyStatistics)
    val recognition get() = on(Settings.shared.legacyRecognition)
    val sponsorBlock get() = on(Settings.shared.legacySponsorBlock)
    val lyrics get() = on(Settings.shared.legacyLyrics)

    /** True when at least one integration page is worth showing. */
    val anyIntegration get() = listenTogether || deviceConnect || discord || scrobbling

    /** Switches off the master switches of features that are disabled, so nothing of them runs. Idempotent. */
    fun sync() {
        if (!Ahu.active) return
        val settings = Settings.shared
        if (!listenTogether) settings.listenTogetherEnabled = false
        if (!deviceConnect) settings.deviceConnectEnabled = false
        if (!discord) settings.enableDiscordIntegration = false
        if (!scrobbling) {
            settings.lastFmEnabled = false
            settings.listenBrainzEnabled = false
        }
        if (!sponsorBlock) settings.sponsorBlockEnabled = false
    }

    /** Snapshot of everything [sync] depends on, for observing changes. */
    fun state(): List<Boolean> = listOf(Ahu.active, listenTogether, deviceConnect, discord, scrobbling, sponsorBlock)
}

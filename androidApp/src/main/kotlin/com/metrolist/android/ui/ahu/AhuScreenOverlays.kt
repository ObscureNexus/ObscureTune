/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.NightMode
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.images.AsyncImage
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.atomic.AtomicLong

/** Time of the last touch or key press anywhere in the window, fed by the activity. */
internal object AhuIdle {
    private val last = AtomicLong(System.currentTimeMillis())

    fun touched() = last.set(System.currentTimeMillis())

    fun idleMillis(): Long = System.currentTimeMillis() - last.get()
}

private const val IDLE_POLL_MS = 5_000L
private const val CLOCK_POLL_MS = 15_000L
private const val MILLIS_PER_MINUTE = 60_000L
private const val PERCENT = 100f
private const val SCREENSAVER_BLACK = 0.94f
private const val SCREENSAVER_TEXT = 0.4f

/**
 * Night handling and the idle screen. At night (the system's night mode) the app is either dimmed by a black layer
 * or switched to the chosen night theme; after the idle time the screen goes almost black and shows artist, title,
 * time and cover faintly until touched.
 */
@Composable
internal fun AhuScreenOverlays(
    title: String?,
    artist: String?,
    thumbnail: String?,
) {
    val settings = Settings.shared
    val night = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    LaunchedEffect(night, settings.nightMode, settings.nightDayTheme, settings.nightNightTheme) {
        if (settings.nightMode == NightMode.THEME) {
            val target = if (night) settings.nightNightTheme else settings.nightDayTheme
            if (settings.themeMode != target) settings.themeMode = target
        }
    }
    if (settings.nightMode == NightMode.DIM && night) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = settings.nightDimPercent / PERCENT)))
    }
    var idle by remember { mutableStateOf(false) }
    val minutes = settings.screensaverMinutes
    LaunchedEffect(minutes) {
        idle = false
        while (minutes > 0) {
            delay(IDLE_POLL_MS)
            if (!idle && AhuIdle.idleMillis() >= minutes * MILLIS_PER_MINUTE) idle = true
        }
    }
    if (idle && minutes > 0) {
        val clock by produceState("", idle) {
            while (true) {
                value = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                delay(CLOCK_POLL_MS)
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = SCREENSAVER_BLACK))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                                if (event.type == PointerEventType.Press) {
                                    AhuIdle.touched()
                                    idle = false
                                }
                            }
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.alpha(SCREENSAVER_TEXT),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (thumbnail != null) AsyncImage(url = thumbnail, contentDescription = null, modifier = Modifier.size(160.dp))
                Text(
                    text = listOfNotNull(artist, title).joinToString("  -  "),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Text(text = clock, style = MaterialTheme.typography.displaySmall, color = Color.White)
            }
        }
    }
}

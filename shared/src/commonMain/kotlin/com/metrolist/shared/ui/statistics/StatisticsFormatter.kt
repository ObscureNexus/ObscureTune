package com.metrolist.shared.ui.statistics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.statistics_duration_hours_minutes
import com.metrolist.shared.generated.resources.statistics_duration_minutes
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.ui.theme.currentAppLocaleList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

internal expect class StatisticsFormatter(
    languageTag: String? = null,
) {
    fun number(value: Long): String

    fun date(value: LocalDate): String

    fun weekday(value: LocalDate): String

    fun month(value: LocalDate): String

    fun hour(value: Int): String
}

@Composable
internal fun rememberStatisticsFormatter(): StatisticsFormatter {
    val language = Settings.shared.appLanguage
    val languageTag =
        if (language.isBlank() || language.equals(GlobalYouTube.SYSTEM, ignoreCase = true)) {
            null
        } else {
            currentAppLocaleList()[0].toLanguageTag()
        }
    return remember(LocalLocale.current, languageTag) { StatisticsFormatter(languageTag) }
}

@Composable
internal fun statisticsDuration(milliseconds: Long): String {
    val hours = milliseconds / 3_600_000
    val minutes = (milliseconds % 3_600_000) / 60_000
    return if (hours > 0) {
        stringResource(
            Res.string.statistics_duration_hours_minutes,
            hours,
            minutes,
        )
    } else {
        stringResource(Res.string.statistics_duration_minutes, minutes)
    }
}

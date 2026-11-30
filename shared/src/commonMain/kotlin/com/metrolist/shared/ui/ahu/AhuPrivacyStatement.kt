package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.privacy_statement_intro
import com.metrolist.shared.generated.resources.privacy_statement_local
import com.metrolist.shared.generated.resources.privacy_statement_local_title
import com.metrolist.shared.generated.resources.privacy_statement_lyrics
import com.metrolist.shared.generated.resources.privacy_statement_lyrics_title
import com.metrolist.shared.generated.resources.privacy_statement_optional
import com.metrolist.shared.generated.resources.privacy_statement_optional_title
import com.metrolist.shared.generated.resources.privacy_statement_youtube
import com.metrolist.shared.generated.resources.privacy_statement_youtube_title
import org.jetbrains.compose.resources.stringResource

/** The privacy statement as plain text in the settings: what leaves the device, to whom, and what stays on it. */
@Composable
internal fun AhuPrivacyStatement() {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(Res.string.privacy_statement_intro), style = MaterialTheme.typography.bodyMedium)
            PrivacySection(stringResource(Res.string.privacy_statement_youtube_title), stringResource(Res.string.privacy_statement_youtube))
            PrivacySection(stringResource(Res.string.privacy_statement_lyrics_title), stringResource(Res.string.privacy_statement_lyrics))
            PrivacySection(
                stringResource(Res.string.privacy_statement_optional_title),
                stringResource(Res.string.privacy_statement_optional),
            )
            PrivacySection(stringResource(Res.string.privacy_statement_local_title), stringResource(Res.string.privacy_statement_local))
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    body: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

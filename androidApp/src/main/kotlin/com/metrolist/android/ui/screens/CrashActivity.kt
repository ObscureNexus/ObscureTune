/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.metrolist.android.MainActivity
import com.metrolist.android.R
import com.metrolist.android.ui.theme.ahuColorScheme
import com.metrolist.android.ui.theme.carbonTypography
import com.metrolist.android.ui.theme.flatColorScheme
import com.metrolist.android.update.GitHubRelease
import com.metrolist.android.utils.CrashHandler
import com.metrolist.android.utils.redactCrashLog
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.crash_close
import com.metrolist.shared.generated.resources.crash_copy_logs
import com.metrolist.shared.generated.resources.crash_description
import com.metrolist.shared.generated.resources.crash_logs
import com.metrolist.shared.generated.resources.crash_no_log
import com.metrolist.shared.generated.resources.crash_paste_id
import com.metrolist.shared.generated.resources.crash_paste_url
import com.metrolist.shared.generated.resources.crash_report_subject
import com.metrolist.shared.generated.resources.crash_restart
import com.metrolist.shared.generated.resources.crash_retry
import com.metrolist.shared.generated.resources.crash_share_logs
import com.metrolist.shared.generated.resources.crash_share_title
import com.metrolist.shared.generated.resources.crash_title
import com.metrolist.shared.generated.resources.crash_updates_action
import com.metrolist.shared.generated.resources.crash_updates_check
import com.metrolist.shared.generated.resources.crash_updates_checking
import com.metrolist.shared.generated.resources.crash_updates_error
import com.metrolist.shared.generated.resources.crash_updates_install
import com.metrolist.shared.generated.resources.crash_updates_no_updates
import com.metrolist.shared.generated.resources.crash_updates_prompt_later
import com.metrolist.shared.generated.resources.crash_updates_prompt_text
import com.metrolist.shared.generated.resources.crash_updates_prompt_title
import com.metrolist.shared.generated.resources.crash_upload
import com.metrolist.shared.generated.resources.crash_upload_disclosure
import com.metrolist.shared.generated.resources.crash_upload_failed
import com.metrolist.shared.generated.resources.crash_uploading
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.AhuThemes
import com.metrolist.shared.ui.ahu.ahuButtonShapes
import com.metrolist.shared.ui.ahu.ahuIconButtonShapes
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.ahu.ahuRowDivider
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.crash.CrashLogsScreen
import com.metrolist.shared.ui.crash.CrashScreenshotHint
import com.metrolist.shared.ui.crash.CrashScreenshotHintText
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.CarbonShapes
import com.metrolist.shared.ui.tv.tvHorizontalScrollFocus
import com.metrolist.shared.ui.tv.tvVerticalScrollFocus
import com.metrolist.shared.ui.utils.setText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CrashActivity : ComponentActivity() {
    private val crashLog by lazy {
        CrashHandler
            .store(this)
            .list()
            .firstOrNull { it.id == intent.getStringExtra(CrashHandler.EXTRA_CRASH_ID) }
            ?.text
            ?: getString(R.string.crash_no_log)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.getStringExtra(CrashHandler.EXTRA_CRASH_ID)?.let { CrashHandler.store(this).acknowledge(it) }
        val failedProcess = intent.getIntExtra(CrashHandler.EXTRA_FAILED_PROCESS, 0)
        intent.removeExtra(CrashHandler.EXTRA_FAILED_PROCESS)
        if (failedProcess > 0 && failedProcess != Process.myPid()) Process.killProcess(failedProcess)
        WindowCompat.enableEdgeToEdge(window)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = true
        }

        setContent {
            val darkTheme = isSystemInDarkTheme()
            // The crash screen wears the chosen theme, so it does not look like a different app. Any failure falls back to plain Material.
            val flat = remember { runCatching { Ahu.carbon }.getOrDefault(false) }
            val mutagen = remember { runCatching { Ahu.mutagenTheme }.getOrDefault(false) }
            val colorScheme =
                remember(darkTheme, flat, mutagen) {
                    runCatching {
                        when {
                            flat -> flatColorScheme(Settings.shared.themeMode)
                            mutagen -> ahuColorScheme()
                            else -> null
                        }
                    }.getOrNull() ?: if (darkTheme) darkColorScheme() else lightColorScheme()
                }
            val lightBars = colorScheme.surface.luminance() > LIGHT_SURFACE
            val typography =
                remember(flat) {
                    if (flat) runCatching { carbonTypography(AhuThemes.font(Settings.shared.themeMode)) }.getOrNull() else null
                } ?: Typography()
            SideEffect {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    // Android 7 only supports light navigation icons.
                    val navigationBarColor =
                        if (Build.VERSION.SDK_INT <
                            Build.VERSION_CODES.O
                        ) {
                            darkColorScheme().surface
                        } else {
                            colorScheme.surface
                        }
                    @Suppress("DEPRECATION")
                    window.navigationBarColor = navigationBarColor.toArgb()
                }
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = lightBars
                    isAppearanceLightNavigationBars = lightBars
                }
            }
            MaterialTheme(colorScheme = colorScheme, typography = typography, shapes = if (flat) CarbonShapes else Shapes()) {
                CompositionLocalProvider(
                    LocalIsTv provides
                        (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION),
                ) {
                    var showLogs by remember { mutableStateOf(intent.action == CrashHandler.ACTION_LOGS) }
                    val clipboard = LocalClipboard.current
                    val scope = rememberCoroutineScope()
                    if (showLogs) {
                        CrashLogsScreen(CrashHandler.store(this), onClose = {
                            if (intent.action == CrashHandler.ACTION_LOGS) finish() else showLogs = false
                        }, onShare = ::shareCrashLog)
                    } else {
                        CrashScreen(
                            crashLog = crashLog,
                            onClose = { finishAffinity() },
                            onRestart = {
                                startActivity(
                                    Intent(
                                        this,
                                        MainActivity::class.java,
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                                )
                                finishAffinity()
                            },
                            onCopy = { scope.launch { clipboard.setText(crashLog) } },
                            onLogs = { showLogs = true },
                            onShare = { shareCrashLog(redactCrashLog(crashLog)) },
                        )
                    }
                }
            }
        }
    }

    private fun shareCrashLog(crashLog: String) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "metrolist_crash_$timestamp.txt"
            val crashDir = File(cacheDir, "crashes").apply { mkdirs() }
            val crashFile = File(crashDir, fileName)
            crashFile.writeText(crashLog)

            val uri =
                FileProvider.getUriForFile(
                    this,
                    "$packageName.fileprovider",
                    crashFile,
                )

            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, crashLog)
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crash_report_subject))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

            startActivity(Intent.createChooser(shareIntent, getString(R.string.crash_share_title)))
        } catch (_: Exception) {
            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, crashLog)
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crash_report_subject))
                }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.crash_share_title)))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrashScreen(
    crashLog: String,
    onClose: () -> Unit,
    onRestart: () -> Unit,
    onCopy: () -> Unit,
    onLogs: () -> Unit,
    onShare: () -> Unit,
) {
    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()
    CrashScreenshotHint(onCopy = onCopy, onShare = onShare)
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.crash_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                actions = {
                    IconButton(onClick = onClose, shapes = ahuIconButtonShapes()) {
                        Icon(
                            MetrolistIcons.Outlined.Close,
                            contentDescription = stringResource(Res.string.crash_close),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                modifier = Modifier.ahuRowDivider(),
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(verticalScrollState)
                    .tvVerticalScrollFocus(verticalScrollState),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.crash_description),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            CrashScreenshotHintText()

            Spacer(modifier = Modifier.height(16.dp))

            val labels =
                listOf(
                    stringResource(Res.string.crash_restart),
                    stringResource(Res.string.crash_copy_logs),
                    stringResource(Res.string.crash_logs),
                )
            val actions = listOf(onRestart, onCopy, onLogs)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEachIndexed { index, label ->
                    FilledTonalButton(
                        onClick = actions[index],
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shapes = ahuButtonShapes(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                    ) {
                        Text(label, textAlign = TextAlign.Center)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onShare,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shapes = ahuButtonShapes(),
            ) {
                Icon(MetrolistIcons.Outlined.Share, contentDescription = null)
                Text(stringResource(Res.string.crash_share_logs), modifier = Modifier.padding(start = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(ahuRounded(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ahuRounded(16.dp))
                        .padding(16.dp),
            ) {
                Text(
                    text = redactCrashLog(crashLog),
                    style =
                        MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.horizontalScroll(horizontalScrollState).tvHorizontalScrollFocus(horizontalScrollState),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private const val LIGHT_SURFACE = 0.5f

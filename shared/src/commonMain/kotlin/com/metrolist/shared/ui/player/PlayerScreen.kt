package com.metrolist.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.playback_reconnecting
import com.metrolist.shared.generated.resources.switch_to_audio
import com.metrolist.shared.generated.resources.switch_to_video
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsInPipMode
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.ahu.AhuPlayerPane
import com.metrolist.shared.ui.components.BottomSheetState
import com.metrolist.shared.ui.components.LoadingScreen
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackEventKind
import com.metrolist.shared.youtube.playback.PlaybackEventLog
import org.jetbrains.compose.resources.stringResource

/** The full-screen player: the player pane of the three-column layout on its own, for windows too narrow for the columns. */
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    bottomSheetState: BottomSheetState,
    onClose: () -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    onNavigateToIntegrations: () -> Unit = {},
    modifier: Modifier = Modifier,
    onLyricsVisibleChange: (Boolean) -> Unit = {},
    isScreenVisible: Boolean = true,
) {
    val isPlayerContentVisible by remember(bottomSheetState) {
        derivedStateOf { bottomSheetState.value > bottomSheetState.collapsedBound && !bottomSheetState.isCollapsed }
    }
    val isInPipMode = LocalIsInPipMode.current
    val playerContentState =
        resolvePlayerContentState(
            isContentVisible = isPlayerContentVisible,
            isSettledExpanded = bottomSheetState.isSettledExpanded,
            isScreenVisible = isScreenVisible,
            isInPipMode = isInPipMode,
        )
    val collecting = isPlayerContentVisible && isScreenVisible
    val uiState by viewModel.uiState.collectWhilePlayerActive(collecting)
    val currentSong = uiState.currentSong
    SideEffect { onLyricsVisibleChange(uiState.isLyricsVisible) }

    val platform = LocalPlayerPlatform.current
    val playerConnection = LocalPlayerSession.current
    val isReconnecting by playerConnection?.isReconnecting?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(false) }
    val isPlaybackLoading by playerConnection?.isPlaybackLoading?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(false) }
    val playbackResource by playerConnection?.currentPlaybackResource?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(null) }

    LaunchedEffect(collecting, playbackResource?.videoId, currentSong?.id) {
        val mediaId = playerConnection?.currentPlaybackResource?.value?.videoId
        val metadataId = currentSong?.id
        if (collecting && mediaId != null && metadataId != null && mediaId != metadataId) {
            PlaybackEventLog.info(
                PlaybackEventKind.PLAYER,
                "Full player media and displayed metadata IDs differ.",
                videoId = mediaId,
                details =
                    mapOf(
                        "mediaId" to mediaId,
                        "metadataId" to metadataId,
                        "isPlaybackLoading" to isPlaybackLoading.toString(),
                    ),
            )
        }
    }

    val isListenTogetherGuest = platform.isListenTogetherGuest()
    val castState by playerConnection?.castState?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(CastState()) }
    var showDeviceConnectSheet by remember { mutableStateOf(false) }
    val openCastDialog = platform.rememberCastDialogLauncher { showDeviceConnectSheet = true }
    val isVideoModeActive by playerConnection?.isVideoModeActive?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(false) }
    val isVideoModeResolving by playerConnection?.isVideoModeResolving?.collectWhilePlayerActive(collecting)
        ?: remember { mutableStateOf(false) }
    val showVideoButton =
        platform.supportsVideoPlayback &&
            shouldShowVideoButton(
                isListenTogetherGuest = isListenTogetherGuest,
                hideVideoSongs = Settings.shared.hideVideoSongs,
                videoPlaybackEnabled = Settings.shared.musicVideoPlaybackEnabled,
                songId = currentSong?.id,
                musicVideoType = currentSong?.musicVideoType,
                isLocalSong = currentSong?.isLocal == true,
                isUploadedSong = currentSong?.isUploaded == true,
            )

    var showPlayerMenu by remember { mutableStateOf(false) }
    var showSongDetails by remember { mutableStateOf(false) }

    val isPlayerBackHandlerEnabled by remember(bottomSheetState) {
        derivedStateOf { bottomSheetState.progress > 0.2f && !bottomSheetState.isDismissed }
    }
    NavigationBackHandler(enabled = isPlayerBackHandlerEnabled) {
        if (uiState.isQueueVisible) viewModel.setQueueVisible(false) else onClose()
    }

    val textColor = MaterialTheme.colorScheme.onSurface
    platform.PlayerWindowEffects(
        hideSystemBars = false,
        lockLandscape = false,
        lightStatusBars = (textColor.luminance() < 0.5f).takeIf { playerContentState.isVisible },
    )

    val isTv = LocalIsTv.current
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .focusGroup(),
    ) {
        // Phone landscape has no room above the controls, so cast and the audio/video switch move into the player menu.
        val landscapeMenuActions =
            if (!isTv && playerLayoutMode(maxWidth, maxHeight) == PlayerLayoutMode.LANDSCAPE) {
                buildList {
                    if (showVideoButton) {
                        add(
                            PlayerMenuAction(
                                icon =
                                    if (isVideoModeActive) {
                                        MetrolistIcons.Outlined.Headphones
                                    } else {
                                        MetrolistIcons.Outlined.SmartDisplay
                                    },
                                title =
                                    stringResource(
                                        if (isVideoModeActive) Res.string.switch_to_audio else Res.string.switch_to_video,
                                    ),
                                isLoading = isVideoModeResolving,
                                onClick = {
                                    showPlayerMenu = false
                                    playerConnection?.setVideoMode(!isVideoModeActive)
                                },
                            ),
                        )
                    }
                    if (!isListenTogetherGuest && platform.supportsCasting && Settings.shared.castEnabled) {
                        add(
                            PlayerMenuAction(
                                icon = if (castState.isConnected) MetrolistIcons.Filled.Cast else MetrolistIcons.Outlined.Cast,
                                title = stringResource(Res.string.cast),
                                onClick = {
                                    showPlayerMenu = false
                                    openCastDialog()
                                },
                            ),
                        )
                    }
                }
            } else {
                emptyList()
            }

        CompositionLocalProvider(
            LocalPlayerContentActive provides playerContentState.isActive,
            LocalPlayerPositionActive provides playerContentState.isPositionActive,
        ) {
            if (isPlayerContentVisible && !isInPipMode) {
                AhuPlayerPane(
                    viewModel = viewModel,
                    compact = true,
                    onCollapse = { bottomSheetState.collapseSoft() },
                    onMenu = { showPlayerMenu = true },
                    onNavigateToArtist = { artistId ->
                        bottomSheetState.collapseSoft()
                        onNavigateToArtist(artistId)
                    },
                    onNavigateToAlbum = { albumId ->
                        bottomSheetState.collapseSoft()
                        onNavigateToAlbum(albumId)
                    },
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }

            if (isReconnecting) {
                Text(
                    text = stringResource(Res.string.playback_reconnecting),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(8.dp),
                )
            }

            // A Listen Together guest has no play button that could show the loading state.
            if (playerContentState.isActive && isListenTogetherGuest && isPlaybackLoading && !isReconnecting) {
                LoadingScreen()
            }

            if (showDeviceConnectSheet) {
                platform.DeviceConnectSheet(
                    onDismiss = { showDeviceConnectSheet = false },
                    onNavigateToIntegrations = {
                        showDeviceConnectSheet = false
                        onNavigateToIntegrations()
                    },
                )
            }

            PopupVisibility(visible = showPlayerMenu) {
                platform.PlayerMenu(
                    viewModel = viewModel,
                    onDismiss = { showPlayerMenu = false },
                    onNavigateToAlbum = onNavigateToAlbum,
                    onNavigateToArtist = onNavigateToArtist,
                    onNavigateToListenTogether = onNavigateToListenTogether,
                    onShowSongDetails = {
                        showPlayerMenu = false
                        showSongDetails = true
                    },
                    extraActions = landscapeMenuActions,
                )
            }

            PopupVisibility(visible = showSongDetails) {
                platform.SongDetailsSheet(viewModel = viewModel, onDismiss = { showSongDetails = false })
            }
        }
    }
}

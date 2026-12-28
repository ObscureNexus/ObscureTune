/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.ahu_audio
import com.metrolist.shared.generated.resources.ahu_player_empty
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.remove_download
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.MusicEffectsSheet
import com.metrolist.shared.ui.components.PlayerPrimaryControls
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.LocalPlayerPlatform
import com.metrolist.shared.ui.player.PlayerArtistLine
import com.metrolist.shared.ui.player.PlayerProgressSlider
import com.metrolist.shared.ui.player.QueueScreen
import com.metrolist.shared.ui.theme.rememberReducedMotion
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private const val REPEAT_OFF = 0
private const val REPEAT_ONE = 1
private const val MILLIS_PER_SECOND = 1000L

/** How far a list has to be scrolled before the tab header hides or returns. */
private val HEADER_SCROLL_DISTANCE = 24.dp

/**
 * Right pane of the AHU three-pane layout: the current track with large transport controls.
 * It replaces the mini player and the expanded player while all three panes are visible.
 */
@Composable
fun AhuPlayerPane(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onCollapse: (() -> Unit)? = null,
    onMenu: (() -> Unit)? = null,
    onNavigateToArtist: ((String) -> Unit)? = null,
    onNavigateToAlbum: ((String) -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isPlaybackLoading.collectAsState()
    val song =
        uiState.currentSong ?: run {
            if (!compact) EmptyPlayerPane(modifier)
            return
        }
    var showAudio by remember { mutableStateOf(false) }
    var showEffects by remember { mutableStateOf(false) }
    var showSleepTimer by remember { mutableStateOf(false) }
    val hiddenTabs = PlayerPaneTab.hidden(Settings.shared.playerPaneTabsHidden)
    val videoTabAvailable =
        PlayerPaneTab.VIDEO !in hiddenTabs && Settings.shared.musicVideoPlaybackEnabled && uiState.isVideoAvailable
    var videoSelected by remember(song.id) { mutableStateOf(false) }
    // The stand-alone (full-screen) pane opens on the queue; next to the queue pane the default is the cover.
    val savedName = if (compact) Settings.shared.playerPaneTabCompact else Settings.shared.playerPaneTab
    val savedTab = runCatching { PlayerPaneTab.valueOf(savedName) }.getOrDefault(if (compact) PlayerPaneTab.QUEUE else PlayerPaneTab.COVER)
    // The queue tab exists only when the pane stands alone (small displays); next to the queue pane it would repeat it.
    val tabs =
        PlayerPaneTab.ordered(Settings.shared.playerPaneTabOrder).filter {
            it !in hiddenTabs &&
                (it != PlayerPaneTab.VIDEO || videoTabAvailable) &&
                (it != PlayerPaneTab.QUEUE || compact) &&
                (it != PlayerPaneTab.LYRICS || Legacy.lyrics) &&
                (it != PlayerPaneTab.COMMENTS || Settings.shared.showComments)
        }
    val tab =
        if (videoSelected && videoTabAvailable) {
            PlayerPaneTab.VIDEO
        } else {
            savedTab.takeIf { it in tabs && it != PlayerPaneTab.VIDEO } ?: tabs.first()
        }
    val selectTab: (PlayerPaneTab) -> Unit = {
        videoSelected = it == PlayerPaneTab.VIDEO
        if (it != PlayerPaneTab.VIDEO) {
            if (compact) Settings.shared.playerPaneTabCompact = it.name else Settings.shared.playerPaneTab = it.name
        }
    }
    // The video only plays while its tab is open; leaving the tab (or the song) returns to audio.
    LaunchedEffect(videoSelected) { if (videoSelected) viewModel.setVideoMode(true) }
    DisposableEffect(videoSelected) { onDispose { if (videoSelected) viewModel.setVideoMode(false) } }
    var showSongActions by remember { mutableStateOf(false) }
    val seekSeconds = Settings.shared.seekDurationSeconds

    BoxWithConstraints(
        // The same ground as the start page and the library, full screen and next to the queue.
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        // On a low display the controls shrink and the title shares one line, so the tab content keeps some room.
        val tight = maxHeight < TIGHT_HEIGHT
        val cellHeight = if (tight) TIGHT_CELL_HEIGHT else Ahu.MIN_TOUCH_DP.dp
        // The stand-alone pane hides its tab header while a list is scrolled down and shows it again on the way up.
        var headerVisible by remember { mutableStateOf(true) }
        LaunchedEffect(tab) { headerVisible = true }
        val scrollThreshold = with(LocalDensity.current) { HEADER_SCROLL_DISTANCE.toPx() }
        val hideHeaderOnScroll =
            remember(compact, scrollThreshold) {
                object : NestedScrollConnection {
                    private var travelled = 0f

                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset {
                        if (!compact) return Offset.Zero
                        if (available.y * travelled < 0f) travelled = 0f
                        travelled += available.y
                        if (travelled < -scrollThreshold) {
                            headerVisible = false
                        } else if (travelled > scrollThreshold) {
                            headerVisible = true
                        }
                        return Offset.Zero
                    }
                }
            }
        // No bottom padding: like the queue, the pane runs down to the system bar.
        val reducedMotion = rememberReducedMotion()
        // The maximize button of the tab bar slides the title and the player buttons away, so the tab content takes their room.
        var maximized by remember { mutableStateOf(false) }
        val slideIn =
            if (reducedMotion) {
                EnterTransition.None
            } else {
                expandVertically(tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized)) + fadeIn(tween(AhuMotion.SLIDE_PANE))
            }
        val slideOut =
            if (reducedMotion) {
                ExitTransition.None
            } else {
                shrinkVertically(tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized)) + fadeOut(tween(AhuMotion.SLIDE_PANE))
            }
        var swipeOffset by remember { mutableFloatStateOf(0f) }
        var swipeCommit by remember { mutableStateOf(false) }
        // How far the header marks the next tab: -1 to 1, 0 at rest. It only follows the finger, not the second half of a swipe.
        var tabProgress by remember { mutableFloatStateOf(0f) }
        var swipeWidth by remember { mutableFloatStateOf(1f) }
        val swipeScope = rememberCoroutineScope()
        Column(Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = headerVisible || !compact,
                enter =
                    if (reducedMotion) {
                        EnterTransition.None
                    } else {
                        expandVertically(tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized)) +
                            fadeIn(tween(AhuMotion.SLIDE_PANE))
                    },
                exit =
                    if (reducedMotion) {
                        ExitTransition.None
                    } else {
                        shrinkVertically(tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized)) +
                            fadeOut(tween(AhuMotion.SLIDE_PANE))
                    },
            ) {
                AhuPaneTabs(
                    selected = tab,
                    onSelect = selectTab,
                    tabs = tabs,
                    swipeProgress = { tabProgress },
                    maximized = maximized,
                    onToggleMaximize = { maximized = !maximized },
                    leading =
                        if (compact &&
                            onCollapse != null
                        ) {
                            { PaneEdgeButton(MetrolistIcons.Rounded.KeyboardArrowDown, stringResource(Res.string.collapse), onCollapse) }
                        } else {
                            null
                        },
                    trailing =
                        if (onMenu != null) {
                            { PaneEdgeButton(MetrolistIcons.Rounded.MoreVert, stringResource(Res.string.more_options), onMenu) }
                        } else {
                            null
                        },
                )
            }
            // Like the full-screen player, the pane runs edge to edge, with no margins or gaps between the blocks.
            Column(Modifier.fillMaxWidth().weight(1f)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .nestedScroll(hideHeaderOnScroll)
                        .onSizeChanged { swipeWidth = it.width.toFloat().coerceAtLeast(1f) }
                        .pointerInput(tabs, tab) {
                            // The pane follows the finger; letting go past the threshold pushes it out and the neighbour in.
                            val limit = SWIPE_TAB_DISTANCE.toPx()
                            val width = size.width.toFloat()
                            val instant = reducedMotion || Settings.shared.liteMode
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    val towards = tabs.getOrNull(tabs.indexOf(tab) + if (swipeOffset + amount < 0) 1 else -1)
                                    // Without a neighbour the pane gives only a little, so the end of the row is felt.
                                    swipeOffset += if (towards != null) amount else amount * SWIPE_EDGE_RESISTANCE
                                    tabProgress = if (towards != null) (-swipeOffset / swipeWidth).coerceIn(-1f, 1f) else 0f
                                },
                                onDragEnd = {
                                    val travelled = swipeOffset
                                    val towards = tabs.getOrNull(tabs.indexOf(tab) + if (travelled < 0) 1 else -1)
                                    swipeScope.launch {
                                        if (towards != null && abs(travelled) > limit) {
                                            val direction = if (travelled < 0) 1f else -1f
                                            if (instant) {
                                                selectTab(towards)
                                                swipeOffset = 0f
                                                tabProgress = 0f
                                            } else {
                                                swipeCommit = true
                                                animate(travelled, -direction * width, animationSpec = tween(SWIPE_OUT_MS)) { value, _ ->
                                                    swipeOffset = value
                                                    tabProgress = (-value / width).coerceIn(-1f, 1f)
                                                }
                                                selectTab(towards)
                                                tabProgress = 0f
                                                swipeOffset = direction * width
                                                animate(
                                                    swipeOffset,
                                                    0f,
                                                    animationSpec = tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized),
                                                ) { value, _ -> swipeOffset = value }
                                                swipeCommit = false
                                            }
                                        } else {
                                            animate(
                                                travelled,
                                                0f,
                                                animationSpec = tween(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized),
                                            ) { value, _ ->
                                                swipeOffset = value
                                                tabProgress = (-value / width).coerceIn(-1f, 1f)
                                            }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    swipeScope.launch {
                                        animate(swipeOffset, 0f) { value, _ ->
                                            swipeOffset = value
                                            tabProgress = (-value / swipeWidth).coerceIn(-1f, 1f)
                                        }
                                    }
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val order = PlayerPaneTab.ordered(Settings.shared.playerPaneTabOrder)
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = {
                            if (reducedMotion || Settings.shared.liteMode || swipeCommit) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                // The frame is pushed aside: the old pane leaves in one direction while the new one follows
                                // from the other side, both at the same pace and without a fade.
                                val forward = order.indexOf(targetState) > order.indexOf(initialState)
                                val spec = tween<IntOffset>(AhuMotion.SLIDE_PANE, easing = AhuMotion.Emphasized)
                                slideInHorizontally(spec) { full -> if (forward) full else -full } togetherWith
                                    slideOutHorizontally(spec) { full -> if (forward) -full else full }
                            }
                        },
                        modifier = Modifier.fillMaxSize().clipToBounds().graphicsLayer { translationX = swipeOffset },
                        label = "playerPaneTab",
                    ) { shownTab ->
                        when (shownTab) {
                            PlayerPaneTab.CODECS -> {
                                AhuTechPanel(viewModel, song.id, framed = false)
                            }

                            PlayerPaneTab.LYRICS -> {
                                AhuLyricsPane(viewModel)
                            }

                            PlayerPaneTab.RELATED -> {
                                AhuRelatedList(viewModel, song.id, framed = false)
                            }

                            PlayerPaneTab.COMMENTS -> {
                                AhuCommentsPane(song.id)
                            }

                            PlayerPaneTab.QUEUE -> {
                                QueueScreen(
                                    onClose = {},
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize(),
                                    backHandlerEnabled = false,
                                    handleDismissalBack = false,
                                    showCollapse = false,
                                    headerScrolls = true,
                                )
                            }

                            PlayerPaneTab.VIDEO -> {
                                LocalPlayerPlatform.current.MusicVideoSurface(
                                    modifier = Modifier.fillMaxWidth().aspectRatio(VIDEO_ASPECT),
                                    cornerRadius = 0.dp,
                                    fillContainer = true,
                                    showControls = false,
                                    useSurfaceView = false,
                                    onFullscreenClick = null,
                                    onPiPClick = null,
                                )
                            }

                            PlayerPaneTab.COVER -> {
                                val coverGestures =
                                    if (Settings.shared.ahuGestureMode) {
                                        Modifier.fillMaxSize().ahuCoverGestures(
                                            viewModel,
                                        )
                                    } else {
                                        Modifier
                                    }
                                Box(coverGestures, contentAlignment = Alignment.Center) {
                                    AsyncImage(
                                        url = song.displayThumbnail,
                                        contentDescription = null,
                                        modifier =
                                            Modifier
                                                .aspectRatio(1f)
                                                .clip(ahuRounded(if (Ahu.carbon) 0.dp else 8.dp))
                                                .then(
                                                    // The cover opens the album, unless the gesture mode uses a tap for play and pause.
                                                    song.albumId
                                                        ?.takeIf {
                                                            it.isNotBlank() && onNavigateToAlbum != null &&
                                                                !Settings.shared.ahuGestureMode
                                                        }?.let { albumId ->
                                                            Modifier.clickable { onNavigateToAlbum?.invoke(albumId) }
                                                        }
                                                        ?: Modifier,
                                                ),
                                    )
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(visible = !maximized, enter = slideIn, exit = slideOut) {
                    Column {
                        // On a small display the queue tab needs the room; the running song is highlighted in the list anyway.
                        val titleInSeekBar = Settings.shared.ahuTitleInSeekBar
                        val showTitleFrame = !titleInSeekBar && !(compact && tab == PlayerPaneTab.QUEUE)
                        if (showTitleFrame && tight) {
                            val muted = SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text =
                                    buildAnnotatedString {
                                        append(song.title)
                                        withStyle(muted) { append("  ·  ") }
                                        song.artists.forEachIndexed { index, artist ->
                                            if (index > 0) withStyle(muted) { append(", ") }
                                            val id = artist.id
                                            if (id != null && onNavigateToArtist != null) {
                                                withLink(
                                                    LinkAnnotation.Clickable(
                                                        "artist",
                                                        TextLinkStyles(muted),
                                                    ) { onNavigateToArtist(id) },
                                                ) {
                                                    append(artist.name)
                                                }
                                            } else {
                                                withStyle(muted) { append(artist.name) }
                                            }
                                        }
                                    },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .ahuEdges(MaterialTheme.colorScheme.outline, top = true)
                                        .padding(horizontal = AhuSpacing.M, vertical = AhuSpacing.S),
                            )
                        } else if (showTitleFrame) {
                            // A line above the title frame separates it from the cover, like the lines around the seek bar.
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .ahuEdges(MaterialTheme.colorScheme.outline, top = true)
                                    .padding(horizontal = AhuSpacing.M, vertical = AhuSpacing.S),
                            ) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (onNavigateToArtist != null) {
                                    // Each artist is a link to its page; a long list scrolls like the artist line of the upstream player.
                                    PlayerArtistLine(
                                        artists = song.artists,
                                        onNavigateToArtist = onNavigateToArtist,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Text(
                                        text = song.artists.joinToString(", ") { it.name },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
                AhuStatusBanners(viewModel)
                AnimatedVisibility(visible = !maximized, enter = slideIn, exit = slideOut) {
                    Column {
                        AhuSeekFrame(
                            viewModel = viewModel,
                            duration = uiState.duration,
                            songId = song.id,
                            isLive = uiState.isResourceLive,
                            height = cellHeight,
                            title =
                                if (Settings.shared.ahuTitleInSeekBar) {
                                    listOfNotNull(song.title, song.artists.joinToString(", ") { it.name }.takeIf { it.isNotBlank() })
                                        .joinToString("  ·  ")
                                } else {
                                    null
                                },
                        )
                        val cells = AhuPlayerCells.current()
                        val cellContext =
                            PlayerCellContext(
                                viewModel = viewModel,
                                uiState = uiState,
                                song = song,
                                isLoading = isLoading,
                                seekSeconds = seekSeconds,
                                onSongActions = { showSongActions = true },
                                onAudio = { showAudio = true },
                                onEffects = { showEffects = true },
                                onSleepTimer = { showSleepTimer = true },
                            )
                        // Transport block: left grid, centre at twice the height of the lower buttons, right grid. Every slot is configurable.
                        Row(
                            modifier = Modifier.fillMaxWidth().height(cellHeight * 2),
                            horizontalArrangement = Arrangement.spacedBy(AHU_GAP),
                        ) {
                            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(AHU_GAP)) {
                                PlayerCellView(cells[0], cellContext, Modifier.weight(1f).fillMaxWidth())
                                PlayerCellView(cells[1], cellContext, Modifier.weight(1f).fillMaxWidth())
                            }
                            PlayerCellView(
                                cells[AhuPlayerCells.CENTER_SLOT],
                                cellContext,
                                Modifier.weight(1.6f).fillMaxHeight(),
                                center = true,
                            )
                            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(AHU_GAP)) {
                                PlayerCellView(cells[3], cellContext, Modifier.weight(1f).fillMaxWidth(), endEdge = false)
                                PlayerCellView(cells[4], cellContext, Modifier.weight(1f).fillMaxWidth(), endEdge = false)
                            }
                        }
                        // The buttons keep equal widths even on a narrow pane instead of growing to their minimum size.
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                            if (Settings.shared.ahuPlayerBottomRow) {
                                PlayerButtonRow(AhuPlayerCells.TRANSPORT_SLOTS until AhuPlayerCells.SLOTS, cells, cellContext, cellHeight)
                            }
                            if (Settings.shared.ahuPlayerSecondRow) {
                                PlayerButtonRow(AhuPlayerCells.SLOTS until AhuPlayerCells.TOTAL_SLOTS, cells, cellContext, cellHeight)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showSongActions) AhuSongActionsSheet(viewModel = viewModel, onDismiss = { showSongActions = false })
    if (showEffects) MusicEffectsSheet(onDismiss = { showEffects = false })
    if (showAudio) AhuAudioSheet(viewModel = viewModel, onDismiss = { showAudio = false })
    if (showSleepTimer) AhuSleepTimerDialog(onDismiss = { showSleepTimer = false })
}

@Composable
private fun PlayerButtonRow(
    slots: IntRange,
    cells: List<AhuCell>,
    context: PlayerCellContext,
    cellHeight: Dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AHU_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (slot in slots) {
            PlayerCellView(cells[slot], context, Modifier.weight(1f).height(cellHeight), endEdge = slot != slots.last)
        }
    }
}

/** The sleep timer dialog, wired to the session the same way the full player does it. */
@Composable
fun AhuSleepTimerDialog(onDismiss: () -> Unit) {
    val session = LocalPlayerSession.current ?: return
    val state by session.sleepTimerState.collectAsState()
    SleepTimerDialog(
        state = state,
        onDismiss = onDismiss,
        onStart = { durationMs, fadeOut, finishCurrentSong -> session.startSleepTimer(durationMs, fadeOut, finishCurrentSong) },
        onStopAfterCurrentSong = { fadeOut -> session.stopAfterCurrentSong(fadeOut) },
        onStopAfterTracks = { count, fadeOut -> session.stopAfterTracks(count, fadeOut) },
        onCancelTimer = session::cancelSleepTimer,
    )
}

/** What one player button needs to run its function. */
private class PlayerCellContext(
    val viewModel: PlayerViewModel,
    val uiState: PlayerViewModel.PlayerUiState,
    val song: PlayerViewModel.SongUiModel,
    val isLoading: Boolean,
    val seekSeconds: Int,
    val onSongActions: () -> Unit,
    val onAudio: () -> Unit,
    val onEffects: () -> Unit,
    val onSleepTimer: () -> Unit,
)

/** One player button of any slot. The centre slot is drawn large and filled; any function can sit there. */
@Composable
private fun PlayerCellView(
    kind: AhuCell,
    context: PlayerCellContext,
    modifier: Modifier,
    center: Boolean = false,
    endEdge: Boolean = true,
) {
    val viewModel = context.viewModel
    val uiState = context.uiState
    val session = LocalPlayerSession.current
    val downloads = LocalAhuHostAudio.current?.downloads
    val downloaded by remember(downloads, context.song.id, kind) {
        if (kind == AhuCell.DOWNLOAD) downloads?.observeDownloaded(context.song.id) ?: flowOf(false) else flowOf(false)
    }.collectAsState(false)
    val speed by (session?.playbackSpeedFlow ?: remember { MutableStateFlow(1f) }).collectAsState()
    val sleepState by (session?.sleepTimerState ?: remember { MutableStateFlow(SleepTimerState()) }).collectAsState()
    val shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape
    val seekMillis = context.seekSeconds * MILLIS_PER_SECOND
    val icon: ImageVector =
        when (kind) {
            AhuCell.PLAY_PAUSE -> if (uiState.isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow
            AhuCell.LIKE -> if (uiState.isLiked) MetrolistIcons.Filled.Favorite else kind.icon
            AhuCell.DOWNLOAD -> if (downloaded) MetrolistIcons.Outlined.OfflinePin else kind.icon
            AhuCell.REPEAT -> if (uiState.repeatMode == REPEAT_ONE) MetrolistIcons.Rounded.RepeatOne else kind.icon
            else -> kind.icon
        }
    val enabled = kind != AhuCell.VIDEO || uiState.isVideoAvailable
    val description =
        when (kind) {
            AhuCell.PLAY_PAUSE -> stringResource(if (uiState.isPlaying) Res.string.pause else Res.string.play)
            AhuCell.LIKE -> stringResource(if (uiState.isLiked) Res.string.unlike else Res.string.action_like)
            AhuCell.DOWNLOAD -> stringResource(if (downloaded) Res.string.remove_download else Res.string.action_download)
            else -> kind.title()
        }
    val onClick: () -> Unit =
        when (kind) {
            AhuCell.PLAY_PAUSE -> viewModel::togglePlayPause
            AhuCell.PREVIOUS -> viewModel::previous
            AhuCell.NEXT -> viewModel::next
            AhuCell.REWIND -> ({ viewModel.seekBy(-seekMillis) })
            AhuCell.FORWARD -> ({ viewModel.seekBy(seekMillis) })
            AhuCell.RADIO -> ({ viewModel.startRadio(context.song.toSongItem()) })
            AhuCell.SONG_ACTIONS -> context.onSongActions
            AhuCell.LIKE -> viewModel::toggleLike
            AhuCell.SHUFFLE -> viewModel::toggleShuffle
            AhuCell.REPEAT -> viewModel::toggleRepeat
            AhuCell.AUDIO -> context.onAudio
            AhuCell.EFFECTS -> context.onEffects
            AhuCell.SHARE -> viewModel::shareSong
            AhuCell.SLEEP_TIMER -> context.onSleepTimer
            AhuCell.VIDEO -> viewModel::toggleVideoMode
            AhuCell.DOWNLOAD -> ({ downloads?.toggle(context.song.toSongItem(), downloaded) })
            AhuCell.SPEED -> ({ session?.setPlaybackSpeed(nextSpeed(speed)) })
            AhuCell.PRIVATE -> ({ Settings.shared.pauseListenHistory = !Settings.shared.pauseListenHistory })
        }
    val checked =
        when (kind) {
            AhuCell.LIKE -> uiState.isLiked
            AhuCell.SHUFFLE -> uiState.isShuffleOn
            AhuCell.REPEAT -> uiState.repeatMode != REPEAT_OFF
            AhuCell.AUDIO -> Settings.shared.audioBoostDb > 0f
            AhuCell.EFFECTS -> !Settings.shared.musicEffects.isIdentity
            AhuCell.SLEEP_TIMER -> sleepState.isActive
            AhuCell.VIDEO -> uiState.isVideoModeActive
            AhuCell.DOWNLOAD -> downloaded
            AhuCell.SPEED -> speed != 1f
            AhuCell.PRIVATE -> Settings.shared.pauseListenHistory
            else -> false
        }
    val seekLabel = if (kind == AhuCell.REWIND || kind == AhuCell.FORWARD) context.seekSeconds else null
    val content: @Composable () -> Unit = {
        when {
            kind == AhuCell.PLAY_PAUSE && context.isLoading -> {
                ContainedLoadingIndicator(Modifier.size(if (center) 32.dp else 24.dp))
            }

            kind == AhuCell.SPEED -> {
                Text(text = speedLabel(speed), style = MaterialTheme.typography.titleMedium)
            }

            seekLabel != null -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp).graphicsLayer { scaleX = if (kind == AhuCell.FORWARD) 1f else -1f },
                    )
                    Text(text = seekLabel.toString(), style = MaterialTheme.typography.labelSmall)
                }
            }

            else -> {
                Icon(icon, contentDescription = null, modifier = Modifier.size(if (center) 48.dp else 28.dp))
            }
        }
    }
    val buttonModifier =
        modifier.ahuCellBorder(endEdge).focusOutline(shape).semantics {
            contentDescription = description
        }
    if (center && kind.isToggle) {
        FilledIconToggleButton(
            checked = checked,
            onCheckedChange = { onClick() },
            enabled = enabled,
            shape = shape,
            modifier = buttonModifier,
            content = content,
        )
    } else if (center) {
        FilledIconButton(onClick = onClick, enabled = enabled, shape = shape, modifier = buttonModifier, content = content)
    } else if (kind.isToggle) {
        FilledTonalIconToggleButton(
            checked = checked,
            onCheckedChange = { onClick() },
            enabled = enabled,
            shape = shape,
            modifier = buttonModifier,
            content = content,
        )
    } else {
        FilledTonalIconButton(onClick = onClick, enabled = enabled, shape = shape, modifier = buttonModifier, content = content)
    }
}

private val SPEED_STEPS = listOf(1f, 1.25f, 1.5f, 0.75f)

/** The next playback speed in the cycle 1x, 1.25x, 1.5x, 0.75x. */
private fun nextSpeed(current: Float): Float =
    SPEED_STEPS[
        (SPEED_STEPS.indexOfFirst { abs(it - current) < SPEED_EPSILON } + 1) %
            SPEED_STEPS.size,
    ]

private fun speedLabel(speed: Float): String = (if (speed % 1f == 0f) speed.toInt().toString() else speed.toString().trimEnd('0')) + "x"

private const val SPEED_EPSILON = 0.01f

private val SWIPE_TAB_DISTANCE = 72.dp
private const val SWIPE_EDGE_RESISTANCE = 0.25f
private const val SWIPE_OUT_MS = 110
private val AHU_GAP = 0.dp
private val TIGHT_HEIGHT = 480.dp
private val TIGHT_CELL_HEIGHT = 48.dp
private const val VIDEO_ASPECT = 16f / 9f

/** With no gap between the buttons, one thin line on the end and bottom edge of each keeps them apart; the last column has none on the outer edge. */
@Composable
private fun Modifier.ahuCellBorder(endEdge: Boolean): Modifier = ahuEdges(MaterialTheme.colorScheme.outline, bottom = true, end = endEdge)

/** The player pane while nothing is loaded: the tab headers stay, their content is a greyed note. */
@Composable
private fun EmptyPlayerPane(modifier: Modifier) {
    var selected by remember { mutableStateOf(PlayerPaneTab.COVER) }
    val tabs = listOf(PlayerPaneTab.COVER, PlayerPaneTab.CODECS, PlayerPaneTab.RELATED)
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AhuPaneTabs(selected = selected, onSelect = { selected = it }, tabs = tabs)
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.ahu_player_empty),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(AhuSpacing.L),
            )
        }
    }
}

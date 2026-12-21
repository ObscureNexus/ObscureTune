/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEvent
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.ahu_nav_back
import com.metrolist.shared.generated.resources.ahu_nav_down
import com.metrolist.shared.generated.resources.ahu_nav_left
import com.metrolist.shared.generated.resources.ahu_nav_right
import com.metrolist.shared.generated.resources.ahu_nav_select
import com.metrolist.shared.generated.resources.ahu_nav_up
import com.metrolist.shared.generated.resources.ahu_volume_down
import com.metrolist.shared.generated.resources.ahu_volume_up
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.music_effects
import com.metrolist.shared.generated.resources.mute
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.playback_speed
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.private_session
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** What a button of the player's bottom row can do. */
enum class AhuCell(
    val label: StringResource,
) {
    PREVIOUS(Res.string.previous),
    REWIND(Res.string.menu_seek_backward),
    PLAY_PAUSE(Res.string.play),
    NEXT(Res.string.next),
    FORWARD(Res.string.menu_seek_forward),
    RADIO(Res.string.start_radio),
    LIKE(Res.string.action_like),
    SONG_ACTIONS(Res.string.add_to_playlist),
    SHUFFLE(Res.string.shuffle),
    REPEAT(Res.string.repeat),
    AUDIO(Res.string.volume_boost),
    SHARE(Res.string.share),
    SLEEP_TIMER(Res.string.sleep_timer),
    VIDEO(Res.string.video),
    DOWNLOAD(Res.string.action_download),
    SPEED(Res.string.playback_speed),
    PRIVATE(Res.string.private_session),
    EFFECTS(Res.string.music_effects),
    ;

    /** Whether the button shows an on/off state, drawn as a toggle. */
    val isToggle: Boolean
        get() = this in setOf(LIKE, SHUFFLE, REPEAT, AUDIO, SLEEP_TIMER, VIDEO, DOWNLOAD, SPEED, PRIVATE, EFFECTS)

    val icon: ImageVector
        get() =
            when (this) {
                PREVIOUS -> MetrolistIcons.Rounded.SkipPrevious
                NEXT -> MetrolistIcons.Rounded.SkipNext
                PLAY_PAUSE -> MetrolistIcons.Rounded.PlayArrow
                REWIND, FORWARD -> MetrolistIcons.Outlined.FastForward
                RADIO -> MetrolistIcons.Outlined.Sensors
                LIKE -> MetrolistIcons.Outlined.FavoriteBorder
                SONG_ACTIONS -> MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd
                SHUFFLE -> MetrolistIcons.Rounded.Shuffle
                REPEAT -> MetrolistIcons.Rounded.Repeat
                AUDIO -> MetrolistIcons.AutoMirrored.Filled.VolumeUp
                SHARE -> MetrolistIcons.Outlined.Share
                SLEEP_TIMER -> MetrolistIcons.Outlined.Bedtime
                VIDEO -> MetrolistIcons.Filled.Movie
                DOWNLOAD -> MetrolistIcons.Outlined.Download
                SPEED -> MetrolistIcons.Filled.Speed
                PRIVATE -> MetrolistIcons.Filled.VisibilityOff
                EFFECTS -> MetrolistIcons.Outlined.AutoAwesome
            }
}

/**
 * The user's choice for the buttons of the player: slots 0 to 4 are the transport block (top left, bottom left, the large
 * centre button, top right, bottom right), slots 5 to 9 the bottom row and slots 10 to 14 the second row, which is hidden
 * unless switched on. Every button is used at most once.
 */
object AhuPlayerCells {
    const val TRANSPORT_SLOTS = 5
    const val SLOTS = 10
    const val SECOND_ROW_SLOTS = 5
    const val TOTAL_SLOTS = SLOTS + SECOND_ROW_SLOTS
    const val CENTER_SLOT = 2
    private val defaultTransport = listOf(AhuCell.PREVIOUS, AhuCell.REWIND, AhuCell.PLAY_PAUSE, AhuCell.NEXT, AhuCell.FORWARD)
    private val defaultRow = listOf(AhuCell.RADIO, AhuCell.SONG_ACTIONS, AhuCell.SHUFFLE, AhuCell.REPEAT, AhuCell.EFFECTS)
    private val defaults = withSecondRow(defaultTransport + defaultRow)

    /** The second row takes the first buttons, in the order of [AhuCell], that the main layout does not use. */
    private fun withSecondRow(main: List<AhuCell>): List<AhuCell> = main + AhuCell.entries.filter { it !in main }.take(SECOND_ROW_SLOTS)

    fun current(): List<AhuCell> {
        val parsed =
            Settings.shared.ahuPlayerCells
                .split(',')
                .mapNotNull { name -> AhuCell.entries.firstOrNull { it.name == name.trim() } }
        return when {
            parsed.distinct().size != parsed.size -> defaults

            parsed.size == TOTAL_SLOTS -> parsed

            // A value saved before the second row existed.
            parsed.size == SLOTS -> withSecondRow(parsed)

            // A value saved when only the bottom row could be changed.
            parsed.size == defaultRow.size && parsed.none { it in defaultTransport } -> withSecondRow(defaultTransport + parsed)

            else -> defaults
        }
    }

    /** Puts [cell] into [slot]; when it already sits elsewhere the two swap places. */
    fun assign(
        slot: Int,
        cell: AhuCell,
    ) {
        val list = current().toMutableList()
        val other = list.indexOf(cell)
        if (other >= 0) list[other] = list[slot]
        list[slot] = cell
        Settings.shared.ahuPlayerCells = list.joinToString(",")
    }

    fun reset() {
        Settings.shared.ahuPlayerCells = ""
    }
}

/** An action a key or steering wheel button can trigger. The navigation actions move the focus, the others control playback. */
enum class AhuAction(
    val label: StringResource,
) {
    NAV_UP(Res.string.ahu_nav_up),
    NAV_DOWN(Res.string.ahu_nav_down),
    NAV_LEFT(Res.string.ahu_nav_left),
    NAV_RIGHT(Res.string.ahu_nav_right),
    NAV_SELECT(Res.string.ahu_nav_select),
    NAV_BACK(Res.string.ahu_nav_back),
    PLAY_PAUSE(Res.string.play),
    NEXT(Res.string.next),
    PREVIOUS(Res.string.previous),
    SEEK_BACK(Res.string.menu_seek_backward),
    SEEK_FORWARD(Res.string.menu_seek_forward),
    LIKE(Res.string.action_like),
    RADIO(Res.string.start_radio),
    SHUFFLE(Res.string.shuffle),
    REPEAT(Res.string.repeat),
    VOLUME_UP(Res.string.ahu_volume_up),
    VOLUME_DOWN(Res.string.ahu_volume_down),
    MUTE(Res.string.mute),
    ;

    val isNavigation: Boolean get() = name.startsWith("NAV_")

    /** Whether holding the key keeps repeating the action. */
    val repeats: Boolean get() = this == VOLUME_UP || this == VOLUME_DOWN
}

/** Key codes are Android's: W, A, S, D, E and Q by default. Bindings are stored as `keyCode:ACTION;…`. */
object AhuKeyBindings {
    private val defaults =
        mapOf(
            51 to AhuAction.NAV_UP,
            29 to AhuAction.NAV_LEFT,
            47 to AhuAction.NAV_DOWN,
            32 to AhuAction.NAV_RIGHT,
            33 to AhuAction.NAV_SELECT,
            45 to AhuAction.NAV_BACK,
        )

    fun bindings(): Map<Int, AhuAction> {
        val stored = Settings.shared.ahuKeyBindings
        if (stored.isBlank()) return defaults
        return stored
            .split(';')
            .mapNotNull { entry ->
                val (code, name) = entry.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
                val action = AhuAction.entries.firstOrNull { it.name == name } ?: return@mapNotNull null
                (code.toIntOrNull() ?: return@mapNotNull null) to action
            }.toMap()
    }

    fun actionFor(keyCode: Int): AhuAction? = bindings()[keyCode]

    fun keyFor(action: AhuAction): Int? = bindings().entries.firstOrNull { it.value == action }?.key

    /** Binds [keyCode] to [action]; the key is taken from any other action, and an action has one key. */
    fun assign(
        action: AhuAction,
        keyCode: Int?,
    ) {
        val map = bindings().filterValues { it != action }.filterKeys { it != keyCode }.toMutableMap()
        if (keyCode != null) map[keyCode] = action
        Settings.shared.ahuKeyBindings = if (map.isEmpty()) NONE else map.entries.joinToString(";") { "${it.key}:${it.value.name}" }
    }

    fun reset() {
        Settings.shared.ahuKeyBindings = ""
    }

    // An explicit "nothing bound" must differ from the empty string, which means the defaults.
    private const val NONE = "none"
}

/** Playback actions from keys travel over this bus to the player; the navigation actions never use it. */
object AhuActionBus {
    private val flow = MutableSharedFlow<AhuAction>(extraBufferCapacity = 16)
    val events: SharedFlow<AhuAction> = flow.asSharedFlow()

    fun emit(action: AhuAction) {
        flow.tryEmit(action)
    }
}

/** The platform's part of key handling: names for key codes and the code of a compose key event. */
interface AhuKeyHost {
    fun name(keyCode: Int): String

    fun codeOf(event: KeyEvent): Int
}

val LocalAhuKeyHost = staticCompositionLocalOf<AhuKeyHost?> { null }

@Composable
internal fun AhuAction.title(): String = stringResource(label)

@Composable
internal fun AhuCell.title(): String = stringResource(label)

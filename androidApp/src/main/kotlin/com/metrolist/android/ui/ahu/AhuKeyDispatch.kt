/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.view.KeyEvent
import com.metrolist.shared.ui.ahu.AhuAction
import com.metrolist.shared.ui.ahu.AhuActionBus
import com.metrolist.shared.ui.ahu.AhuKeyBindings

/**
 * Turns keys, keyboard and steering wheel buttons alike, into actions. Keys that type text (letters, digits, space)
 * reach the focused view first, so a text field keeps its input; any other key is bound before the view sees it, so
 * it can replace what the focus system would do with it. Navigation actions are handed on as the matching D-pad key,
 * playback actions go over [AhuActionBus]. A key without a binding passes through unchanged.
 */
internal object AhuKeyDispatch {
    fun dispatch(
        event: KeyEvent,
        pass: (KeyEvent) -> Boolean,
    ): Boolean {
        val action = AhuKeyBindings.actionFor(event.keyCode) ?: return pass(event)
        if (event.isTextKey() && pass(event)) return true
        if (action.isNavigation) return pass(event.asNavigation(action))
        if (event.action == KeyEvent.ACTION_DOWN && (event.repeatCount == 0 || action.repeats)) AhuActionBus.emit(action)
        return true
    }

    private fun KeyEvent.isTextKey(): Boolean = isPrintingKey || keyCode == KeyEvent.KEYCODE_SPACE

    private fun KeyEvent.asNavigation(action: AhuAction): KeyEvent {
        val code =
            when (action) {
                AhuAction.NAV_UP -> KeyEvent.KEYCODE_DPAD_UP
                AhuAction.NAV_DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
                AhuAction.NAV_LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
                AhuAction.NAV_RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
                AhuAction.NAV_SELECT -> KeyEvent.KEYCODE_DPAD_CENTER
                else -> KeyEvent.KEYCODE_BACK
            }
        return KeyEvent(downTime, eventTime, this.action, code, repeatCount, metaState)
    }
}

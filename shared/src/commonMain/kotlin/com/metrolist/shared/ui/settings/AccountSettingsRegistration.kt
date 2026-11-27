/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.settings

import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.account_login_with_token
import com.metrolist.shared.generated.resources.account_sign_in
import com.metrolist.shared.generated.resources.account_user_icon
import com.metrolist.shared.generated.resources.action_logout
import com.metrolist.shared.generated.resources.integrations
import com.metrolist.shared.generated.resources.recognize_music
import com.metrolist.shared.generated.resources.settings_account_signed_out
import com.metrolist.shared.generated.resources.switch_youtube_channel
import com.metrolist.shared.ui.ahu.Legacy
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** The account page: signing in and out lives in the settings instead of a separate account dialog. */
@Composable
internal fun SettingsUiRegistryBuilder.registerAccountSettings(host: SharedSettingsHost) {
    val account = host.account ?: return
    page(
        id = SettingsPageId.ACCOUNT,
        title = account.name?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.account_user_icon),
        subtitle =
            if (account.isSignedIn) {
                account.subtitle
            } else {
                stringResource(Res.string.settings_account_signed_out)
            },
        icon = MetrolistIcons.Outlined.AccountCircle,
        tone = SettingsTone.BLUE,
    ) {
        group("account", "") {
            if (account.isSignedIn) {
                action(
                    id = "switchChannel",
                    title = stringResource(Res.string.switch_youtube_channel),
                    onClick = account.onSwitchChannel,
                )
                action(
                    id = "logout",
                    title = stringResource(Res.string.action_logout),
                    onClick = account.onLogout,
                )
            } else {
                action(
                    id = "signIn",
                    title = stringResource(Res.string.account_sign_in),
                    onClick = account.onSignIn,
                )
                action(
                    id = "tokenLogin",
                    title = stringResource(Res.string.account_login_with_token),
                    onClick = account.onTokenLogin,
                )
            }
        }
        val integrations = account.onOpenIntegrations
        val recognition = account.onOpenRecognition
        if ((integrations != null && (Legacy.discord || Legacy.scrobbling)) || (recognition != null && Legacy.recognition)) {
            group("legacyShortcuts", "") {
                if (integrations != null && (Legacy.discord || Legacy.scrobbling)) {
                    action(
                        id = "openIntegrations",
                        title = stringResource(Res.string.integrations),
                        onClick = integrations,
                    )
                }
                if (recognition != null && Legacy.recognition) {
                    action(
                        id = "openRecognition",
                        title = stringResource(Res.string.recognize_music),
                        onClick = recognition,
                    )
                }
            }
        }
    }
}

package com.prolinux.vpn.ui.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.*
import com.prolinux.vpn.ui.platform.LocalPlatform
import org.jetbrains.compose.resources.stringResource

private const val TELEGRAM_URL = "https://t.me/ProLinuxShop"
private const val SUPPORT_URL = "https://t.me/ProLinuxsupport"
private const val BOT_URL = "https://t.me/ProLinuxVpnbot"

@Composable
fun SupportPage(
    contentPadding: PaddingValues,
    modifier: Modifier,
) {
    val platform = LocalPlatform.current

    SettingsPageScaffold(
        title = stringResource(Res.string.support_title),
        subtitle = stringResource(Res.string.support_subtitle),
        contentPadding = contentPadding,
        modifier = modifier,
        art = SettingsArts.Support,
    ) {
        SettingsGroup(stringResource(Res.string.about_community)) {
            SettingsMenuRow(
                title = stringResource(Res.string.about_telegram),
                subtitle = "t.me/ProLinuxShop",
                art = SettingsArts.Telegram,
            ) { platform.openUri(TELEGRAM_URL) }
            SettingsMenuRow(
                title = stringResource(Res.string.about_support),
                subtitle = "t.me/ProLinuxsupport",
                art = SettingsArts.Telegram,
            ) { platform.openUri(SUPPORT_URL) }
            SettingsMenuRow(
                title = stringResource(Res.string.support_bot),
                subtitle = "@ProLinuxVpnbot",
                art = SettingsArts.Telegram,
            ) { platform.openUri(BOT_URL) }
        }
    }
}

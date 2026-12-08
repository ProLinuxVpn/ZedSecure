@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.prolinux.vpn.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prolinux.vpn.platform.AppInfo
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.*
import com.prolinux.vpn.ui.bento.Bento
import com.prolinux.vpn.ui.bento.BentoCard
import com.prolinux.vpn.ui.bento.BentoToneKind
import com.prolinux.vpn.ui.bento.BentoType
import com.prolinux.vpn.ui.glass.Glass
import com.prolinux.vpn.ui.glass.GlassType
import com.prolinux.vpn.ui.glass.GlassZMark
import com.prolinux.vpn.ui.glass.glassCell
import com.prolinux.vpn.ui.glass.glassHighlight
import com.prolinux.vpn.ui.platform.LocalPlatform
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val TELEGRAM_URL = "https://t.me/ProLinuxShop"
private const val SUPPORT_URL = "https://t.me/ProLinuxsupport"
private const val GITHUB_URL = "https://github.com/ProLinuxVpn"
private const val APP_SOURCE_URL = "https://github.com/ProLinuxVpn/ZedSecure"
private const val XRAY_SOURCE_URL = "https://github.com/CluvexStudio/Xray-core"
private const val LIB_SOURCE_URL = "https://github.com/CluvexStudio/AndroidLibXrayLite"
private const val LICENSE_URL = "https://github.com/ProLinuxVpn/ZedSecure/blob/main/LICENSE"

@Composable
internal fun AboutPage(contentPadding: PaddingValues, modifier: Modifier) {
    val platform = LocalPlatform.current
    SettingsPageScaffold(
        title = stringResource(Res.string.settings_about),
        art = SettingsArts.About,
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        AboutHero()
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
                title = stringResource(Res.string.about_github),
                subtitle = "github.com/ProLinuxVpn",
                art = SettingsArts.GitHub,
            ) { platform.openUri(GITHUB_URL) }
        }
        SettingsGroup(stringResource(Res.string.about_source_title)) {
            SettingsMenuRow(
                title = stringResource(Res.string.about_source_app),
                subtitle = "github.com/ProLinuxVpn/ZedSecure",
                art = SettingsArts.AppSource,
            ) { platform.openUri(APP_SOURCE_URL) }
            SettingsMenuRow(
                title = stringResource(Res.string.about_source_xray),
                subtitle = "github.com/CluvexStudio/Xray-core",
                art = SettingsArts.Core,
            ) { platform.openUri(XRAY_SOURCE_URL) }
            SettingsMenuRow(
                title = stringResource(Res.string.about_source_lib),
                subtitle = "github.com/CluvexStudio/AndroidLibXrayLite",
                art = SettingsArts.SingBox,
            ) { platform.openUri(LIB_SOURCE_URL) }
            SettingsMenuRow(
                title = stringResource(Res.string.about_license),
                subtitle = "AGPL-3.0",
                art = SettingsArts.License,
            ) { platform.openUri(LICENSE_URL) }
        }
        AboutFootnote(stringResource(Res.string.about_source_body))
    }
}

@Composable
private fun AboutHero() {
    val name = stringResource(Res.string.app_name)
    val version = stringResource(Res.string.about_version, AppInfo.versionName)
    val builtOn = stringResource(Res.string.about_built_on)
    when {
        Glass.active -> GlassHero(name, version, builtOn)
        Bento.active -> BentoHero(name, version, builtOn)
        else -> PixelHero(name, version, builtOn)
    }
}

@Composable
private fun GlassHero(name: String, version: String, builtOn: String) {
    val c = Glass.colors
    val tile = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .glassCell(c, RoundedCornerShape(26.dp))
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(96.dp)
                .shadow(14.dp, tile, clip = false, ambientColor = Color(0xFF14B8A6).copy(alpha = 0.5f), spotColor = Color(0xFF14B8A6).copy(alpha = 0.5f))
                .clip(tile)
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFF2DD4BF),
                        0.6f to Color(0xFF14B8A6),
                        1f to Color(0xFF042F2E),
                    ),
                )
                .glassHighlight(tile, Color.White.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center,
        ) {
            GlassZMark(Color(0xFF15170B), Modifier.size(62.dp))
        }
        Box(Modifier.size(6.dp))
        Text(name, style = GlassType.title2().copy(fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold), color = c.label)
        Text(version, style = GlassType.headline(), color = c.label2)
        Text(builtOn, style = GlassType.footnote(), color = c.label3, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BentoHero(name: String, version: String, builtOn: String) {
    val c = Bento.colors
    BentoCard(
        tone = c.tone(BentoToneKind.Stage),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
        motif = MaterialShapes.Cookie9Sided,
        motifSize = 220.dp,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painterResource(Res.drawable.ic_prolinux_mark),
            contentDescription = null,
            modifier = Modifier.size(72.dp),
        )
        Text(name, style = BentoType.display(), color = c.tone(BentoToneKind.Stage).content)
        Text(version, style = BentoType.rowTitle(), color = c.tone(BentoToneKind.Stage).content.copy(alpha = 0.86f))
        Text(builtOn, style = BentoType.body(), color = c.tone(BentoToneKind.Stage).content.copy(alpha = 0.72f))
    }
}

@Composable
private fun PixelHero(name: String, version: String, builtOn: String) {
    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 24.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painterResource(Res.drawable.ic_prolinux_mark),
            contentDescription = null,
            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(24.dp)),
        )
        Box(Modifier.size(6.dp))
        Text(
            name,
            style = MaterialTheme.typography.headlineMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            version,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            builtOn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AboutFootnote(text: String) {
    val color = when {
        Glass.active -> Glass.colors.label3
        Bento.active -> Bento.colors.muted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val style = when {
        Glass.active -> GlassType.footnote()
        Bento.active -> BentoType.body()
        else -> MaterialTheme.typography.bodySmall
    }
    Text(
        text,
        style = style,
        color = color,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 10.dp),
    )
}

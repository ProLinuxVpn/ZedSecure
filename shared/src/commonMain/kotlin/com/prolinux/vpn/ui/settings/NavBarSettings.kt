@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.prolinux.vpn.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.prolinux.vpn.domain.model.AppDesign
import com.prolinux.vpn.domain.model.AppSettings
import com.prolinux.vpn.domain.model.BentoDockLabels
import com.prolinux.vpn.domain.model.NavBarStyle
import com.prolinux.vpn.domain.model.NavTab
import com.prolinux.vpn.domain.model.NavTabs
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.bento_dock_autohide
import com.prolinux.vpn.shared.resources.glass_shrink
import com.prolinux.vpn.shared.resources.bento_dock_autohide_sum
import com.prolinux.vpn.shared.resources.bento_dock_labels_active
import com.prolinux.vpn.shared.resources.bento_dock_labels_always
import com.prolinux.vpn.shared.resources.bento_dock_labels_never
import com.prolinux.vpn.shared.resources.bento_dock_labels_title
import com.prolinux.vpn.shared.resources.nav_style_compact
import com.prolinux.vpn.shared.resources.nav_style_dock
import com.prolinux.vpn.shared.resources.nav_style_expressive
import com.prolinux.vpn.shared.resources.nav_style_floating
import com.prolinux.vpn.shared.resources.nav_style_full
import com.prolinux.vpn.shared.resources.nav_style_minimal
import com.prolinux.vpn.shared.resources.nav_style_title
import com.prolinux.vpn.shared.resources.nav_style_underline
import com.prolinux.vpn.shared.resources.navbar_page_sub
import com.prolinux.vpn.shared.resources.navbar_style
import com.prolinux.vpn.ui.bento.BentoDock
import com.prolinux.vpn.ui.navigation.TopDestination
import com.prolinux.vpn.ui.navigation.ProLinuxNavBar
import com.prolinux.vpn.ui.platform.LocalPlatform
import org.jetbrains.compose.resources.stringResource

fun availableNavTabs(perApp: Boolean): Set<NavTab> =
    NavTab.entries.filter { it != NavTab.Apps || perApp }.toSet()

@Composable
fun navTabsSummary(settings: AppSettings): String {
    val perApp = LocalPlatform.current.supportsPerAppProxy
    return NavTabs.parse(settings.navTabs, availableNavTabs(perApp))
        .map { stringResource(TopDestination.of(it).labelRes) }
        .joinToString(" · ")
}

@Composable
fun NavBarSettingsPage(
    settings: AppSettings,
    contentPadding: PaddingValues,
    modifier: Modifier,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
) {
    val bento = settings.appDesign == AppDesign.Bento
    val glass = settings.appDesign == AppDesign.Glass
    val perApp = LocalPlatform.current.supportsPerAppProxy
    val available = remember(perApp) { availableNavTabs(perApp) }
    val tabs = remember(settings.navTabs, available) { NavTabs.parse(settings.navTabs, available) }
    val style = if (bento) settings.bento.navStyle else settings.navBarStyle

    fun saveStyle(next: NavBarStyle) = onUpdate {
        if (bento) it.copy(bento = it.bento.copy(navStyle = next)) else it.copy(navBarStyle = next)
    }

    SettingsPageScaffold(
        title = stringResource(Res.string.nav_style_title),
        subtitle = stringResource(Res.string.navbar_page_sub),
        art = SettingsArts.Mode,
        contentPadding = contentPadding,
        modifier = modifier,
    ) {
        NavPreview(tabs.map { TopDestination.of(it) }, style, bento, glass)

        // The nav bar is fixed to Home / Servers / Settings, so there is no
        // tab picker here any more — only the bar style can be changed.
        if (glass) {
            SettingsGroup(title = stringResource(Res.string.navbar_style)) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.glass_shrink),
                    checked = settings.glass.shrinkTabBar,
                    onCheckedChange = { v -> onUpdate { it.copy(glass = it.glass.copy(shrinkTabBar = v)) } },
                )
            }
        } else SettingsGroup(title = stringResource(Res.string.navbar_style)) {
            val styles = buildList {
                if (bento) add(NavBarStyle.Dock to stringResource(Res.string.nav_style_dock))
                add(NavBarStyle.FloatingPill to stringResource(Res.string.nav_style_floating))
                add(NavBarStyle.CompactDock to stringResource(Res.string.nav_style_compact))
                add(NavBarStyle.ExpressivePill to stringResource(Res.string.nav_style_expressive))
                add(NavBarStyle.FullBar to stringResource(Res.string.nav_style_full))
                add(NavBarStyle.Underline to stringResource(Res.string.nav_style_underline))
                add(NavBarStyle.Minimal to stringResource(Res.string.nav_style_minimal))
            }
            SettingsListRow(
                title = stringResource(Res.string.navbar_style),
                options = styles,
                selected = style,
                onSelected = ::saveStyle,
            )
            if (bento && style == NavBarStyle.Dock) {
                SettingsChoiceRow(
                    title = stringResource(Res.string.bento_dock_labels_title),
                    summary = null,
                    options = listOf(
                        BentoDockLabels.Active to stringResource(Res.string.bento_dock_labels_active),
                        BentoDockLabels.Always to stringResource(Res.string.bento_dock_labels_always),
                        BentoDockLabels.Never to stringResource(Res.string.bento_dock_labels_never),
                    ),
                    selected = settings.bento.dockLabels,
                    onSelected = { v -> onUpdate { it.copy(bento = it.bento.copy(dockLabels = v)) } },
                )
                SettingsSwitchRow(
                    title = stringResource(Res.string.bento_dock_autohide),
                    summary = stringResource(Res.string.bento_dock_autohide_sum),
                    checked = settings.bento.dockAutoHide,
                    onCheckedChange = { v -> onUpdate { it.copy(bento = it.bento.copy(dockAutoHide = v)) } },
                )
            }
        }
    }
}

@Composable
private fun NavPreview(tabs: List<TopDestination>, style: NavBarStyle, bento: Boolean, glass: Boolean) {
    var current by remember(tabs) { mutableStateOf(tabs.first()) }
    if (current !in tabs) current = tabs.first()
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .consumeWindowInsets(WindowInsets.navigationBars)
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (glass) {
            com.prolinux.vpn.ui.glass.GlassTabBar(
                tabs = tabs,
                current = current,
                onSelect = { current = it },
                backdrop = null,
                minimized = false,
                onExpand = {},
                search = remember { com.prolinux.vpn.ui.glass.GlassSearchState() },
                onOpenSearch = {},
            )
        } else if (bento && style == NavBarStyle.Dock) {
            BentoDock(tabs = tabs, current = current, onSelect = { current = it }, visible = true)
        } else {
            ProLinuxNavBar(style = style, tabs = tabs, current = current, onSelect = { current = it })
        }
    }
}


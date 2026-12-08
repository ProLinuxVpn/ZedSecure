package com.prolinux.vpn.ui.settings

import com.prolinux.vpn.domain.model.ConnectButtonStyle
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.connect_style_bar
import com.prolinux.vpn.shared.resources.connect_style_hero
import com.prolinux.vpn.shared.resources.connect_style_icon
import com.prolinux.vpn.shared.resources.connect_style_pill
import com.prolinux.vpn.shared.resources.connect_style_ring
import com.prolinux.vpn.shared.resources.connect_style_switch
import org.jetbrains.compose.resources.StringResource

fun ConnectButtonStyle.labelRes(): StringResource = when (this) {
    ConnectButtonStyle.Pill -> Res.string.connect_style_pill
    ConnectButtonStyle.Hero -> Res.string.connect_style_hero
    ConnectButtonStyle.Ring -> Res.string.connect_style_ring
    ConnectButtonStyle.Bar -> Res.string.connect_style_bar
    ConnectButtonStyle.Icon -> Res.string.connect_style_icon
    ConnectButtonStyle.Switch -> Res.string.connect_style_switch
}

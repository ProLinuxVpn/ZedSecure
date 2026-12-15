package com.prolinux.vpn.ui.servers

/** One-shot action handed to [ServersScreen] from elsewhere (e.g. Home shortcuts). */
enum class ServerPendingAction {
    GamingTest,
    NormalTest,
    AddOpenVpn,
    AddWireGuard,
    AddSubscription,
}

package com.prolinux.vpn.domain.model

enum class NavTab { Home, Servers, Subscriptions, Vault, SpeedTest, Map, Logs, Routing, Apps, Settings }

object NavTabs {
    const val MAX = 5

    /** The only tabs in the ProLinux nav: Home, Servers, Settings. Everything else
     *  lives inside Settings > Advanced so users never get lost in the nav bar. */
    val DEFAULT: List<NavTab> = listOf(NavTab.Home, NavTab.Servers, NavTab.Settings)

    val FIXED: Set<NavTab> = setOf(NavTab.Home, NavTab.Settings)

    /** The tabs actually shown, in nav order. Any stored preference that lists
     *  other tabs is collapsed back to Home / Servers / Settings. */
    val SHOWN: List<NavTab> = listOf(NavTab.Home, NavTab.Servers, NavTab.Settings)

    fun parse(code: String, available: Set<NavTab> = NavTab.entries.toSet()): List<NavTab> {
        val picked = code.split(',')
            .mapNotNull { name -> NavTab.entries.firstOrNull { it.name == name.trim() } }
            .filter { it in available }
            .distinct()
        return normalize(if (picked.isEmpty()) DEFAULT.filter { it in available } else picked)
    }

    fun encode(tabs: List<NavTab>): String = normalize(tabs).joinToString(",") { it.name }

    fun normalize(tabs: List<NavTab>): List<NavTab> {
        val unique = tabs.distinct().filter { it in SHOWN }.toMutableList()
        if (NavTab.Home !in unique) unique.add(0, NavTab.Home)
        if (NavTab.Settings !in unique) unique.add(NavTab.Settings)
        return SHOWN.filter { it in unique }
    }

    fun canAdd(tabs: List<NavTab>): Boolean = tabs.size < MAX

    fun canRemove(tab: NavTab): Boolean = tab !in FIXED
}

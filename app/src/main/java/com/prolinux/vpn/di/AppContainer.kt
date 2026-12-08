package com.prolinux.vpn.di

import android.content.Context
import com.prolinux.vpn.BuildConfig
import com.prolinux.vpn.core.CoreProbe
import com.prolinux.vpn.core.LogcatTail
import com.prolinux.vpn.core.VpnManager
import com.prolinux.vpn.core.XrayController
import com.prolinux.vpn.data.assets.GeoAssetsRepository
import com.prolinux.vpn.data.config.ConfigRepository
import com.prolinux.vpn.data.settings.SettingsRepository
import com.prolinux.vpn.domain.model.ConnectionState
import com.prolinux.vpn.platform.AndroidKeyValueStore
import com.prolinux.vpn.platform.AppInfo
import com.prolinux.vpn.platform.DeviceIdentity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import libv2ray.Libv2ray

class AppContainer(context: Context) {
    val settingsRepository: SettingsRepository = SettingsRepository(context)
    val configRepository: ConfigRepository = ConfigRepository(AndroidKeyValueStore(context, "prolinux_configs"))

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        AppInfo.versionName = BuildConfig.VERSION_NAME

        DeviceIdentity.id = runCatching {
            android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID,
            )
        }.getOrNull().orEmpty()

        com.prolinux.vpn.data.net.AndroidMtuProbe.install(context)

        val connectivity = context.getSystemService(android.net.ConnectivityManager::class.java)
        VpnManager.deviceVpnProbe = { connectivity != null && anyVpnNetwork(connectivity) }
        CoreProbe.measureDelay = { url -> XrayController.measureDelay(url) }
        CoreProbe.measureDelayDetailed = { url -> XrayController.measureDelayDetailed(url) }
        CoreProbe.measureOutboundDelay = { cfg, url ->
            runCatching { Libv2ray.measureOutboundDelay(cfg, url) }.getOrDefault(-1L)
        }
        com.prolinux.vpn.data.net.PingService.probeOptions = {
            com.prolinux.vpn.domain.config.XrayJsonBuilder.BuildOptions(useSystemCa = settingsRepository.settings.value.useSystemCa)
        }

        com.prolinux.vpn.core.AutoSelect.readStatus = {
            runCatching { Libv2ray.autoSelectStatus() }.getOrNull()
        }
        com.prolinux.vpn.core.AutoSelect.pinMember = { group, member ->
            runCatching { Libv2ray.autoSelectPin(group, member) }.getOrDefault(false)
        }
        com.prolinux.vpn.core.AutoSelect.networkChanged = {
            runCatching { Libv2ray.autoSelectNetworkChanged() }
        }
        com.prolinux.vpn.core.AutoSelect.supportsPinning = true
        TrafficAccountant(configRepository, scope)

        LogcatTail.register(scope)

        scope.launch {
            runCatching { GeoAssetsRepository(context).seedBundled(BuildConfig.VERSION_CODE.toLong()) }
            com.prolinux.vpn.data.assets.GeoAutoFetch.start(scope, GeoAssetsRepository(context)) { settingsRepository.settings.value }
        }

        runCatching {
            val region = runCatching {
                val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
                listOfNotNull(
                    telephony?.simCountryIso,
                    telephony?.networkCountryIso,
                    android.content.res.Resources.getSystem().configuration.locales[0]?.country,
                ).map { it.trim().uppercase() }.firstOrNull { it.length == 2 }
            }.getOrNull()
            com.prolinux.vpn.domain.config.RoutingMigration
                .seedIfFresh(settingsRepository.settings.value, region)
                ?.let { seeded -> settingsRepository.update { seeded } }
        }

        scope.launch {
            combine(settingsRepository.settings, configRepository.subscriptions) { s, subs -> s to subs }
                .distinctUntilChangedBy { (s, subs) ->
                    Triple(
                        s.autoUpdateSubscriptions,
                        com.prolinux.vpn.domain.config.SubscriptionSchedule
                            .periodHours(subs, s.subscriptionUpdateIntervalHours),
                        subs.any { it.enabled },
                    )
                }
                .collect { (s, subs) ->
                    runCatching {
                        com.prolinux.vpn.core.SubscriptionUpdateScheduler.sync(context, s, subs)
                    }
                }
        }

        scope.launch {
            kotlinx.coroutines.delay(SUBSCRIPTION_FIRST_CHECK_MS)
            while (true) {
                runCatching {
                    com.prolinux.vpn.data.config.SubscriptionAutoUpdate
                        .runDue(configRepository, settingsRepository.settings.value)
                }
                kotlinx.coroutines.delay(SUBSCRIPTION_CHECK_MS)
            }
        }

        scope.launch {
            var counted = -1
            VpnManager.status.collect { s ->
                if (s.state == ConnectionState.Connected && s.sessionId != counted) {
                    counted = s.sessionId
                    settingsRepository.update { it.copy(successfulConnections = it.successfulConnections + 1) }
                    scope.launch {
                        kotlinx.coroutines.delay(SUBSCRIPTION_AFTER_CONNECT_MS)
                        runCatching {
                            com.prolinux.vpn.data.config.SubscriptionAutoUpdate
                                .runDue(configRepository, settingsRepository.settings.value)
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val SUBSCRIPTION_CHECK_MS = 15 * 60_000L
        const val SUBSCRIPTION_FIRST_CHECK_MS = 20_000L
        const val SUBSCRIPTION_AFTER_CONNECT_MS = 8_000L
    }
}

@Suppress("DEPRECATION")
private fun anyVpnNetwork(connectivity: android.net.ConnectivityManager): Boolean =
    connectivity.allNetworks.any { network ->
        connectivity.getNetworkCapabilities(network)
            ?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN) == true
    }

private class TrafficAccountant(
    private val repository: ConfigRepository,
    scope: CoroutineScope,
) {
    init {
        scope.launch {
            var session = -1
            var lastDown = 0L
            var lastUp = 0L
            var activeId: String? = null

            VpnManager.status.collect { s ->
                when (s.state) {
                    ConnectionState.Connected -> {
                        if (s.sessionId != session) {
                            session = s.sessionId
                            lastDown = 0
                            lastUp = 0
                            activeId = repository.activeId.value
                        }

                        val autoMember = com.prolinux.vpn.core.AutoSelect.session.value
                            ?.takeIf { it.profileId == activeId }?.selectedProfileId
                        val id = autoMember ?: activeId ?: return@collect
                        val dDown = (s.totalDownload - lastDown).coerceAtLeast(0)
                        val dUp = (s.totalUpload - lastUp).coerceAtLeast(0)
                        if (dDown > 0 || dUp > 0) {
                            repository.addUsage(id, dDown, dUp, persist = false)
                            lastDown = s.totalDownload
                            lastUp = s.totalUpload
                        }
                    }
                    ConnectionState.Idle, ConnectionState.Error -> {
                        activeId?.let { repository.addUsage(it, 0, 0, persist = true) }
                        activeId = null
                        session = -1
                        lastDown = 0
                        lastUp = 0
                    }
                    else -> Unit
                }
            }
        }
    }
}

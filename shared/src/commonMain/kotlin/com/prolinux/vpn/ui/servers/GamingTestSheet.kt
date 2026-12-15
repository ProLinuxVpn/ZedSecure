@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.prolinux.vpn.ui.servers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prolinux.vpn.data.net.PingService
import com.prolinux.vpn.domain.config.VpnProfile
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.*
import com.prolinux.vpn.ui.platform.rememberAppSheetState
import org.jetbrains.compose.resources.stringResource

/** Known game packages for per-app include mode (eFootball, COD, PUBG, Clash). */
val GAMING_PACKAGES: List<String> = listOf(
    "jp.konami.pesam",
    "jp.konami.efootball",
    "com.activision.callofduty.shooter",
    "com.tencent.ig",
    "com.supercell.clashofclans",
    "com.supercell.clashroyale",
)

@Composable
fun GamingTestSheet(
    profiles: List<VpnProfile>,
    onDismiss: () -> Unit,
    onGamingConnect: (VpnProfile) -> Unit,
) {
    var results by remember { mutableStateOf<List<PingService.GamingResult>?>(null) }
    var done by remember { mutableIntStateOf(0) }
    val targets = remember { profiles }
    var total by remember { mutableIntStateOf(targets.size) }
    var selectedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        results = null
        val r = PingService.gamingTest(targets) { d, t -> done = d; total = t }
        results = r
        selectedId = r.firstOrNull()?.profile?.id
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberAppSheetState()) {
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(Res.string.gaming_test_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            // Honest copy: arbitrary UDP usually gets no reply; no-reply = loss.
            Text(
                stringResource(Res.string.gaming_test_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val r = results
            when {
                targets.isEmpty() -> Text(stringResource(Res.string.gaming_test_empty))
                r == null -> {
                    Text(
                        stringResource(Res.string.gaming_test_running, done, total),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    LinearProgressIndicator(
                        progress = { if (total <= 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                r.isEmpty() -> Text(stringResource(Res.string.gaming_test_empty))
                else -> {
                    LazyColumn(
                        Modifier.fillMaxWidth().heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(r, key = { _, it -> it.profile.id }) { index, result ->
                            val selected = result.profile.id == selectedId
                            Surface(
                                onClick = { selectedId = result.profile.id },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            (if (index == 0) stringResource(Res.string.gaming_test_best) + " · " else "") +
                                                result.profile.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            stringResource(
                                                Res.string.gaming_test_result,
                                                result.avgPingMs?.toInt() ?: -1,
                                                result.jitterMs.toInt(),
                                                result.lossPercent,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val target = r.firstOrNull { it.profile.id == selectedId } ?: r.first()
                    Button(
                        onClick = { onGamingConnect(target.profile) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text(stringResource(Res.string.gaming_connect), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(Res.string.action_cancel))
            }
        }
    }
}

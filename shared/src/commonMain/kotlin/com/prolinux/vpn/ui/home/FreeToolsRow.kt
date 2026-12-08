package com.prolinux.vpn.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prolinux.vpn.shared.resources.Res
import com.prolinux.vpn.shared.resources.add_group_free
import com.prolinux.vpn.shared.resources.ic_bolt
import com.prolinux.vpn.shared.resources.ic_lock
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * One-tap free tools on Home: Psiphon and Tor.
 * Tapping one connects immediately with that tool — no server of your own needed.
 * Shown on every Home design; a null callback hides that button.
 */
@Composable
fun FreeToolsRow(
    onPsiphon: (() -> Unit)?,
    onTor: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (onPsiphon == null && onTor == null) return
    Column(modifier.fillMaxWidth()) {
        Text(
            stringResource(Res.string.add_group_free),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (onPsiphon != null) {
                FreeToolButton("Psiphon", Res.drawable.ic_bolt, onPsiphon, Modifier.weight(1f))
            }
            if (onTor != null) {
                FreeToolButton("Tor", Res.drawable.ic_lock, onTor, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FreeToolButton(
    label: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.size(6.dp))
        Text(label, maxLines = 1)
    }
}

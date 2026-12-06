package com.styl15hh1.rn301controller.ui

import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

@Composable
internal fun PowerAction(state: ReceiverStatus, busy: Boolean, power: (Boolean) -> Unit) {
    val on = state.powerState == PowerState.ON
    val powerLabel = tr(R.string.power)
    val description = tr(when (state.powerState) {
        PowerState.ON -> R.string.on
        PowerState.STANDBY -> R.string.standby
        PowerState.UNAVAILABLE -> R.string.unavailable
    })
    val enabled = !busy && !state.stale && state.connectionState == ConnectionState.CONNECTED && state.powerState != PowerState.UNAVAILABLE
    val action = tr(if (on) R.string.standby else R.string.power_on)
    if (LocalSupportingLayout.current) {
        FilledTonalButton(onClick = { power(!on) }, enabled = enabled,
            modifier = Modifier.heightIn(min = 48.dp).semantics { stateDescription = "$powerLabel: $description" }) {
            Icon(painterResource(R.drawable.ic_power), action)
            Spacer(Modifier.width(8.dp)); Text(action)
        }
        return
    }
    FilledTonalIconButton(colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant),
        onClick = { power(!on) },
        enabled = !busy && !state.stale && state.connectionState == ConnectionState.CONNECTED &&
            state.powerState != PowerState.UNAVAILABLE,
        modifier = Modifier.size(48.dp).semantics { stateDescription = "$powerLabel: $description" }) {
        Icon(painterResource(R.drawable.ic_power), tr(if (on) R.string.standby else R.string.power_on),
            tint = if (on && !busy && !state.stale) MaterialTheme.colorScheme.primary else LocalContentColor.current)
    }
}

package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.ReceiverStatus

/** Expansion stays local; mute uses the existing confirmed-state callback. */
@Composable
internal fun ExpandableVolume(state: ReceiverStatus, expanded: Boolean, onExpandedChange: (Boolean) -> Unit,
    muteEnabled: Boolean = false, onMute: () -> Unit = {},
    controls: @Composable ColumnScope.() -> Unit) {
    val supporting = LocalSupportingLayout.current
    val action = tr(if (expanded) R.string.collapse_volume else R.string.expand_volume)
    val mute = tr(when (state.muted) {
        true -> R.string.muted
        false -> R.string.unmuted
        null -> R.string.mute_unavailable
    })
    val value = state.volume?.value?.toString() ?: tr(R.string.unavailable)
    HiFiCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMute, enabled = muteEnabled && state.muted != null,
                modifier = Modifier.size(48.dp).semantics { stateDescription = mute }) {
                Icon(painterResource(if (state.muted == true) R.drawable.ic_mute else R.drawable.ic_volume),
                    tr(when (state.muted) { true -> R.string.unmute; false -> R.string.mute; null -> R.string.mute_unavailable }),
                    tint = if (state.muted == true && muteEnabled) MaterialTheme.colorScheme.primary else LocalContentColor.current)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr(R.string.volume), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                if (!expanded) Text("$value · $mute", style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!supporting) IconButton(onClick = { onExpandedChange(!expanded) },
                modifier = Modifier.size(48.dp).semantics { stateDescription = "$value · $mute" }) {
                Icon(painterResource(R.drawable.ic_chevron_right), action,
                    Modifier.rotate(if (expanded) -90f else 90f))
            } else Spacer(Modifier.size(48.dp))
        }
        if (expanded) Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp), content = controls)
    }
}

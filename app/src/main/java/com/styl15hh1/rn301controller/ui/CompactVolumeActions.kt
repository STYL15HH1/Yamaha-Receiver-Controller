package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

@Composable
internal fun CompactVolumeActions(vm: ReceiverViewModel, state: ReceiverStatus, enabled: Boolean) {
    val rotary by vm.rotaryState.collectAsState()
    val down=tr(R.string.volume_down)
    val up=tr(R.string.volume_up)
    val range = ControlPolicy.sliderRange(state)
    val value = state.volume
    fun allowed(direction:Int) = value != null && if(range!=null) {
        if(direction<0) value.value>range.min else value.value<range.max
    } else NativeVolumeStep.target(value,direction)!=null
    HiFiCard(Modifier.testTag("compact_volume")) {
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(R.drawable.ic_volume),tr(R.string.volume),Modifier.size(24.dp))
            Text(if(value?.unit=="" && value.exponent==0) value.value.toString() else value?.localized() ?: tr(R.string.unavailable),
                Modifier.weight(1f).padding(horizontal=8.dp),style=MaterialTheme.typography.titleMedium)
            CompactVolumeButton(down, enabled && allowed(-1) && !rotary.active, onClick={vm.adjustVolume(-1)}) { Text("−") }
            CompactVolumeButton(tr(if(state.muted==true) R.string.unmute else R.string.mute),
                enabled && state.muted!=null && !rotary.active, tonal=true, onClick=vm::toggleMute) {
                Icon(painterResource(if(state.muted==true) R.drawable.ic_mute else R.drawable.ic_volume),null)
            }
            CompactVolumeButton(up, enabled && allowed(1) && !rotary.active, onClick={vm.adjustVolume(1)}) { Text("+") }
        }
    }
}

/** 40dp visual button inside an explicit 48dp accessible target. */
@Composable
private fun CompactVolumeButton(label: String, enabled: Boolean, tonal: Boolean = false,
    onClick: () -> Unit, content: @Composable () -> Unit) {
    IconButton(onClick=onClick, enabled=enabled,
        modifier=Modifier.size(48.dp).semantics {contentDescription=label}) {
        val colors=MaterialTheme.colorScheme
        Box(Modifier.size(40.dp)
            .background(if(tonal) colors.secondaryContainer.copy(alpha=if(enabled) 1f else 0.38f) else androidx.compose.ui.graphics.Color.Transparent, CircleShape)
            .border(1.dp, if(tonal) androidx.compose.ui.graphics.Color.Transparent else colors.outline.copy(alpha=if(enabled) 1f else 0.38f), CircleShape),
            contentAlignment=Alignment.Center) {content()}
    }
}

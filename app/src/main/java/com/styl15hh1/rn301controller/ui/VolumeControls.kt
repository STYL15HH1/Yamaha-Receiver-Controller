package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

@Composable
internal fun VolumeControls(state: ReceiverStatus, enabled: Boolean, vm: ReceiverViewModel) {
    val rotary by vm.rotaryState.collectAsStateWithLifecycle()
    val volume = state.volume
    val summary: @Composable () -> Unit = {
        LargeVolumeValue(if (volume != null && volume.unit.isEmpty() && volume.exponent == 0)
            (if (RotaryVolumePolicy.bounds(state) != null) rotary.value ?: volume.value else volume.value).toString()
            else volume?.localized() ?: tr(R.string.unavailable))
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // Reuse the removed 48dp action row without increasing the card height.
            val diameter = (maxWidth * 0.85f).coerceIn(148.dp, 218.dp).coerceAtMost(maxWidth)
            Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
                if (RotaryVolumePolicy.bounds(state) != null) {
                    RotaryVolumeControl(rotary, enabled, vm::beginRotation, vm::rotateVolume,
                        vm::finishRotation, vm::cancelRotation, vm::adjustVolume, showValue = false)
                    Box(Modifier.width(diameter * 0.6f)) { summary() }
                } else summary()
            }
        }
    }
}


// Fit the displayed text, not the receiver range. Android font scaling remains respected.
@Composable
internal fun LargeVolumeValue(value: String) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = MaterialTheme.typography.displayLarge.copy(
        fontSize = 52.sp, lineHeight = 60.sp, fontWeight = FontWeight.Normal)
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val available = with(density) { maxWidth.toPx() }
        val fontSize = remember(value, available, density.fontScale, style, measurer) {
            fun fits(size: Float) = measurer.measure(value,
                style = style.copy(fontSize = size.sp, lineHeight = (size * 76 / 68).sp),
                softWrap = false, maxLines = 1).size.width <= available - 2
            if (fits(52f)) 52f else {
                // Android large-font scaling is nonlinear: measure candidates rather than
                // scaling an sp size by a pixel ratio.
                var low = 8f
                var high = 52f
                repeat(8) {
                    val candidate = (low + high) / 2
                    if (fits(candidate)) low = candidate else high = candidate
                }
                low
            }
        }
        Text(value, Modifier.fillMaxWidth(), maxLines = 1, softWrap = false,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = style.copy(fontSize = fontSize.sp, lineHeight = (fontSize * 76 / 68).sp),
            color = MaterialTheme.colorScheme.onSurface)
    }
}

package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

@Composable
internal fun PresetCard(preset: PresetPresentation, enabled: Boolean, modifier: Modifier = Modifier, edit: (() -> Unit)? = null, nameSpace: Boolean = false, select: () -> Unit) {
    val label = tr(R.string.preset_number, preset.number)
    val editLabel = tr(R.string.station_edit_name)
    Card(
        modifier = modifier.fillMaxWidth().combinedClickable(enabled=enabled || edit!=null,
            onClick={if(enabled) select()}, onLongClick=edit, onLongClickLabel=editLabel)
            .semantics(mergeDescendants=true) {
                selected = preset.selected; contentDescription = label
                if (edit!=null) customActions=listOf(CustomAccessibilityAction(editLabel) {edit();true})
            },
        colors = CardDefaults.cardColors(
            containerColor = if (preset.selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContainerColor = if (preset.selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(if (preset.selected) 2.dp else 1.dp,
            if (preset.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.fillMaxWidth().heightIn(min = if(nameSpace) 76.dp else 68.dp).padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(preset.number.toString(), style = MaterialTheme.typography.headlineSmall)
            preset.frequency?.let { frequency ->
                val frequencySize = MaterialTheme.typography.headlineSmall.fontSize * 0.5f
                Text(frequency, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall,
                    fontSize = frequencySize,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = frequencySize, stepSize = 0.5.sp),
                    maxLines = 1, softWrap = false,
                    textAlign = TextAlign.Center)
            }
            if (nameSpace || preset.customName != null) Text(preset.customName.orEmpty(),Modifier.fillMaxWidth(),style=MaterialTheme.typography.labelSmall,
                maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=TextAlign.Center)
        }
    }
}

@Composable
internal fun ManualTunerControls(tuner: TunerState, enabled: Boolean, vm: ReceiverViewModel, input: String, onInput: (String) -> Unit) {
    val range = tuner.currentRange
    val parsed = range?.parse(input)
    val wide = LocalSupportingLayout.current
    val controls: @Composable ColumnScope.() -> Unit = {
        if (range == null) {
            Text(tr(R.string.tuning_range_unavailable))
        } else {
            Text(tr(R.string.fm_range, range.minDisplay, range.maxDisplay, range.stepDisplay),
                modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center,
                style = if (wide) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium)
            ManualControlPair { buttonModifier ->
                FilledTonalButton(onClick = { vm.stepFrequency(-1) },
                    enabled = enabled && range.stepFrom(tuner.status?.frequency, -1) != null,
                    modifier = buttonModifier.heightIn(min = 48.dp), contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) { Text(tr(R.string.step_down, range.stepDisplay)) }
                FilledTonalButton(onClick = { vm.stepFrequency(1) },
                    enabled = enabled && range.stepFrom(tuner.status?.frequency, 1) != null,
                    modifier = buttonModifier.heightIn(min = 48.dp), contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) { Text(tr(R.string.step_up, range.stepDisplay)) }
            }
            ManualControlPair { buttonModifier ->
                OutlinedButton(onClick = { vm.seekFrequency(false) }, enabled = enabled, modifier = buttonModifier.heightIn(min = 48.dp), contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) {
                    Icon(painterResource(R.drawable.ic_fast_rewind), null)
                    Spacer(Modifier.width(6.dp)); Text(tr(R.string.seek_down))
                }
                OutlinedButton(onClick = { vm.seekFrequency(true) }, enabled = enabled, modifier = buttonModifier.heightIn(min = 48.dp), contentPadding=PaddingValues(horizontal=12.dp,vertical=8.dp)) {
                    Icon(painterResource(R.drawable.ic_fast_forward), null)
                    Spacer(Modifier.width(6.dp)); Text(tr(R.string.seek_up))
                }
            }
            val validationMessage: @Composable () -> Unit = {
                if (input.isNotBlank() && parsed == null) Text(tr(R.string.tuning_invalid))
            }
            val frequencyField: @Composable (Modifier) -> Unit = { modifier ->
                OutlinedTextField(value = input, onValueChange = { if (it.length <= 12) onInput(it) },
                    label = { Text(tr(R.string.tuning_frequency)) }, singleLine = true, enabled = enabled,
                    isError = input.isNotBlank() && parsed == null,
                    supportingText = if (wide && (input.isBlank() || parsed != null)) null else validationMessage,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = modifier)
            }
            val tune: @Composable (Modifier) -> Unit = { modifier ->
                Button(onClick = { vm.tuneFrequency(input) }, enabled = enabled && parsed != null,
                    modifier = modifier.heightIn(min = if (wide) 48.dp else 56.dp)) { Text(tr(R.string.tune_frequency)) }
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (wide && maxWidth >= 400.dp * LocalDensity.current.fontScale) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(12.dp), verticalAlignment=Alignment.CenterVertically) {
                        frequencyField(Modifier.weight(1f))
                        tune(Modifier)
                    }
                } else Column(Modifier.fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    frequencyField(Modifier.fillMaxWidth())
                    tune(Modifier.fillMaxWidth())
                }
            }
        }
    }
    if (wide) HiFiCard(Modifier.testTag("manual_tuning_panel")) {
        Column(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=4.dp), horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(4.dp), content=controls)
    } else Section(tr(R.string.manual_tuning), centered=true, content=controls)
}

@Composable
internal fun ManualControlPair(content: @Composable (Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 280.dp * LocalDensity.current.fontScale) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                content(Modifier.weight(1f).fillMaxHeight())
            }
        } else Column(Modifier.fillMaxWidth(), horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.spacedBy(8.dp)) {content(Modifier.fillMaxWidth())}
    }
}

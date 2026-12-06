package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

@Composable
fun TunerScreen(vm: ReceiverViewModel, enabled: Boolean) {
    val tuner by vm.tuner.collectAsStateWithLifecycle()
    val receiver by vm.status.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val names by vm.settings.presetNames.state.collectAsStateWithLifecycle()
    val labelReceiver by vm.labelReceiver.collectAsStateWithLifecycle()
    val session by vm.receiverSession.collectAsStateWithLifecycle()
    var editTarget by rememberSaveable { mutableStateOf<String?>(null) }
    var showProfiles by rememberSaveable { mutableStateOf(false) }
    val presetLabel = tr(R.string.presets)
    val info = tuner.status
    val customName = names.activeName(labelReceiver,tuner)
    val target = editTarget?.split("|")
    if(target!=null && target.size==5 && target[0]==session.token) {
        val station = runCatching {PresetStation(target[1].toInt(),TunerBand.valueOf(target[2]),target[3].toLong())}.getOrNull()
        if(station!=null && labelReceiver!=null && !showProfiles) PresetNameEditor(vm,labelReceiver!!,station,target[4], chooseReceiver={showProfiles=true}) {editTarget=null}
    }
    if(showProfiles) LocalReceiverChooser(vm) {chosen -> showProfiles=false;if(!chosen) editTarget=null}
    var manualInput by rememberSaveable(info?.band) { mutableStateOf("") }
    val active = receiver.currentSource?.id == "TUNER" && receiver.powerState == PowerState.ON
    val ready = enabled && info?.availability == "Ready"
    if (!active) {
        Text(tr(R.string.tuner_inactive))
        Button(onClick = { vm.source("TUNER") },
            enabled = !busy && !receiver.stale && receiver.connectionState == ConnectionState.CONNECTED && receiver.powerState == PowerState.ON) {
            Text(tr(R.string.select_tuner))
        }
    }
    tuner.error?.let { ErrorMessage(it.localized()) }
    AdaptiveSections(primary = setOf(0, 2)) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TunerPlayer(tuner, ready, vm::setBand, vm::setFmMode, vm::stepPreset, customName)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (LocalSupportingLayout.current) CompactVolumeActions(vm, receiver, enabled)
    HiFiCard(Modifier.testTag("tuner_presets").semantics {contentDescription=presetLabel}) {
      Column(Modifier.padding(horizontal=12.dp).padding(bottom=8.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End,verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=vm::refreshTuner,enabled=enabled) {Icon(painterResource(R.drawable.ic_refresh),tr(R.string.refresh_tuner))}
        }
        if (tuner.presetsLoaded) {
            if (tuner.presets.isEmpty()) Text(tr(R.string.no_presets))
            PresetGrid(tuner.presets.map { it.presentation(info).copy(customName=names.name(labelReceiver,PresetStation.stored(it))) },
                ready, vm::preset, edit = {number ->
                    val preset = tuner.presets.firstOrNull {it.number==number}
                    val key = preset?.let(PresetStation::stored)
                    if(key!=null) {
                        editTarget="${session.token}|${key.number}|${key.band}|${key.hz}|${preset.presentation(null).frequency.orEmpty()}"
                        if(labelReceiver==null) showProfiles=true
                    }
                })
            Text(tr(R.string.station_edit_hint),Modifier.fillMaxWidth().padding(top=6.dp),
                style=MaterialTheme.typography.bodySmall,textAlign=TextAlign.Center,
                color=MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (tuner.presetError != null) {
            ErrorMessage(tuner.presetError!!.localized())
        } else Text(tr(R.string.waiting_presets))
      }
    }
    }
    Column {
    if (active && info?.band in setOf("FM", "AM")) {
        var manual by rememberSaveable { mutableStateOf(false) }
        TextButton(onClick = { manual = !manual }, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
            Spacer(Modifier.width(24.dp))
            Text(tr(if (manual) R.string.hide_manual_tuning else R.string.manual_tuning),Modifier.weight(1f),textAlign=TextAlign.Center)
            Icon(painterResource(R.drawable.ic_chevron_right),null,Modifier.rotate(if(manual) -90f else 90f))
        }
        if (manual) ManualTunerControls(tuner, ready, vm, manualInput, {manualInput=it})
    }
}
}
}

@Composable
internal fun PresetGrid(presets: List<PresetPresentation>, enabled: Boolean, select: (Int) -> Unit) =
    PresetGrid(presets, enabled, select, null)

@Composable
internal fun PresetGrid(presets: List<PresetPresentation>, enabled: Boolean, select: (Int) -> Unit, edit: ((Int) -> Unit)?) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = PresetLayout.columns(maxWidth.value, LocalDensity.current.fontScale)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            presets.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { preset -> PresetCard(preset, enabled, Modifier.weight(1f).fillMaxHeight(), edit=edit?.takeIf {preset.frequency!=null}?.let {action -> {action(preset.number)}}, nameSpace=presets.any {it.customName!=null}) { select(preset.number) } }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun TunerInformation(info: TunerStatus?) = TunerMetadata(info, home = false)

@Composable
internal fun TunerPlayer(tuner: TunerState, ready: Boolean, selectBand: (TunerBand) -> Unit,
    selectMode: (FmMode) -> Unit, stepPreset: (Int) -> Unit, customName: String? = null) {
    HiFiCard {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = if (LocalSupportingLayout.current) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tr(R.string.tuner), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            Box {
                EmeraldWave(Modifier.matchParentSize())
                TunerHeroInformation(tuner.status, customName=customName)
            }
            TunerOptions(tuner, ready, selectBand, selectMode)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val canStep = ready && tuner.presetsLoaded && tuner.presets.isNotEmpty()
                FilledTonalButton(onClick = { stepPreset(-1) }, enabled = canStep,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_previous), null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(R.string.previous))
                }
                FilledTonalButton(onClick = { stepPreset(1) }, enabled = canStep,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(tr(R.string.next))
                    Spacer(Modifier.width(6.dp))
                    Icon(painterResource(R.drawable.ic_next), null)
                }
            }
        }
    }
}

package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*

/** Local-only editor. The saved target includes the exact receiver/station, never just a tile index. */
@Composable
internal fun PresetNameEditor(vm: ReceiverViewModel, receiver: String, station: PresetStation,
    frequency: String, chooseReceiver: () -> Unit = {}, dismiss: () -> Unit) {
    val names by vm.settings.presetNames.state.collectAsStateWithLifecycle()
    val tuner by vm.tuner.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val confirmed by vm.confirmedRds.collectAsStateWithLifecycle()
    val selectedReceiver by vm.labelReceiver.collectAsStateWithLifecycle()
    var input by rememberSaveable(receiver, station.number, station.band.name, station.hz) {
        mutableStateOf(names.name(receiver, station).orEmpty())
    }
    val valid = StationName.normalized(input) != null
    val stored = tuner.presets.firstOrNull { it.number == station.number }?.let(PresetStation::stored)
    val unchanged = selectedReceiver == receiver && (!tuner.presetsLoaded || stored == station)
    val rds = rdsSuggestion(status, tuner, station, confirmed)
    AlertDialog(onDismissRequest=dismiss, properties=DialogProperties(usePlatformDefaultWidth=false),
        modifier=Modifier.widthIn(max=560.dp).fillMaxWidth().padding(24.dp),
        title={Text(tr(R.string.station_name_title, station.number))},
        text={Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(tr(R.string.station_receiver_selected,names.profiles.firstOrNull {it.id==receiver}?.name.orEmpty()),
                style=MaterialTheme.typography.bodySmall)
            TextButton(onClick=chooseReceiver) {Text(tr(R.string.station_choose_receiver))}
            Text("${station.band.name} · $frequency", style=MaterialTheme.typography.bodyMedium)
            OutlinedTextField(input, {input=it}, label={Text(tr(R.string.station_name))},
                singleLine=true, isError=!valid, modifier=Modifier.fillMaxWidth().testTag("station_name_input"),
                supportingText={Text(tr(if(valid) R.string.station_name_limit else R.string.station_name_invalid))})
            Text(if(rds==null) tr(R.string.station_rds_unavailable) else tr(R.string.station_rds_value,rds),
                style=MaterialTheme.typography.bodySmall)
            TextButton(onClick={rds?.let {input=it}},enabled=rds!=null) {Text(tr(R.string.station_use_rds))}
            TextButton(onClick={if(vm.settings.presetNames.save(receiver,station,"")) dismiss()},
                enabled=unchanged && names.name(receiver,station)!=null) {Text(tr(R.string.station_remove_name))}
            if(!unchanged) Text(tr(R.string.station_changed),color=MaterialTheme.colorScheme.error)
        }},
        confirmButton={TextButton(onClick={if(vm.settings.presetNames.save(receiver,station,input)) dismiss()},
            enabled=valid && unchanged) {Text(tr(R.string.station_save))}},
        dismissButton={TextButton(onClick=dismiss) {Text(tr(R.string.station_cancel))}})
}

/** No IP-based identity inference. An unidentifiable connection needs explicit local association. */
@Composable
internal fun LocalReceiverChooser(vm: ReceiverViewModel, dismiss: (Boolean) -> Unit) {
    val names by vm.settings.presetNames.state.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val session by vm.receiverSession.collectAsStateWithLifecycle()
    var name by rememberSaveable {mutableStateOf("")}
    val hash = com.styl15hh1.rn301controller.data.settings.PresetNameStore.udnHash(session.udn)
    val ready = status.connectionState == ConnectionState.CONNECTED && !status.stale
    AlertDialog(onDismissRequest={dismiss(false)},properties=DialogProperties(usePlatformDefaultWidth=false),
        modifier=Modifier.widthIn(max=560.dp).fillMaxWidth().padding(24.dp),title={Text(tr(R.string.station_receiver_title))},
        text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(tr(R.string.station_receiver_explanation),style=MaterialTheme.typography.bodySmall)
            names.profiles.filter { hash==null || it.udnHash==null || it.udnHash==hash }.forEach { profile ->
                OutlinedButton(onClick={if(vm.chooseLabelReceiver(profile.id)) dismiss(true)},enabled=ready,
                    modifier=Modifier.fillMaxWidth()) {Text(profile.name)}
            }
            OutlinedTextField(name,{name=it},label={Text(tr(R.string.station_receiver_name))},singleLine=true,
                modifier=Modifier.fillMaxWidth().testTag("local_receiver_name"))
        }},
        confirmButton={TextButton(onClick={if(vm.createLabelReceiver(name)) dismiss(true)},
            enabled=ready && StationName.normalized(name)?.isNotBlank()==true) {Text(tr(R.string.station_receiver_create))}},
        dismissButton={TextButton(onClick={dismiss(false)}) {Text(tr(R.string.station_cancel))}})
}

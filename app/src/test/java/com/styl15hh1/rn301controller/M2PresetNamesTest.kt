package com.styl15hh1.rn301controller

import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.settings.*
import org.junit.Assert.*
import org.junit.Test

class M2PresetNamesTest {
    private val station = PresetStation(1,TunerBand.FM,97_400_000)
    private fun info(key: PresetStation=station, name: String="TOK FM") = TunerStatus(
        preset=key.number,band=key.band.name,frequency=ReceiverFrequency(key.hz.toInt(),0,"Hz"),
        availability="Ready",tuned=true,nowPlaying=NowPlaying("TUNER",station=name))
    @Test fun unicodeValidationUsesCodePointsAndRejectsControls() {
        val emoji=String(Character.toChars(0x1F4FB))
        assertEquals(emoji.repeat(40),StationName.normalized("  "+emoji.repeat(40)+"  "))
        assertNull(StationName.normalized(emoji.repeat(41)))
        assertEquals("東京 Łódź 서울",StationName.normalized(" 東京 Łódź 서울 "))
        assertNull(StationName.normalized("\nName"));assertNull(StationName.normalized("A\u0085B"))
        assertNull(StationName.normalized("\uD800"));assertEquals("",StationName.normalized("   "))
    }
    @Test fun normalizedFmAndAmKeysMatchAcrossRepresentations() {
        assertEquals(station,PresetStation.stored(TunerPreset(1,"1 : FM 97,400 MHz")))
        assertEquals(station,PresetStation.current(info()))
        assertEquals(97_400_000L,PresetStation.frequency(TunerBand.FM,ReceiverFrequency(9740,2,"MHz")))
        assertEquals(PresetStation(40,TunerBand.AM,1_134_000),PresetStation.stored(TunerPreset(40,"AM 1134 kHz")))
        assertEquals(1_134_000L,PresetStation.frequency(TunerBand.AM,ReceiverFrequency(1134,3,"MHz")))
        assertNull(PresetStation.stored(TunerPreset(1,"FM 100 kHz")))
        assertNull(PresetStation.stored(TunerPreset(1,"Station")))
    }
    @Test fun allFortyNamesCreateEditRemoveAndRestore() {
        val memory=MemorySettingsStore();val store=PresetNameStore(memory);val id=store.createProfile("Living room")!!
        for(n in 1..40) assertTrue(store.save(id,station.copy(number=n),"Station $n"))
        assertEquals(40,PresetNameStore(memory).state.value.labels.size)
        assertTrue(store.save(id,station," Edited "));assertEquals("Edited",PresetNameStore(memory).state.value.name(id,station))
        assertTrue(store.save(id,station," "));assertNull(PresetNameStore(memory).state.value.name(id,station))
        assertFalse(store.save(id,station,"a\nb"));assertFalse(store.save("unknown",station,"name"))
    }
    @Test fun receiverProfilesIsolateAndUdnSurvivesAddressChanges() {
        val memory=MemorySettingsStore();val store=PresetNameStore(memory)
        val a=store.createProfile("A","uuid:receiver-one")!!;val b=store.createProfile("B","uuid:receiver-two")!!
        store.save(a,station,"A station");assertNull(store.state.value.name(b,station))
        assertEquals(a,PresetNameStore(memory).identifiedProfile("UUID:RECEIVER-ONE"))
        assertNull(store.identifiedProfile("192.168.1.1"));assertNull(store.identifiedProfile(null))
        assertNotEquals(a,b)
    }
    @Test fun frequencyMismatchHidesButNeverDeletesLabels() {
        val memory=MemorySettingsStore();val store=PresetNameStore(memory);val id=store.createProfile("A")!!
        store.save(id,station,"Old station")
        assertNull(store.state.value.name(id,station.copy(hz=98_000_000)))
        assertNull(store.state.value.name(id,station.copy(band=TunerBand.AM)))
        val old=TunerState(status=info(),presetsLoaded=true,presets=listOf(TunerPreset(1,"FM 98.00 MHz")))
        assertNull(store.state.value.activeName(id,old))
        assertEquals("Old station",store.state.value.activeName(id,old.copy(presetsLoaded=false,presetError=ReceiverError(ErrorKind.TIMEOUT))))
        assertEquals("Old station",PresetNameStore(memory).state.value.name(id,station))
    }
    @Test fun corruptStoredRowsAreIgnoredWithoutDestroyingValidEntries() {
        val memory=MemorySettingsStore();val store=PresetNameStore(memory);val id=store.createProfile("A")!!;store.save(id,station,"Valid")
        memory.write("preset_names_v1",memory.read("preset_names_v1")+"\nmalformed")
        assertEquals("Valid",PresetNameStore(memory).state.value.name(id,station))
    }
    @Test fun rdsNeedsTwoStableObservationsAndBlocksCarriedStationText() {
        val tracker=RdsConfirmation()
        assertNull(tracker.observe(info()));assertEquals("TOK FM",tracker.observe(info())?.name)
        val next=station.copy(number=2,hz=98_000_000)
        assertNull(tracker.observe(info(next)));assertNull(tracker.observe(info(next)))
        assertNull(tracker.observe(info(next,"New station")))
        assertEquals("New station",tracker.observe(info(next,"New station"))?.name)
    }
    @Test fun rdsInvalidationAndUntunedTransitionDoNotLeakPriorStation() {
        val tracker=RdsConfirmation();tracker.observe(info());tracker.observe(info());tracker.invalidate()
        val next=station.copy(number=2,hz=98_000_000)
        assertNull(tracker.observe(info(next).copy(tuned=false)))
        assertNull(tracker.observe(info(next)));assertNull(tracker.observe(info(next)))
        tracker.observe(info(next,""));assertNull(tracker.observe(info(next)))
        assertNotNull(tracker.observe(info(next)))
    }
    @Test fun suggestionRequiresConnectedActiveMatchingStation() {
        val receiver=ReceiverStatus(connectionState=ConnectionState.CONNECTED,powerState=PowerState.ON,currentSource=Source("TUNER"))
        val tuner=TunerState(status=info());val confirmed=ConfirmedRds(station,"TOK FM")
        assertEquals("TOK FM",rdsSuggestion(receiver,tuner,station,confirmed))
        assertNull(rdsSuggestion(receiver.copy(stale=true),tuner,station,confirmed))
        assertNull(rdsSuggestion(receiver.copy(currentSource=Source("CD")),tuner,station,confirmed))
        assertNull(rdsSuggestion(receiver,tuner,station.copy(number=2),confirmed))
        assertNull(rdsSuggestion(receiver,tuner.copy(error=ReceiverError(ErrorKind.TIMEOUT)),station,confirmed))
        assertNull(rdsSuggestion(receiver,tuner,station,null))
    }
}

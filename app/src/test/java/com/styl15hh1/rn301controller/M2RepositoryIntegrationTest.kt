package com.styl15hh1.rn301controller

import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.protocol.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.data.settings.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class M2RepositoryIntegrationTest {
 private class Fake: YamahaTransport {
  val delegate=ServerFake().apply {source="TUNER"}
  val commands=mutableListOf<YamahaCommand>()
  var presetTitle="FM 97.40 MHz"
  var failPresets=false
  var descriptions=0
  override suspend fun resolve(address:ReceiverAddress)=delegate.resolve(address)
  override suspend fun description(ip:String):String {descriptions++;return delegate.description(ip)}
  override suspend fun command(ip:String,command:YamahaCommand):String {
   commands+=command
   fun fixture(name:String)=javaClass.classLoader!!.getResource(name)!!.readText()
   return when(command) {
    YamahaCommand.TunerConfig -> fixture("rn301-tuner-config.xml")
    YamahaCommand.TunerInfo -> fixture("rn301-tuner-not-ready.xml").replace("Not Ready","Ready").replace("Negate","Assert")
     .replace("<Program_Service></Program_Service>","<Program_Service>TOK FM</Program_Service>")
    YamahaCommand.TunerPresets -> {
     if(failPresets) throw YamahaException(ReceiverError(ErrorKind.TIMEOUT))
     """<YAMAHA_AV rsp="GET" RC="0"><Tuner><Play_Control><Preset><Preset_Sel_Item><Item_1><Param>1</Param><RW>RW</RW><Title>$presetTitle</Title></Item_1></Preset_Sel_Item></Preset></Play_Control></Tuner></YAMAHA_AV>"""
    }
    else -> delegate.command(ip,command)
   }
  }
 }
 private fun repo(fake:Fake)=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
 @Test fun connectionIdentityUsesExistingReadsAndRebindsAcrossHosts()=runBlocking {
  val fake=Fake();val repo=repo(fake);val names=PresetNameStore(MemorySettingsStore())
  repo.connect("receiver-one","uuid:receiver-one")
  val token=repo.localReceiverSession.value.token
  val id=names.createProfile("Living room",repo.localReceiverSession.value.udn)!!
  val calls=fake.commands.toList()
  assertEquals(listOf(YamahaCommand.Config,YamahaCommand.Status),calls)
  assertEquals(1,fake.descriptions)
  repo.connect("receiver-new-ip","uuid:receiver-one")
  assertNotEquals(token,repo.localReceiverSession.value.token)
  assertEquals(id,names.identifiedProfile(repo.localReceiverSession.value.udn))
  repo.connect("receiver-new-ip","uuid:different-receiver")
  assertNull(names.identifiedProfile(repo.localReceiverSession.value.udn))
  repo.connect("receiver-new-ip")
  assertNull(repo.localReceiverSession.value.udn)
 }
 @Test fun authoritativeMismatchHidesNameWhileFailedRefreshKeepsStoredLabel()=runBlocking {
  val fake=Fake();val repo=repo(fake);repo.connect("receiver");repo.showTuner(true);repo.refresh()
  val names=PresetNameStore(MemorySettingsStore());val id=names.createProfile("Room")!!
  val key=PresetStation.stored(repo.tuner.value.presets.single())!!;names.save(id,key,"Secret local alias")
  fake.failPresets=true;repo.refreshTuner()
  assertEquals("Secret local alias",names.state.value.name(id,key))
  fake.failPresets=false;fake.presetTitle="FM 99.00 MHz";repo.refreshTuner()
  assertNull(names.state.value.name(id,PresetStation.stored(repo.tuner.value.presets.single())))
  assertNull(names.state.value.activeName(id,repo.tuner.value))
  assertEquals("Secret local alias",names.state.value.name(id,key))
 }
 @Test fun rdsConfirmationIsPassiveAndLocalNamesNeverEnterReport()=runBlocking {
  val fake=Fake();val repo=repo(fake);repo.connect("receiver");repo.showTuner(true)
  repo.refresh();assertNull(repo.confirmedRds.value)
  val before=fake.commands.size;repo.refresh()
  assertEquals(listOf(YamahaCommand.Status,YamahaCommand.TunerInfo),fake.commands.drop(before))
  assertEquals("TOK FM",repo.confirmedRds.value?.name)
  val names=PresetNameStore(MemorySettingsStore());val id=names.createProfile("Private room")!!
  val key=PresetStation.current(repo.tuner.value.status)!!;val count=fake.commands.size
  names.save(id,key,"Secret local alias");assertEquals(count,fake.commands.size)
  assertEquals("TOK FM",repo.tuner.value.status?.nowPlaying?.station)
  val text=CompatibilityText.format(repo.compatibilityReport("receiver"),"1.2.0") {it}
  assertFalse(text.contains("Secret local alias"));assertFalse(text.contains("Private room"))
  assertTrue(fake.commands.all {YamahaXmlBuilder.build(it).contains("cmd=\"GET\"")})
 }
}

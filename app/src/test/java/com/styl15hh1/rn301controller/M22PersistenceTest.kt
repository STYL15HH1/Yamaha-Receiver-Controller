package com.styl15hh1.rn301controller

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.data.settings.*
import com.styl15hh1.rn301controller.data.discovery.*
import com.styl15hh1.rn301controller.ui.ReceiverViewModel
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class M22PersistenceTest {
 private val context=ApplicationProvider.getApplicationContext<Context>()
 private val station=PresetStation(1,TunerBand.FM,97400000L)
 private fun settings()=AppSettings(PreferencesSettingsStore(context))
 private fun repository(address:String):YamahaRepository {
  val fake=ServerFake()
  val transport=object:YamahaTransport by fake {override suspend fun resolve(address:ReceiverAddress)=address.host}
  return YamahaRepository(transport,object:AddressStore {override suspend fun read()=address;override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
 }
 private fun stored(udn:String?="uuid:receiver-one"):String {
  val names=settings().presetNames;val id=names.createProfile("Living room",udn)!!
  assertTrue(names.save(id,station,"My station"));return id
 }
 @Test fun savedAddressStartupRestoresFromFreshPreferencesAndVerifiedDiscovery()=runBlocking {
  val id=stored();val repo=repository("192.168.1.55");repo.connect("192.168.1.55")
  var scans=0
  val vm=ReceiverViewModel(repo,YamahaDiscovery {scans++;DiscoveryState(DiscoveryPhase.FOUND,listOf(DiscoveredReceiver("192.168.1.55","R-N301","Room","uuid:receiver-one")))},settings())
  ShadowLooper.idleMainLooper()
  assertEquals("Data already persisted", "My station",vm.settings.presetNames.state.value.name(id,station))
  assertEquals("Restore the active profile, not only its stored labels",id,vm.labelReceiver.value)
  assertEquals(1,scans)
  repo.refresh();ShadowLooper.idleMainLooper();assertEquals(1,scans)
 }
 @Test fun newRepositoryAndChangedIpRestoreSameVerifiedReceiver()=runBlocking {
  val id=stored()
  for(address in listOf("192.168.1.55","192.168.1.88")) {
   val repo=repository(address);repo.connect(address,"uuid:receiver-one")
   val vm=ReceiverViewModel(repo,settings=settings());ShadowLooper.idleMainLooper()
   assertEquals(id,vm.labelReceiver.value)
   assertEquals("My station",vm.settings.presetNames.state.value.name(id,station))
   assertNull(vm.settings.presetNames.state.value.name(id,station.copy(hz=99000000L)))
  }
 }
 @Test fun unrelatedReceiverAtSameIpDoesNotInheritNames()=runBlocking {
  val id=stored();val repo=repository("192.168.1.55");repo.connect("192.168.1.55")
  val vm=ReceiverViewModel(repo,YamahaDiscovery {DiscoveryState(DiscoveryPhase.FOUND,listOf(DiscoveredReceiver("192.168.1.55","R-N301","Room","uuid:different-device")))},settings())
  ShadowLooper.idleMainLooper();assertNull(vm.labelReceiver.value)
  assertEquals("My station",settings().presetNames.state.value.name(id,station))
 }
 @Test fun unboundM2DataIsPreservedAndExplicitAssociationMigratesIt()=runBlocking {
  val id=stored(null);val repo=repository("192.168.1.55");repo.connect("192.168.1.55","uuid:receiver-one")
  val vm=ReceiverViewModel(repo,settings=settings());ShadowLooper.idleMainLooper()
  assertNull(vm.labelReceiver.value);assertTrue(vm.chooseLabelReceiver(id))
  val fresh=settings();assertEquals(id,fresh.presetNames.identifiedProfile("uuid:receiver-one"))
  assertEquals("My station",fresh.presetNames.state.value.name(id,station))
 }
 @Test fun labelAndProfileWritesReachDiskBeforeSaveReturns() {
  stored()
  val file=java.io.File(context.applicationInfo.dataDir,"shared_prefs/application_settings.xml")
  assertTrue("Durable local metadata before reporting save success",file.exists())
  val xml=file.readText();assertTrue(xml.contains("preset_names_v1"));assertTrue(xml.contains("preset_profiles_v1"))
 }
 @Test fun staleDiscoveryAndOtherAddressesCannotChangeConnectionIdentity()=runBlocking {
  val repo=repository("192.168.1.55");repo.connect("192.168.1.55")
  val old=repo.localReceiverSession.value.token
  assertFalse(repo.acceptDiscoveredIdentity(old,"192.168.1.88","uuid:receiver-one"))
  repo.connect("192.168.1.55")
  assertFalse(repo.acceptDiscoveredIdentity(old,"192.168.1.55","uuid:receiver-one"))
  assertNull(repo.localReceiverSession.value.udn)
 }
 @Test fun diskSnapshotRestoresLabelsWithoutSharedPreferencesMemoryCache() {
  val id=stored()
  val file=java.io.File(context.applicationInfo.dataDir,"shared_prefs/application_settings.xml")
  val root=javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
  val entries=root.getElementsByTagName("string")
  val disk=(0 until entries.length).associate {i ->
   val node=entries.item(i) as org.w3c.dom.Element;node.getAttribute("name") to node.textContent
  }
  val fresh=AppSettings(object:SettingsStore {override fun read(key:String)=disk[key];override fun write(key:String,value:String)=error("Read-only restart snapshot")})
  assertEquals(id,fresh.presetNames.identifiedProfile("uuid:receiver-one"))
  assertEquals("My station",fresh.presetNames.state.value.name(id,station))
 }
 @Test fun failedDiskWriteDoesNotPublishUnsavedName() {
  var fail=false;val memory=MemorySettingsStore()
  val names=PresetNameStore(object:SettingsStore {
   override fun read(key:String)=memory.read(key)
   override fun write(key:String,value:String) {if(fail) error("Disk failure");memory.write(key,value)}
  })
  val id=names.createProfile("Room")!!;assertTrue(names.save(id,station,"Saved"));fail=true
  assertFalse(names.save(id,station,"Unsaved"));assertEquals("Saved",names.state.value.name(id,station))
  assertNull(names.createProfile("Unsaved profile"))
 }
}

package com.styl15hh1.rn301controller

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.protocol.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.ui.*
import java.io.File
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Production screens with deterministic offline transport. No alternate preview UI. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="en-rUS-w1280dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class M11ProductionPreviewTest {
 @get:Rule val compose=createComposeRule()
 private fun render(name:String, source:String="TUNER", page:ReceiverPage=ReceiverPage.HOME, presets:Int=11,
     power:String="On", offline:Boolean=false) {
  val calls=mutableListOf<YamahaCommand>()
  var fail=false
  fun fixture(name:String)=javaClass.classLoader!!.getResource(name)!!.readText()
  val server=ServerFake().apply {this.source=source;max=8}
  val fake=object:YamahaTransport by server {
   override suspend fun command(ip:String,command:YamahaCommand):String {
    calls+=command
    if(fail) throw YamahaException(ReceiverError(ErrorKind.NETWORK_UNAVAILABLE))
    return when(command) {
     YamahaCommand.Status -> statusXml(power=power,value=40,source=source)
     YamahaCommand.TunerConfig -> fixture("rn301-tuner-config.xml")
     YamahaCommand.TunerInfo -> fixture("rn301-tuner-not-ready.xml").replace("Not Ready","Ready").replace("Negate","Assert")
       .replace("<Program_Service></Program_Service>","<Program_Service>TOK FM</Program_Service>")
       .replace("<Radio_Text_A></Radio_Text_A>","<Radio_Text_A>Sample radio programme</Radio_Text_A>")
     YamahaCommand.TunerPresets -> "<YAMAHA_AV rsp=\"GET\" RC=\"0\"><Tuner><Play_Control><Preset><Preset_Sel_Item>"+
       (1..presets).joinToString("") { "<Item_$it><Param>$it</Param><RW>RW</RW><Title>$it : FM ${87+it/3}.40 MHz</Title></Item_$it>" }+
       "</Preset_Sel_Item></Preset></Play_Control></Tuner></YAMAHA_AV>"
     YamahaCommand.SpotifyInfo -> """<YAMAHA_AV rsp="GET" RC="0"><Spotify><Play_Info><Feature_Availability>Ready</Feature_Availability><Playback_Info>Play</Playback_Info><Meta_Info><Artist>Dire Straits</Artist><Track>Money for Nothing</Track><Album>Brothers in Arms</Album></Meta_Info></Play_Info></Spotify></YAMAHA_AV>"""
     YamahaCommand.NetRadioList -> radioListXml(max=8, entries=(1..8).joinToString("") { "<Line_$it><Txt>Sample station $it</Txt><Attribute>Item</Attribute></Line_$it>" })
     YamahaCommand.NetRadioInfo -> radioInfoXml()
     else -> server.command(ip,command)
    }
   }
  }
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver");repo.showTuner(true);repo.showPlayer(true);repo.refresh()}
  val vm=ReceiverViewModel(repo)
  vm.settings.volumeExpanded(true);vm.settings.sourcesExpanded(true)
  vm.settings.quickSources(listOf("OPTICAL","TUNER","Spotify","NET RADIO"))
  when(page) {
   ReceiverPage.TUNER -> vm.openTuner()
   ReceiverPage.SETTINGS -> vm.settings()
   ReceiverPage.PLAYER -> vm.openPlayer()
   ReceiverPage.BROWSER -> vm.source(source)
   else -> Unit
  }
  if(offline) {fail=true;runBlocking {repo.refresh()}}
  compose.setContent {ReceiverTheme(false) {Column {
   Surface(color=MaterialTheme.colorScheme.primaryContainer) {
    Text("Production UI preview · Sample data · Offline transport",Modifier.fillMaxWidth().padding(6.dp),style=MaterialTheme.typography.labelSmall)
   }
   Box(Modifier.weight(1f)) {ReceiverScreen(vm,vm.settings) {}}
  }}}
  compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
  compose.waitForIdle()
  val before=calls.toList()
  val dir=File("../.work/previews/v1.3.0/M1.1-final").apply {mkdirs()}
  File(dir,"$name.png").outputStream().use {compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)}
  compose.runOnIdle {assertEquals("Rendering must not send commands",before,calls)}
  if(offline) compose.onNodeWithText("Connected", substring=true).assertDoesNotExist()
  if(page==ReceiverPage.HOME) compose.onNodeWithTag("active_source_card").assertExists()
  if(page==ReceiverPage.TUNER) {
   compose.onNodeWithContentDescription("Preset $presets").assertExists()
   assertEquals(presets,repo.tuner.value.presets.size)
  }
  compose.runOnIdle {vm.foreground(false)}
 }
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi") fun phoneTunerHome()=render("01-phone-home-tuner")
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi") fun phoneSpotifyHome()=render("02-phone-home-spotify",source="Spotify")
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi") fun phoneOpticalHome()=render("03-phone-home-optical",source="OPTICAL")
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi") fun phoneTuner()=render("04-phone-tuner",page=ReceiverPage.TUNER)
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi") fun phoneSettings()=render("05-phone-settings",page=ReceiverPage.SETTINGS)
 @Test fun tabletTunerHome()=render("06-tablet-home-tuner")
 @Test fun tabletSpotifyHome()=render("07-tablet-home-spotify",source="Spotify")
 @Test fun tabletOpticalHome()=render("08-tablet-home-optical",source="OPTICAL")
 @Test fun tabletTunerEleven()=render("09-tablet-tuner-11",page=ReceiverPage.TUNER)
 @Test fun tabletTunerForty()=render("10-tablet-tuner-40",page=ReceiverPage.TUNER,presets=40)
 @Test fun tabletPlayer()=render("11-tablet-player",source="Spotify",page=ReceiverPage.PLAYER)
 @Test fun tabletServer()=render("12-tablet-server",source="SERVER",page=ReceiverPage.BROWSER)
 @Test fun tabletRadio()=render("13-tablet-net-radio",source="NET RADIO",page=ReceiverPage.BROWSER)
 @Test fun tabletSettings()=render("14-tablet-settings",page=ReceiverPage.SETTINGS)
 @Test @Config(qualifiers="en-rUS-w800dp-h1280dp-mdpi") fun tabletPortrait()=render("15-tablet-portrait",source="Spotify")
 @Test fun offline()=render("16-tablet-offline",offline=true)
 @Test fun standby()=render("17-tablet-standby",power="Standby")
}

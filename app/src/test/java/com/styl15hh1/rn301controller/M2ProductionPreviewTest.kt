package com.styl15hh1.rn301controller

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.semantics.SemanticsProperties
import com.styl15hh1.rn301controller.data.settings.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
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
@Config(sdk=[35], qualifiers="en-rUS-w1152dp-h720dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class M2ProductionPreviewTest {
 @get:Rule val compose=createComposeRule()
 private val restoration by lazy {StateRestorationTester(compose)}
 private fun SemanticsNodeInteraction.unclipped(): androidx.compose.ui.geometry.Rect {
  val b=getUnclippedBoundsInRoot()
  return androidx.compose.ui.geometry.Rect(b.left.value,b.top.value,b.right.value,b.bottom.value)
 }
 private fun render(name:String, source:String="TUNER", page:ReceiverPage=ReceiverPage.HOME, presets:Int=11,
     power:String="On", offline:Boolean=false, stopped:Boolean=false, favoriteCount:Int=4, expanded:Boolean=false, category:String?=null, manual:Boolean=false, fontScale:Float=1f, fit:Boolean=true, checkActions:Boolean=false, named:Boolean=true, editPreset:Int?=null, accessibility:Boolean=false, restore:Boolean=false, longName:Boolean=false, chooseProfile:Boolean=false) {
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
       .replace("<Radio_Text_A></Radio_Text_A>","<Radio_Text_A>RMF FM — długa informacja stacji radiowej i aktualny program bez reklam</Radio_Text_A>")
     YamahaCommand.TunerPresets -> "<YAMAHA_AV rsp=\"GET\" RC=\"0\"><Tuner><Play_Control><Preset><Preset_Sel_Item>"+
       (1..presets).joinToString("") { "<Item_$it><Param>$it</Param><RW>RW</RW><Title>$it : FM ${if(it==1) 97 else 87+it/3}.40 MHz</Title></Item_$it>" }+
       "</Preset_Sel_Item></Preset></Play_Control></Tuner></YAMAHA_AV>"
     YamahaCommand.SpotifyInfo -> """<YAMAHA_AV rsp="GET" RC="0"><Spotify><Play_Info><Feature_Availability>Ready</Feature_Availability><Playback_Info>${if(stopped) "Stop" else "Play"}</Playback_Info><Meta_Info><Artist>${if(stopped) "" else "Dire Straits"}</Artist><Track>${if(stopped) "" else "Money for Nothing"}</Track><Album>${if(stopped) "" else "Brothers in Arms"}</Album></Meta_Info></Play_Info></Spotify></YAMAHA_AV>"""
     YamahaCommand.NetRadioList -> radioListXml(max=8, entries=(1..8).joinToString("") { "<Line_$it><Txt>Sample station $it</Txt><Attribute>Item</Attribute></Line_$it>" })
     YamahaCommand.NetRadioInfo -> radioInfoXml()
     else -> server.command(ip,command)
    }
   }
  }
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver");repo.showTuner(true);repo.showPlayer(true);repo.refresh();repo.refresh()}
  val vm=ReceiverViewModel(repo)
  vm.settings.volumeExpanded(true);vm.settings.sourcesExpanded(expanded)
  vm.settings.quickSources(listOf("OPTICAL","TUNER","Spotify","NET RADIO").take(favoriteCount))
  when(page) {
   ReceiverPage.TUNER -> vm.openTuner()
   ReceiverPage.SETTINGS -> vm.settings()
   ReceiverPage.PLAYER -> vm.openPlayer()
   ReceiverPage.BROWSER -> vm.source(source)
   else -> Unit
  }
  if(offline) {fail=true;runBlocking {repo.refresh()}}
  restoration.setContent {ReceiverTheme(false) {
   val density=LocalDensity.current
   CompositionLocalProvider(LocalDensity provides Density(density.density,fontScale)) {
   Column {
    Surface(color=MaterialTheme.colorScheme.primaryContainer) {
     Text("Sample UI · 24dp status-bar reserve",Modifier.fillMaxWidth().height(24.dp),style=MaterialTheme.typography.labelSmall)
    }
    Box(Modifier.weight(1f).testTag("available_viewport")) {ReceiverScreen(vm,vm.settings) {}}
    Surface(color=MaterialTheme.colorScheme.surfaceContainerLow) {
     Text("48dp navigation-bar reserve",Modifier.fillMaxWidth().height(48.dp),style=MaterialTheme.typography.labelSmall)
    }
   }
   }
  }}
  compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
  compose.waitForIdle()
  if(!chooseProfile) compose.runOnIdle {assertTrue(vm.createLabelReceiver("Living room"))}
  compose.waitForIdle()
  if(named && !chooseProfile) compose.runOnIdle {
   val receiver=vm.labelReceiver.value!!
   repo.tuner.value.presets.filter {it.number%2==1}.forEach {preset ->
    val key=PresetStation.stored(preset)!!
    assertTrue(vm.settings.presetNames.save(receiver,key,if(longName) "A very long international station 東京 FM" else "Local station ${preset.number}"))
   }
  }
  compose.waitForIdle()
  val before=calls.toList()
  if(editPreset!=null) {
   val tile=compose.onNodeWithContentDescription("Preset $editPreset").performScrollTo()
   if(accessibility) {
    val actions=tile.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsActions.CustomActions]
    assertTrue(actions.first {it.label=="Edit station name"}.action())
   } else tile.performTouchInput {longClick()}
   if(chooseProfile) {
    compose.onNodeWithTag("local_receiver_name").performTextInput("Receiver A")
    compose.onNodeWithText("Create profile").performClick()
   }
   compose.onNodeWithTag("station_name_input").assertExists()
   val use=compose.onNodeWithText("Use RDS name")
   if(editPreset==1) use.assertIsEnabled() else use.assertIsNotEnabled()
   if(restore) {
    compose.onNodeWithTag("station_name_input").performTextReplacement("東京 Łódź Seoul")
    compose.runOnIdle {vm.settings.displayLayout(DisplayLayout.PHONE)}
    compose.onNodeWithTag("station_name_input").assertTextContains("東京 Łódź Seoul")
    compose.runOnIdle {vm.settings.displayLayout(DisplayLayout.AUTOMATIC)}
    restoration.emulateSavedInstanceStateRestore()
    compose.onNodeWithTag("station_name_input").assertTextContains("東京 Łódź Seoul")
   }
  }
  if(longName && page==ReceiverPage.TUNER) {
   compose.onNodeWithContentDescription("Preset 1").performScrollTo().assertIsDisplayed()
   val text=compose.onNode(hasText("A very long international station 東京 FM") and
       hasAnyAncestor(hasContentDescription("Preset 1")),useUnmergedTree=true)
   val layouts=mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
   text.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) {it(layouts)}
   assertEquals(1,layouts.single().lineCount)
   assertTrue(layouts.single().isLineEllipsized(0))
  }
  val dir=File("../.work/previews/v1.3.0/M2").apply {mkdirs()}
  val roots=compose.onAllNodes(isRoot())
  val root=roots[roots.fetchSemanticsNodes().lastIndex]
  if(editPreset!=null) {
   // Robolectric PixelCopy captures the activity window; draw the actual native dialog window.
   compose.runOnIdle {
    val view=org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
    val bitmap=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
    view.draw(android.graphics.Canvas(bitmap))
    File(dir,"$name.png").outputStream().use {bitmap.compress(Bitmap.CompressFormat.PNG,100,it)}
   }
  } else File(dir,"$name.png").outputStream().use {root.captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)}
  compose.runOnIdle {assertEquals("Editing names must not send commands",before,calls)}
  if(checkActions) {
   compose.onNodeWithTag("station_name_input").performTextReplacement("x".repeat(41))
   compose.onNodeWithText("Save").assertIsNotEnabled()
   compose.onNodeWithTag("station_name_input").performTextReplacement("My station")
   compose.onNodeWithText("Use RDS name").performClick()
   compose.onNodeWithTag("station_name_input").assertTextContains("TOK FM")
   compose.onNodeWithTag("station_name_input").performTextReplacement(" My station ")
   compose.onNodeWithText("Save").performClick()
   compose.onNodeWithTag("station_name_input").assertDoesNotExist()
   compose.runOnIdle {
    assertEquals("My station",vm.settings.presetNames.state.value.name(vm.labelReceiver.value, PresetStation.stored(repo.tuner.value.presets.first())))
    assertEquals("TOK FM",repo.tuner.value.status?.nowPlaying?.station)
    assertEquals(before,calls)
   }
   compose.onNodeWithContentDescription("Preset 1").performScrollTo().performTouchInput {longClick()}
   compose.onNodeWithText("Remove custom name").performClick()
   compose.runOnIdle {assertNull(vm.settings.presetNames.state.value.name(vm.labelReceiver.value,PresetStation.stored(repo.tuner.value.presets.first())));assertEquals(before,calls)}
   compose.onNodeWithContentDescription("Preset 2").performScrollTo().performClick()
   compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
   assertEquals(listOf(YamahaCommand.SetPreset(2)),calls.drop(before.size).filterIsInstance<YamahaCommand.SetPreset>())
  }
  if(page==ReceiverPage.HOME) {
   if(named) compose.onNodeWithText(if(longName) "A very long international station 東京 FM" else "Local station 1").assertExists()
   else compose.onNodeWithText("TOK FM").assertExists()
  }
  if(presets==40 && editPreset==null) compose.onNodeWithContentDescription("Preset 40").performScrollTo().assertIsDisplayed()
  compose.runOnIdle {vm.foreground(false)}
 }
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneNamedPresets()=render("01-phone-tuner",page=ReceiverPage.TUNER)
 @Test fun tabletEleven()=render("02-tablet-tuner-11",page=ReceiverPage.TUNER)
 @Test fun tabletForty()=render("03-tablet-tuner-40",page=ReceiverPage.TUNER,presets=40)
 @Test fun editorMatchingRds()=render("04-editor-rds",page=ReceiverPage.TUNER,editPreset=1)
 @Test fun editorOtherStation()=render("05-editor-no-rds",page=ReceiverPage.TUNER,editPreset=2)
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneEditorRestoration()=render("06-phone-editor",page=ReceiverPage.TUNER,editPreset=1,restore=true)
 @Test fun localEditingAndShortTapAreSeparate()=render("07-editor-actions",page=ReceiverPage.TUNER,editPreset=1,checkActions=true,accessibility=true)
 @Test fun chooseLocalProfileBeforeEditing()=render("08-profile-editor",page=ReceiverPage.TUNER,editPreset=1,chooseProfile=true)
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneHomeCustom()=render("09-phone-home-custom")
 @Test fun tabletHomeCustom()=render("10-tablet-home-custom")
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun homeWithoutCustom()=render("11-phone-home-rds",named=false)
 @Test fun largeFontNames()=render("12-large-font",page=ReceiverPage.TUNER,fontScale=2f,longName=true)
 @Test @Config(qualifiers="en-rUS-w320dp-h700dp-mdpi") fun narrowLongNames()=render("13-narrow-long",page=ReceiverPage.TUNER,longName=true)
}

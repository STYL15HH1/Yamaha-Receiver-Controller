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
class M13ProductionPreviewTest {
 @get:Rule val compose=createComposeRule()
 private fun SemanticsNodeInteraction.unclipped(): androidx.compose.ui.geometry.Rect {
  val b=getUnclippedBoundsInRoot()
  return androidx.compose.ui.geometry.Rect(b.left.value,b.top.value,b.right.value,b.bottom.value)
 }
 private fun render(name:String, source:String="TUNER", page:ReceiverPage=ReceiverPage.HOME, presets:Int=11,
     power:String="On", offline:Boolean=false, stopped:Boolean=false, favoriteCount:Int=4, expanded:Boolean=false, category:String?=null, manual:Boolean=false, fontScale:Float=1f, fit:Boolean=true, checkActions:Boolean=false) {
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
       (1..presets).joinToString("") { "<Item_$it><Param>$it</Param><RW>RW</RW><Title>$it : FM ${87+it/3}.40 MHz</Title></Item_$it>" }+
       "</Preset_Sel_Item></Preset></Play_Control></Tuner></YAMAHA_AV>"
     YamahaCommand.SpotifyInfo -> """<YAMAHA_AV rsp="GET" RC="0"><Spotify><Play_Info><Feature_Availability>Ready</Feature_Availability><Playback_Info>${if(stopped) "Stop" else "Play"}</Playback_Info><Meta_Info><Artist>${if(stopped) "" else "Dire Straits"}</Artist><Track>${if(stopped) "" else "Money for Nothing"}</Track><Album>${if(stopped) "" else "Brothers in Arms"}</Album></Meta_Info></Play_Info></Spotify></YAMAHA_AV>"""
     YamahaCommand.NetRadioList -> radioListXml(max=8, entries=(1..8).joinToString("") { "<Line_$it><Txt>Sample station $it</Txt><Attribute>Item</Attribute></Line_$it>" })
     YamahaCommand.NetRadioInfo -> radioInfoXml()
     else -> server.command(ip,command)
    }
   }
  }
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver");repo.showTuner(true);repo.showPlayer(true);repo.refresh()}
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
  compose.setContent {ReceiverTheme(false) {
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
  val before=calls.toList()
  if(category!=null) compose.onNodeWithTag("settings_category_$category").performClick()
  if(page==ReceiverPage.TUNER) compose.onNodeWithTag("manual_tuning_panel").assertDoesNotExist()
  if(manual) {
   // Normal tablet fit is verified before any scroll operation can hide an overflow.
   if(fit) compose.onNodeWithText("Manual tuning").assertIsDisplayed().performClick()
   else compose.onNodeWithText("Manual tuning").performScrollTo().performClick()
   if(fit) {
    val viewport=compose.onNodeWithTag("available_viewport").unclipped()
    val panel=compose.onNodeWithTag("manual_tuning_panel").unclipped()
    assertTrue("Expanded manual panel overflows: $panel vs $viewport",panel.bottom<=viewport.bottom)
    compose.onNode(hasSetTextAction()).assertIsDisplayed()
   }
   compose.onNodeWithText("Hide manual tuning").performClick()

   compose.onNodeWithText("Manual tuning").performScrollTo().performClick()
   compose.onNode(hasSetTextAction()).performScrollTo().performTextInput("97.40")
   compose.onNodeWithText("Hide manual tuning").performScrollTo().performClick()
   compose.onNodeWithText("Manual tuning").performClick()
   compose.onNode(hasSetTextAction()).assertTextContains("97.40")
   compose.runOnIdle {vm.settings.displayLayout(DisplayLayout.PHONE)}
   compose.onNode(hasSetTextAction()).assertTextContains("97.40")
   compose.runOnIdle {vm.settings.displayLayout(DisplayLayout.AUTOMATIC)}
   compose.onNode(hasSetTextAction()).assertTextContains("97.40")
  }
  val dir=File("../.work/previews/v1.3.0/M1.3").apply {mkdirs()}
  if(page==ReceiverPage.HOME && fit && !expanded) {
   if (!name.contains("tablet")) compose.onNodeWithContentDescription("Collapse volume").assertExists()
   val viewport=compose.onNodeWithTag("available_viewport").unclipped()
   val source=compose.onNodeWithTag("active_source_card").unclipped()
   val sources=compose.onNodeWithContentDescription("Expand sources").unclipped()
   val volume=compose.onNode(hasContentDescription("Rotary volume",substring=true)).unclipped()
   val tiles=compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)).fetchSemanticsNodes()
      .filter { it.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.isNotEmpty() }
   assertEquals(favoriteCount,tiles.size)
   assertTrue("Sources below viewport: $sources vs $viewport", sources.bottom <= viewport.bottom)
   assertTrue(source.height>0)
   assertEquals("Expanded rotary reuses bottom control space",218f,volume.height,0.5f)
   val value=compose.onNodeWithText("40",useUnmergedTree=true).unclipped()
   assertEquals(volume.center.x,value.center.x,1f)
   assertEquals(volume.center.y,value.center.y,1f)
   val selected=compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))
   tiles.indices.forEach { index ->
    val b=selected[index].unclipped()
    assertTrue("Favorite clipped",b.height>=48 && b.bottom<=viewport.bottom)
   }
   File(dir,"$name-measurements.txt").writeText("viewport=$viewport\nsource=$source\nrotary=$volume\nsources=$sources\nfavorites="+tiles.map {it.boundsInRoot}.joinToString())
  }
  if(page==ReceiverPage.TUNER && fit) {
   // Restore scroll to the top after the input-retention resize exercise.
   compose.onNodeWithText("TOK FM").performScrollTo()
   val viewport=compose.onNodeWithTag("available_viewport").unclipped()
   val bar=compose.onNodeWithTag("compact_volume").unclipped()
   val presetPanel=compose.onNodeWithTag("tuner_presets").unclipped()
   assertEquals(bar.left,presetPanel.left,0.5f)
   assertEquals(bar.right,presetPanel.right,0.5f)
   assertTrue(bar.bottom<presetPanel.top)
   val controls=listOf("Volume −","Mute","Volume +").map { label ->
    compose.onNodeWithContentDescription(label).unclipped()
   }
   controls.forEach {assertTrue(it.width>=48 && it.height>=48);assertEquals(controls[0].center.y,it.center.y,0.5f)}
   controls.zipWithNext().forEach {(a,b)-> assertTrue(b.left-a.right in 8f..12f)}
   if(presets==11) assertTrue("11 presets must fit",presetPanel.bottom<=viewport.bottom)
   val panel=if(manual) compose.onNodeWithTag("manual_tuning_panel").unclipped() else null
   panel?.let {
    assertTrue(it.right<bar.left)
    assertTrue("Full manual content must fit",it.bottom<=viewport.bottom)
    val field=compose.onNode(hasSetTextAction()).unclipped()
    val tune=compose.onNodeWithText("Tune frequency").unclipped()
    assertTrue("Input and Tune share a row",tune.left>=field.right && tune.center.y in field.top..field.bottom)
   }
   File(dir,"$name-measurements.txt").writeText("viewport=$viewport\nvolumeBar=$bar\npresets=$presetPanel\nmanual=$panel\ncontrols=$controls")
  }
  File(dir,"$name.png").outputStream().use {compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)}
  if(name.startsWith("20-") || name.startsWith("21-")) compose.onNodeWithContentDescription("Expand sources").performScrollTo().assertIsDisplayed()
  compose.runOnIdle {assertEquals("Layout, category and expansion changes must not send commands",before,calls)}
  if(page==ReceiverPage.TUNER) {
   compose.onNodeWithContentDescription("Preset $presets").assertExists()
   assertEquals(presets,repo.tuner.value.presets.size)
   if(presets==40) compose.onNodeWithContentDescription("Preset 40").performScrollTo().assertIsDisplayed()
   if(manual && !fit) compose.onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed()
   if(checkActions) {
    val field=compose.onNode(hasSetTextAction())
    field.performTextReplacement("300")
    compose.onNodeWithText("Tune frequency").assertIsNotEnabled()
    assertEquals(before,calls)
    field.performTextReplacement("97.40")
    compose.onNodeWithText("Tune frequency").assertIsEnabled().performClick()
    compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
    assertEquals(listOf(YamahaCommand.TuneFm(9740)),calls.filterIsInstance<YamahaCommand.TuneFm>())
    compose.onNodeWithText("Seek down").performClick()
    compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
    assertEquals(listOf(YamahaCommand.SeekFm(false)),calls.filterIsInstance<YamahaCommand.SeekFm>())
   }
  }
  compose.runOnIdle {vm.foreground(false)}
 }
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneTunerHome()=render("01-phone-home-tuner")
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneSpotify()=render("02-phone-home-spotify",source="Spotify")
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneOptical()=render("03-phone-home-optical",source="OPTICAL")
 @Test fun tabletTunerHome()=render("04-tablet-home-tuner")
 @Test fun tabletSpotify()=render("05-tablet-home-spotify",source="Spotify")
 @Test fun tabletOptical()=render("06-tablet-home-optical",source="OPTICAL")
 @Test fun tabletManualCollapsed()=render("07-tablet-tuner-collapsed",page=ReceiverPage.TUNER)
 @Test fun tabletManualExpanded()=render("08-tablet-tuner-expanded",page=ReceiverPage.TUNER,manual=true)
 @Test fun tabletFortyPresets()=render("09-tablet-tuner-40",page=ReceiverPage.TUNER,presets=40)
 @Test @Config(qualifiers="en-rUS-w411dp-h500dp-mdpi") fun shortWindow()=render("20-short-window",fit=false)
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun largeFont()=render("21-large-font",fontScale=2f,fit=false)
 @Test @Config(qualifiers="en-rUS-w384dp-h824dp-mdpi") fun phoneSpotifyStopped()=render("12-phone-home-spotify-stopped",source="Spotify",stopped=true)
 @Test fun tabletSpotifyStopped()=render("13-tablet-home-spotify-stopped",source="Spotify",stopped=true)
 @Test fun tabletManualValidationAndCommands()=render("14-tablet-manual-validation",page=ReceiverPage.TUNER,manual=true,checkActions=true)
 @Test @Config(qualifiers="en-rUS-w1152dp-h500dp-mdpi") fun shortTuner()=render("22-short-tuner",page=ReceiverPage.TUNER,manual=true,fit=false)
 @Test fun largeFontTuner()=render("23-large-font-tuner",page=ReceiverPage.TUNER,manual=true,fontScale=2f,fit=false)

}

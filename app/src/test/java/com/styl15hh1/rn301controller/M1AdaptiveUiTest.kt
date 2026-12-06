package com.styl15hh1.rn301controller

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.protocol.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.data.settings.*
import com.styl15hh1.rn301controller.ui.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="en-rUS-w1280dp-h900dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class M1AdaptiveUiTest {
 @get:Rule val compose=createComposeRule()
 private val commands=mutableListOf<YamahaCommand>()
 private fun vm():ReceiverViewModel {
  val fake=object:YamahaTransport {
   override suspend fun resolve(address:ReceiverAddress)="192.168.1.55"
   override suspend fun description(ip:String)="""<Unit_Description Unit_Name="R-N301"/>"""
   override suspend fun command(ip:String,command:YamahaCommand):String {
    commands.add(command)
    return when(command) {
     YamahaCommand.Config->configXml
     YamahaCommand.Status->statusXml(value=40,source="Spotify")
     else->"""<YAMAHA_AV rsp="GET" RC="0"/>"""
    }
   }
  }
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="";override suspend fun write(address:String)=Unit})
  runBlocking {repo.connect("receiver")}
  return ReceiverViewModel(repo)
 }
 @Test fun expandedHomeAndPreferenceResizeDoNotSendCommands() {
  val vm=vm();var width by mutableStateOf(1200.dp)
  compose.setContent {ReceiverTheme(false) {Box(Modifier.width(width).fillMaxHeight()) {ReceiverScreen(vm,vm.settings) {}}}}
  compose.onNodeWithTag("side_navigation").assertExists()
  compose.onNodeWithTag("supporting_sections").assertExists()
  val before=commands.toList()
  compose.runOnIdle {width=411.dp}
  compose.onNodeWithTag("side_navigation").assertDoesNotExist()
  compose.onNodeWithText("Favorites").assertIsDisplayed()
  compose.runOnIdle {width=1200.dp;vm.settings.displayLayout(DisplayLayout.PHONE)}
  compose.onNodeWithTag("side_navigation").assertDoesNotExist()
  compose.runOnIdle {vm.settings.displayLayout(DisplayLayout.TABLET)}
  compose.onNodeWithTag("side_navigation").assertExists()
  compose.runOnIdle {assertEquals(before,commands)}
 }
 @Test fun resizeCancelsRotaryWithoutFinishingAtNewCoordinates() {
  val vm=vm();var width by mutableStateOf(1200.dp)
  compose.setContent {ReceiverTheme(false) {Box(Modifier.width(width)) {ReceiverScreen(vm,vm.settings) {}}}}
  compose.runOnIdle {assertTrue(vm.beginRotation(0f))}
  val before=commands.toList()
  compose.runOnIdle {width=411.dp}
  compose.runOnIdle {assertFalse(vm.rotaryState.value.active);assertEquals(before,commands)}
 }
 @Test fun sideSettingsBackHomePreserveNavigation() {
  val vm=vm()
  compose.setContent {ReceiverTheme(false) {ReceiverScreen(vm,vm.settings) {}}}
  compose.onNode(hasText("Settings") and hasAnyAncestor(hasTestTag("side_navigation"))).performClick()
  compose.runOnIdle {assertEquals(ReceiverPage.SETTINGS,vm.page.value);vm.back()}
  compose.runOnIdle {assertEquals(ReceiverPage.HOME,vm.page.value)}
 }
 @Test fun presetCountsRemainResponsiveInSupportingPane() {
  var count by mutableIntStateOf(0)
  compose.setContent {ReceiverTheme(false) {
   CompositionLocalProvider(LocalSupportingLayout provides true) {
    Column(Modifier.width(1000.dp).verticalScroll(rememberScrollState())) {
     AdaptiveSections {
      Text("Player",Modifier.testTag("primary"))
      Column(Modifier.testTag("presets")) { Text("Presets"); PresetGrid((1..count).map { PresetPresentation(it,null,"97.4 MHz",false) },true,{}) }
     }
    }
   }
  }}
  for (n in listOf(0,1,6,40)) {
   compose.runOnIdle {count=n}
   val primary=compose.onNodeWithTag("primary").fetchSemanticsNode().boundsInRoot
   val presets=compose.onNodeWithTag("presets").fetchSemanticsNode().boundsInRoot
   assertTrue(presets.left>primary.left)
   if(n>0) compose.onNodeWithText(n.toString()).assertExists()
  }
 }
 @Test fun browserSearchAndScrollSurviveWidthChangeAndRestoration() {
  val state=BrowserState(phase=BrowserPhase.CONTENT,list=MediaList("SERVER","Ready",2,"Music",1,40,
   (1..40).map {MediaItem(it,"Track $it","Item",originPage=1)},aggregated=true))
  var width by mutableStateOf(600.dp);var actions=0
  val restoration=StateRestorationTester(compose)
  restoration.setContent {ReceiverTheme(false) {MediaBrowserContent(state,true,{actions++},{actions++},{actions++},{actions++},{actions++},{actions++},Modifier.width(width).height(600.dp))}}
  compose.onNodeWithContentDescription("Search").performClick()
  compose.onNode(hasSetTextAction()).performTextInput("Track")
  compose.onNodeWithTag("media_menu").performScrollToIndex(20)
  compose.onNodeWithText("Track 21").assertIsDisplayed()
  compose.runOnIdle {width=420.dp}
  compose.onNode(hasSetTextAction()).assertTextContains("Track")
  compose.onNodeWithText("Track 21").assertIsDisplayed()
  restoration.emulateSavedInstanceStateRestore()
  compose.onNode(hasSetTextAction()).assertTextContains("Track")
  compose.onNodeWithText("Track 21").assertIsDisplayed()
  assertEquals(0,actions)
 }
 @Test fun screenAwakeFollowsVisibilityPreferenceAndDisposal() {
  val activity=Robolectric.buildActivity(Activity::class.java).setup().get()
  val owner=object:LifecycleOwner {val registry=LifecycleRegistry(this);override val lifecycle:Lifecycle get()=registry}
  var enabled by mutableStateOf(false);var included by mutableStateOf(true)
  owner.registry.currentState=Lifecycle.State.STARTED
  compose.setContent {CompositionLocalProvider(LocalLifecycleOwner provides owner) {if(included) KeepScreenOn(activity.window,enabled)}}
  fun awake()=activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0
  compose.runOnIdle {assertFalse(awake());enabled=true}
  compose.runOnIdle {assertTrue(awake());owner.registry.currentState=Lifecycle.State.CREATED}
  compose.runOnIdle {assertFalse(awake());owner.registry.currentState=Lifecycle.State.STARTED}
  compose.runOnIdle {assertTrue(awake());included=false}
  compose.runOnIdle {assertFalse(awake())}
 }
}

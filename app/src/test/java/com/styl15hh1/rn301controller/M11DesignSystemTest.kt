package com.styl15hh1.rn301controller

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.settings.*
import com.styl15hh1.rn301controller.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="en-rUS-w411dp-h891dp-mdpi")
class M11DesignSystemTest {
 @get:Rule val compose=createComposeRule()
 @Test fun legacyLightAndSystemSettingsKeepWidgetChoiceAndAllOtherPreferences() {
  for(appearance in Appearance.entries) {
   val store=MemorySettingsStore();val settings=AppSettings(store)
   settings.appearance(appearance);settings.language("pl");settings.quickSources(listOf("CD","TUNER"))
   settings.volumeExpanded(true);settings.sourcesExpanded(true);settings.keepScreenOn(true);settings.displayLayout(DisplayLayout.TABLET)
   val reloaded=AppSettings(store)
   assertEquals(settings.state.value,reloaded.state.value)
   assertEquals(appearance,reloaded.state.value.appearance)
  }
  var requestedDark by mutableStateOf(false)
  var background=Color.Unspecified
  compose.setContent {ReceiverTheme(requestedDark) {background=MaterialTheme.colorScheme.background;Text("Theme")}}
  compose.runOnIdle {assertEquals(Color(0xFF0B1215),background);requestedDark=true}
  compose.runOnIdle {assertEquals(Color(0xFF0B1215),background)}
 }
 @Test fun tunerHeroUsesOnlyRealMetadataAndKeepsMissingValuesClean() {
  var state by mutableStateOf<TunerStatus?>(TunerStatus(availability="Ready"))
  compose.setContent {ReceiverTheme(true) {TunerHeroInformation(state)}}
  compose.onNodeWithText("Tuner").assertExists()
  compose.onNodeWithText("Preset",substring=true).assertDoesNotExist()
  compose.runOnIdle {state=TunerStatus(band="FM",frequency=ReceiverFrequency(9740,2,"MHz"),preset=1,
   availability="Ready",tuned=true,stereo=true,nowPlaying=NowPlaying("TUNER",station="TOK FM"))}
  compose.onNodeWithText("TOK FM").assertIsDisplayed()
  compose.onNodeWithText("97.4 MHz").assertIsDisplayed()
  compose.onNodeWithText("FM · Preset 1 · Tuned · Stereo").assertIsDisplayed()
 }
 @Test fun narrowLargeFontTilesWrapWithoutLosingSelectionOrActions() {
  var selected:String?=null
  compose.setContent {ReceiverTheme(true) {
   val density=LocalDensity.current
   CompositionLocalProvider(LocalDensity provides Density(density.density,2f)) {
    Box(Modifier.width(320.dp)) {SourceTiles(listOf(Source("Very long input label"),Source("CD")),Source("CD"),true,{selected=it})}
   }
  }}
  compose.onNodeWithContentDescription("CD").assertIsSelected().performClick()
  assertEquals("CD",selected)
  val long=compose.onNodeWithContentDescription("Very long input label").fetchSemanticsNode().boundsInRoot
  val cd=compose.onNodeWithContentDescription("CD").fetchSemanticsNode().boundsInRoot
  assertTrue(long.right <= 320f && cd.right <= 320f)
 }
 @Test @Config(qualifiers="pl-rPL-w411dp-h891dp-mdpi") fun localizedDarkSettingsLabelExists() {
  compose.setContent {ReceiverTheme(false) {Text(tr(R.string.widget_appearance))}}
  compose.onNodeWithText("Wygląd widżetu").assertIsDisplayed()
 }
}

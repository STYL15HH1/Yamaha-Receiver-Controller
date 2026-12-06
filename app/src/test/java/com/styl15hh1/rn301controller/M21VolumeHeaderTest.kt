package com.styl15hh1.rn301controller

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.ui.*
import com.styl15hh1.rn301controller.data.model.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="en-rUS-w384dp-h824dp-mdpi")
class M21VolumeHeaderTest {
 @get:Rule val compose=createComposeRule()
 @Test fun muteRemainsConfirmedUntilReceiverStateChanges() {
  var state by mutableStateOf(ReceiverStatus(muted=false))
  var calls=0
  compose.setContent {ReceiverTheme(true) {ExpandableVolume(state,true,{},true,{calls++}) {}}}
  compose.onNodeWithContentDescription("Mute").performClick()
  assertEquals(1,calls)
  compose.onNodeWithContentDescription("Mute").assertExists()
  compose.runOnIdle {state=state.copy(muted=true)}
  compose.onNodeWithContentDescription("Unmute").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Muted"))
 }
 @Test fun unknownAndDisabledMuteCannotSendAction() {
  var state by mutableStateOf(ReceiverStatus())
  var enabled by mutableStateOf(true)
  compose.setContent {ReceiverTheme(true) {ExpandableVolume(state,true,{},enabled,{error("Disabled action")}) {}}}
  compose.onNodeWithContentDescription("Mute unavailable").assertIsNotEnabled()
  compose.runOnIdle {state=state.copy(muted=true);enabled=false}
  compose.onNodeWithContentDescription("Unmute").assertIsNotEnabled()
 }
 @Test fun headingIsCenteredAndPhoneTargetsAre48dp() {
  compose.setContent {ReceiverTheme(true) {Box(Modifier.width(320.dp)) {ExpandableVolume(ReceiverStatus(muted=false),true,{},true,{}) {}}}}
  val mute=compose.onNodeWithContentDescription("Mute").assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(48.dp).fetchSemanticsNode().boundsInRoot
  val collapse=compose.onNodeWithContentDescription("Collapse volume").assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(48.dp).fetchSemanticsNode().boundsInRoot
  val title=compose.onNodeWithText("Volume").fetchSemanticsNode().boundsInRoot
  assertEquals((mute.center.x+collapse.center.x)/2,title.center.x,0.5f)
  assertEquals(mute.center.y,collapse.center.y,0.5f)
 }
}

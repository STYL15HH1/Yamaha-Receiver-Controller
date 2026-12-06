package com.styl15hh1.rn301controller

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.protocol.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.ui.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="en-rUS-w1152dp-h720dp-mdpi")
class M13ControlsTest {
 @get:Rule val compose=createComposeRule()
 private val fake=ServerFake().apply {source="OPTICAL"}
 private fun vm():ReceiverViewModel {
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver")}
  return ReceiverViewModel(repo)
 }

 @Test fun compactVolumePreservesDisabledMutedAndBoundStates() {
  val vm=vm()
  var enabled by mutableStateOf(false)
  var state by mutableStateOf(vm.status.value.copy(muted=true,volume=Volume(0,0,""),volumeRange=VolumeRange(0,100,1,0,"")))
  compose.setContent {ReceiverTheme(true) {CompactVolumeActions(vm,state,enabled)}}
  val before=fake.commands.toList()
  compose.onNodeWithContentDescription("Volume −").assertIsNotEnabled()
  compose.onNodeWithContentDescription("Volume +").assertIsNotEnabled()
  compose.onNodeWithContentDescription("Unmute").assertIsNotEnabled()
  compose.runOnIdle {enabled=true}
  compose.onNodeWithContentDescription("Volume −").assertIsNotEnabled()
  compose.onNodeWithContentDescription("Volume +").assertIsEnabled()
  compose.onNodeWithContentDescription("Unmute").assertIsEnabled()
  compose.runOnIdle {state=state.copy(volume=Volume(100,0,""),muted=null)}
  compose.onNodeWithContentDescription("Volume +").assertIsNotEnabled()
  compose.onNodeWithContentDescription("Volume −").assertIsEnabled()
  compose.onNodeWithContentDescription("Mute").assertIsNotEnabled()
  assertEquals(before,fake.commands)
 }
 @Test fun rotaryAdaptsToNarrowPaneWithoutCommands() {
  val vm=vm();var width by mutableStateOf(320.dp)
  compose.setContent {ReceiverTheme(true) {Box(Modifier.width(width)) {VolumeControls(vm.status.collectAsState().value,true,vm)}}}
  val before=fake.commands.toList()
  val knob=compose.onNode(hasContentDescription("Rotary volume",substring=true))
  knob.assertWidthIsEqualTo(218.dp).assertHeightIsEqualTo(218.dp)
  compose.runOnIdle {width=240.dp}
  knob.assertWidthIsEqualTo(204.dp).assertHeightIsEqualTo(204.dp)
  compose.runOnIdle {width=200.dp}
  knob.assertWidthIsEqualTo(170.dp).assertHeightIsEqualTo(170.dp)
  assertEquals(before,fake.commands)
 }
}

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
class M12InteractionTest {
 @get:Rule val compose=createComposeRule()
 private val fake=ServerFake().apply {source="OPTICAL"}
 private fun vm():ReceiverViewModel {
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver")}
  return ReceiverViewModel(repo)
 }
 @Test fun remainingSourcesPreserveCanonicalInventoryForEveryFavoriteCount() {
  val sources=Source.known
  for(n in 0..4) {
   val favorites=sources.take(n)
   val remaining=homeRemainingSources(sources,favorites)
   assertEquals(sources.map {it.id}.toSet(),(favorites+remaining).map {it.id}.toSet())
   assertTrue(remaining.none {r->favorites.any {it.id==r.id}})
   assertEquals(sources.size,(favorites+remaining).size)
   assertEquals(sources.filter {it !in favorites},remaining)
  }
 }
 @Test fun sourcesStayCollapsedByDefaultAndSurviveResizeWithoutCommands() {
  val vm=vm();var wide by mutableStateOf(false)
  vm.settings.quickSources(listOf("OPTICAL","TUNER"))
  compose.setContent {ReceiverTheme(true) {CompositionLocalProvider(LocalSupportingLayout provides wide) {
   Column(Modifier.width(if(wide) 1000.dp else 411.dp).verticalScroll(rememberScrollState())) {HomeDashboard(vm,vm.settings,true)}
  }}}
  val before=fake.commands.toList()
  compose.onNodeWithContentDescription("Expand sources").performScrollTo().performClick()
  compose.onAllNodesWithContentDescription("Optical").assertCountEquals(1)
  compose.onNodeWithContentDescription("CD").assertExists()
  compose.runOnIdle {wide=true}
  compose.onNodeWithContentDescription("Collapse sources").performScrollTo().performClick()
  compose.onNodeWithContentDescription("CD").assertDoesNotExist()
  compose.runOnIdle {vm.settings.quickSources(emptyList())}
  compose.onNodeWithContentDescription("Expand sources").performClick()
  compose.onNodeWithContentDescription("Optical").assertExists()
  compose.runOnIdle {assertEquals(before,fake.commands)}
 }
 @Test fun phoneSettingsAccordionOnlyOpensOneCategoryAndDoesNotSendCommands() {
  val vm=vm()
  compose.setContent {ReceiverTheme(true) {Column(Modifier.width(411.dp).verticalScroll(rememberScrollState())) {SettingsScreen(vm,vm.settings) {}}}}
  val before=fake.commands.toList()
  SettingsCategory.entries.forEach {compose.onNodeWithTag("settings_detail_${it.name}").assertDoesNotExist()}
  compose.onNodeWithTag("settings_category_GENERAL").performClick()
  compose.onNodeWithTag("settings_detail_GENERAL").assertExists()
  compose.onNodeWithTag("settings_category_RECEIVER").performClick()
  compose.onNodeWithTag("settings_detail_GENERAL").assertDoesNotExist()
  compose.onNodeWithTag("settings_detail_RECEIVER").assertExists()
  compose.onNodeWithTag("settings_category_RECEIVER").performClick()
  compose.onNodeWithTag("settings_detail_RECEIVER").assertDoesNotExist()
  assertEquals(before,fake.commands)
 }
 @Test fun tabletSettingsListDetailRetainsSelectedCategoryAcrossCompactFallback() {
  val vm=vm();var wide by mutableStateOf(true)
  compose.setContent {ReceiverTheme(true) {CompositionLocalProvider(LocalSupportingLayout provides wide) {
   Column(Modifier.verticalScroll(rememberScrollState())) {SettingsScreen(vm,vm.settings) {}}
  }}}
  val before=fake.commands.toList()
  compose.onNodeWithTag("settings_category_DISPLAY").performClick().assertIsSelected()
  compose.onNodeWithTag("settings_detail_DISPLAY").assertExists()
  compose.runOnIdle {wide=false}
  compose.onNodeWithTag("settings_detail_DISPLAY").assertExists()
  compose.runOnIdle {wide=true}
  compose.onNodeWithTag("settings_category_DISPLAY").assertIsSelected()
  assertEquals(before,fake.commands)
 }
 @Test fun favoritesAndSourcesHeadingsHaveIdenticalCenteredTypography() {
  compose.setContent {ReceiverTheme(true) {Column(Modifier.width(411.dp)) {
   HomeSectionHeading("Favorites")
   HomeSectionHeading("Sources",false,"Expand sources") {}
  }}}
  fun layout(text:String):TextLayoutResult {
   val results=mutableListOf<TextLayoutResult>()
   compose.onNodeWithText(text,useUnmergedTree=true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {it(results)}
   return results.single()
  }
  val a=layout("Favorites").layoutInput.style;val b=layout("Sources").layoutInput.style
  assertEquals(a.fontSize,b.fontSize);assertEquals(a.fontWeight,b.fontWeight);assertEquals(a.color,b.color)
  assertEquals(TextAlign.Center,a.textAlign);assertEquals(TextAlign.Center,b.textAlign)
 }
 @Test fun compactVolumeUsesNativeValueAndExistingActions() {
  val vm=vm()
  compose.setContent {ReceiverTheme(true) {CompactVolumeActions(vm,vm.status.collectAsState().value,true)}}
  compose.onNodeWithText("25").assertIsDisplayed()
  compose.onNodeWithText("native",substring=true).assertDoesNotExist()
  compose.onNodeWithContentDescription("Volume +").performClick()
  compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
  assertTrue(fake.commands.any {it is YamahaCommand.SetVolume})
  compose.onNodeWithContentDescription("Mute").performClick()
  compose.waitUntil(5000) {org.robolectric.shadows.ShadowLooper.idleMainLooper();!vm.busy.value}
  assertTrue(fake.commands.contains(YamahaCommand.Mute(true)))
 }
}

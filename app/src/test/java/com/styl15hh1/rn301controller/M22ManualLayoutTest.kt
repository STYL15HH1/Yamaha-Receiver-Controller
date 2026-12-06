package com.styl15hh1.rn301controller

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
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
class M22ManualLayoutTest {
 @get:Rule val compose=createComposeRule()
 private fun verify(wide:Boolean, width:Dp, scale:Float=1f) {
  val fake=ServerFake().apply {source="TUNER"}
  val transport=object:YamahaTransport by fake {override suspend fun command(ip:String,command:YamahaCommand)=when(command) {
   YamahaCommand.TunerConfig -> javaClass.classLoader!!.getResource("rn301-tuner-config.xml")!!.readText()
   YamahaCommand.TunerInfo -> javaClass.classLoader!!.getResource("rn301-tuner-not-ready.xml")!!.readText().replace("Not Ready","Ready")
   else -> fake.command(ip,command)
  }}
  val repo=YamahaRepository(transport,object:AddressStore {override suspend fun read()="receiver";override suspend fun write(address:String)=Unit},io=Dispatchers.Unconfined)
  runBlocking {repo.connect("receiver");repo.showTuner(true);repo.refresh()}
  val vm=ReceiverViewModel(repo);var input by mutableStateOf("97.40")
  compose.setContent {ReceiverTheme(true) {
   val tuner by repo.tuner.collectAsState()
   CompositionLocalProvider(LocalSupportingLayout provides wide,LocalDensity provides Density(1f,scale)) {
    Box(Modifier.width(width)) {ManualTunerControls(tuner,true,vm,input,{input=it})}
   }
  }}
  val context=ApplicationProvider.getApplicationContext<android.content.Context>()
  val step=repo.tuner.value.currentRange!!.stepDisplay
  val pairs=listOf(listOf(context.getString(R.string.step_down,step),context.getString(R.string.step_up,step)),
   listOf(context.getString(R.string.seek_down),context.getString(R.string.seek_up)))
  for(pair in pairs) {
   val a=compose.onNodeWithText(pair[0]).fetchSemanticsNode().boundsInRoot
   val b=compose.onNodeWithText(pair[1]).fetchSemanticsNode().boundsInRoot
   assertEquals(a.width,b.width,0.5f)
   if(scale==1f && width>=320.dp) {
    assertEquals(a.center.y,b.center.y,0.5f);assertEquals(12f,b.left-a.right,0.5f)
    for(label in pair) {
     val result=mutableListOf<TextLayoutResult>()
     compose.onNodeWithText(label,useUnmergedTree=true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {it(result)}
     assertEquals(label,1,result.single().lineCount)
    }
   } else {assertEquals(a.center.x,b.center.x,0.5f);assertTrue(b.top>=a.bottom)}
   assertTrue(a.height>=48f);assertTrue(b.height>=48f)
  }
  val field=compose.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
  val tune=compose.onNodeWithText(context.getString(R.string.tune_frequency)).fetchSemanticsNode().boundsInRoot
  if(wide && scale==1f) assertEquals(field.center.y,tune.center.y,0.5f)
  else assertTrue(tune.top>=field.bottom)
 }
 @Test fun englishPhonePairs()=verify(false,352.dp)
 @Test fun englishTabletPairs()=verify(true,502.dp)
 @Test @Config(qualifiers="pl-rPL-w1152dp-h720dp-mdpi") fun polishPhonePairs()=verify(false,352.dp)
 @Test @Config(qualifiers="pl-rPL-w1152dp-h720dp-mdpi") fun polishTabletPairs()=verify(true,502.dp)
 @Test fun narrowFallback()=verify(false,240.dp)
 @Test fun fontFallback()=verify(true,502.dp,2f)
}

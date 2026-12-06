package com.styl15hh1.rn301controller

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.network.*
import com.styl15hh1.rn301controller.data.protocol.*
import com.styl15hh1.rn301controller.data.repository.*
import com.styl15hh1.rn301controller.ui.*
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Phase A only. Deterministic fictional display state, inert actions, no production route. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35], qualifiers="en-rUS-w1280dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class M11VisualPreviewTest {
 @get:Rule val compose=createComposeRule()
 private fun render(name:String, dark:Boolean=false, page:String="Home", source:String="TUNER", portrait:Boolean=false) {
  compose.setContent { ReceiverTheme(dark) { Proposal(page,source,portrait) } }
  save(name)
 }
 private fun save(name:String) {
  compose.waitForIdle()
  val dir=File("../.work/previews/v1.3.0/M1.1").apply {mkdirs()}
  File(dir,"$name.png").outputStream().use {compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)}
 }
 @Test fun homeTunerLight()=render("01-home-tuner-light")
 @Test fun homeTunerDark()=render("02-home-tuner-dark",true)
 @Test fun homeSpotifyLight()=render("03-home-spotify-light",source="Spotify")
 @Test fun homeSpotifyDark()=render("04-home-spotify-dark",true,source="Spotify")
 @Test fun homeOpticalLight()=render("05-home-optical-light",source="OPTICAL")
 @Test fun homeOpticalDark()=render("06-home-optical-dark",true,source="OPTICAL")
 @Test fun tunerElevenLight()=render("07-tuner-11-light",page="Tuner")
 @Test fun tunerElevenDark()=render("08-tuner-11-dark",true,page="Tuner")
 @Test fun settingsLight()=render("09-settings-light",page="Settings")
 @Test fun settingsDark()=render("10-settings-dark",true,page="Settings")
 @Test @Config(qualifiers="en-rUS-w800dp-h1280dp-mdpi")
 fun portrait()=render("11-tablet-portrait",source="Spotify",portrait=true)
 @Test fun browser()=render("12-server-browser",page="Browser",source="SERVER")
 @Test fun player()=render("13-now-playing",page="Now Playing",source="Spotify")
 @Test @Config(qualifiers="en-rUS-w411dp-h891dp-mdpi")
 fun phoneBaseline() {
  val fake=object:YamahaTransport {
   override suspend fun resolve(address:ReceiverAddress)="192.168.1.55"
   override suspend fun description(ip:String)="""<Unit_Description Unit_Name="R-N301"/>"""
   override suspend fun command(ip:String,command:YamahaCommand)=when(command) {
    YamahaCommand.Config->configXml
    YamahaCommand.Status->statusXml(value=40,source="Spotify")
    YamahaCommand.SpotifyInfo->"""<YAMAHA_AV rsp="GET" RC="0"><Spotify><Play_Info><Playback_Info>Play</Playback_Info><Meta_Info><Artist>Dire Straits</Artist><Track>Money for Nothing</Track><Album>Brothers in Arms</Album></Meta_Info></Play_Info></Spotify></YAMAHA_AV>"""
    else->"""<YAMAHA_AV rsp="GET" RC="0"/>"""
   }
  }
  val repo=YamahaRepository(fake,object:AddressStore {override suspend fun read()="";override suspend fun write(address:String)=Unit})
  runBlocking {repo.connect("receiver");repo.showPlayer(true);repo.refresh()}
  compose.setContent {ReceiverTheme(false) {Column {
   PreviewLabel()
   Box(Modifier.weight(1f)) {val vm=remember {ReceiverViewModel(repo)};ReceiverScreen(vm,vm.settings) {}}
  }}}
  save("14-phone-existing-baseline")
 }
}

@Composable private fun PreviewLabel() {
 Surface(color=MaterialTheme.colorScheme.primaryContainer) {
  Text("Design preview · Sample data · Not connected",Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=6.dp),fontSize=12.sp,color=MaterialTheme.colorScheme.onPrimaryContainer)
 }
}
@Composable private fun Proposal(page:String,source:String,portrait:Boolean) {
 Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {Column {
  PreviewLabel()
  Row(Modifier.weight(1f)) {
   NavigationRail(Modifier.width(96.dp).fillMaxHeight(),containerColor=MaterialTheme.colorScheme.surfaceContainerLow) {
    Spacer(Modifier.height(24.dp))
    val labels=listOf(R.string.app_home,R.string.tuner,R.string.now_playing,R.string.settings)
    val icons=listOf(R.drawable.ic_home,R.drawable.ic_radio,R.drawable.ic_music,R.drawable.ic_settings)
    listOf("Home","Tuner","Now Playing","Settings").forEachIndexed { index,item ->
     NavigationRailItem(selected=page==item || page=="Browser" && item=="Now Playing",onClick={},
      icon={Icon(painterResource(icons[index]),null)},label={Text(tr(labels[index]),fontSize=12.sp)},modifier=Modifier.padding(vertical=8.dp))
    }
   }
   Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal=28.dp)) {
    Row(Modifier.fillMaxWidth().height(80.dp),verticalAlignment=Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {Text("R-N301",style=MaterialTheme.typography.titleLarge);Text(tr(R.string.connected),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.primary)}
     IconButton(onClick={}) {Icon(painterResource(R.drawable.ic_refresh),tr(R.string.refresh))}
     FilledTonalButton(onClick={}) {Icon(painterResource(R.drawable.ic_power),null);Spacer(Modifier.width(8.dp));Text(tr(R.string.standby))}
    }
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(20.dp)) {
     when(page) {
      "Settings" -> SettingsProposal()
      "Tuner" -> TunerProposal()
      "Browser" -> BrowserProposal()
      "Now Playing" -> {Row(horizontalArrangement=Arrangement.spacedBy(20.dp)) {
       ActivePanel(source,Modifier.weight(1f).height(380.dp));VolumePanel(Modifier.width(280.dp).height(380.dp))
      }}
      else -> {
       Row(horizontalArrangement=Arrangement.spacedBy(20.dp)) {
        ActivePanel(source,Modifier.weight(1f).height(if(portrait) 320.dp else 280.dp))
        VolumePanel(Modifier.width(if(portrait) 224.dp else 280.dp).height(if(portrait) 320.dp else 280.dp))
       }
       SourceGrid(tr(R.string.favorites),listOf("OPTICAL","TUNER","Spotify","NET RADIO"),source,if(portrait) 2 else 4)
       SourceGrid(tr(R.string.sources),listOf("CD","COAXIAL","LINE1","LINE2","LINE3","SERVER","AirPlay"),source,if(portrait) 3 else 7)
      }
     }
     Spacer(Modifier.height(4.dp))
    }
   }
  }
 }}
}
@Composable private fun Panel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit) {
 Surface(modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surfaceContainer) {
  Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)
 }
}
@Composable private fun ActivePanel(source:String,modifier:Modifier=Modifier,showTunerLink:Boolean=true) {
 Panel(modifier) {
  if(source !in listOf("TUNER","Spotify","SERVER")) {
   Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(24.dp)) {
    Icon(painterResource(sourceDrawable(source)),null,Modifier.size(72.dp),tint=MaterialTheme.colorScheme.primary)
    Column {Text(Source(source).localized(),fontSize=44.sp,fontWeight=FontWeight.SemiBold);Text(tr(R.string.ui_selected),style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.primary)}
   }
   return@Panel
  }
  Row(verticalAlignment=Alignment.CenterVertically) {
   if(source=="Spotify") Image(painterResource(R.drawable.spotify_wordmark),"Spotify",Modifier.width(92.dp).height(28.dp),colorFilter=androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.primary))
   else {Icon(painterResource(sourceDrawable(source)),null,Modifier.size(28.dp),tint=MaterialTheme.colorScheme.primary);Spacer(Modifier.width(12.dp));Text(Source(source).localized(),style=MaterialTheme.typography.titleMedium)}
  }
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.Center) {
   Text(when(source){"TUNER"->"TOK FM";"Spotify","SERVER"->"Money for Nothing";else->Source(source).localized()},
    fontSize=if(source=="TUNER") 46.sp else 32.sp,fontWeight=FontWeight.SemiBold,lineHeight=40.sp)
   Spacer(Modifier.height(8.dp))
   Text(when(source){"TUNER"->"97.4 MHz";"Spotify","SERVER"->"Dire Straits";else->""},style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
   if(source in listOf("Spotify","SERVER")) Text("Brothers in Arms",style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }
  if(source=="TUNER") Row(verticalAlignment=Alignment.CenterVertically) {
   Text("FM · Preset 1 · Stereo",Modifier.weight(1f),color=MaterialTheme.colorScheme.primary)
   if(showTunerLink) TextButton(onClick={}) {Text(tr(R.string.tuner));Icon(painterResource(R.drawable.ic_chevron_right),null)}
  }
  if(source in listOf("Spotify","SERVER")) Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically) {
   FilledTonalIconButton(onClick={},modifier=Modifier.size(48.dp)) {Icon(painterResource(R.drawable.ic_previous),tr(R.string.previous_track))}
   FilledIconButton(onClick={},modifier=Modifier.size(56.dp)) {Icon(painterResource(R.drawable.ic_pause),tr(R.string.pause))}
   FilledTonalIconButton(onClick={},modifier=Modifier.size(48.dp)) {Icon(painterResource(R.drawable.ic_next),tr(R.string.next_track))}
  }
 }
}
@Composable private fun VolumePanel(modifier:Modifier=Modifier) {
 Panel(modifier) {
  Text(tr(R.string.volume),style=MaterialTheme.typography.titleMedium)
  Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
   Box(Modifier.size(164.dp)) {RotaryVolumeControl(RotaryVolumeState(40),true,{false},{0},{},{},{},showValue=true)}
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically) {
   OutlinedIconButton(onClick={},modifier=Modifier.size(48.dp)) {Text("−",fontSize=24.sp)}
   TextButton(onClick={}) {Text(tr(R.string.mute))}
   OutlinedIconButton(onClick={},modifier=Modifier.size(48.dp)) {Text("+",fontSize=24.sp)}
  }
 }
}
@Composable private fun SourceGrid(title:String,ids:List<String>,selected:String,columns:Int) {
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text(title,style=MaterialTheme.typography.titleMedium)
  ids.chunked(columns).forEach {row-> Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
   row.forEach {id->
    Surface(Modifier.weight(1f).height(88.dp),shape=MaterialTheme.shapes.small,
     color=if(id==selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
     border=if(id==selected) BorderStroke(1.dp,MaterialTheme.colorScheme.primary) else null) {
     Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp,Alignment.CenterVertically)) {
      if(id=="Spotify") Image(painterResource(R.drawable.spotify_wordmark),"Spotify",Modifier.width(86.dp).height(24.dp),colorFilter=androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.primary))
      else {Icon(painterResource(sourceDrawable(id)),null,Modifier.size(26.dp),tint=MaterialTheme.colorScheme.primary);Text(Source(id).localized(),style=MaterialTheme.typography.labelLarge)}
     }
    }
   }
   repeat(columns-row.size) {Spacer(Modifier.weight(1f))}
  }}
 }
}
@Composable private fun TunerProposal() {
 Row(horizontalArrangement=Arrangement.spacedBy(24.dp)) {
  Column(Modifier.weight(0.9f),verticalArrangement=Arrangement.spacedBy(16.dp)) {
   ActivePanel("TUNER",Modifier.fillMaxWidth().height(236.dp),showTunerLink=false)
   Text("TOK + Muzyka bez reklam w aplikacji",style=MaterialTheme.typography.bodyLarge)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {listOf("FM","AM","Auto","Mono").forEach {FilterChip(selected=it in listOf("FM","Auto"),onClick={},label={Text(it)})}}
   Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
    FilledTonalButton(onClick={}) {Icon(painterResource(R.drawable.ic_previous),null);Text(tr(R.string.previous))}
    FilledTonalButton(onClick={}) {Text(tr(R.string.next));Icon(painterResource(R.drawable.ic_next),null)}
   }
   HorizontalDivider()
   Text(tr(R.string.manual_tuning),style=MaterialTheme.typography.titleMedium)
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
    OutlinedTextField("97.40",{},Modifier.weight(1f),singleLine=true,suffix={Text("MHz")})
    FilledTonalIconButton(onClick={},modifier=Modifier.size(48.dp)) {Icon(painterResource(R.drawable.ic_fast_rewind),null)}
    FilledTonalIconButton(onClick={},modifier=Modifier.size(48.dp)) {Icon(painterResource(R.drawable.ic_fast_forward),null)}
   }
   Row(verticalAlignment=Alignment.CenterVertically) {Text(tr(R.string.volume),Modifier.weight(1f));Text("40",style=MaterialTheme.typography.titleLarge);TextButton(onClick={}) {Text("−")};TextButton(onClick={}) {Text("+")};TextButton(onClick={}) {Text(tr(R.string.mute))}}
  }
  Column(Modifier.weight(1.1f),verticalArrangement=Arrangement.spacedBy(12.dp)) {
   Row(verticalAlignment=Alignment.CenterVertically) {Text(tr(R.string.presets),Modifier.weight(1f),style=MaterialTheme.typography.titleLarge);IconButton(onClick={}) {Icon(painterResource(R.drawable.ic_refresh),tr(R.string.refresh))}}
   val frequencies=listOf("97.40","99.10","101.00","88.40","90.00","92.50","93.20","94.80","96.00","102.30","106.70")
   frequencies.withIndex().chunked(3).forEach {row-> Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
    row.forEach {(index,freq)-> Surface(Modifier.weight(1f).height(104.dp),shape=MaterialTheme.shapes.small,
     color=if(index==0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
     border=if(index==0) BorderStroke(1.dp,MaterialTheme.colorScheme.primary) else null) {
      Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.SpaceBetween) {Text("${index+1}",style=MaterialTheme.typography.titleLarge);Text("$freq MHz",style=MaterialTheme.typography.bodyMedium)}
    }}
    repeat(3-row.size) {Spacer(Modifier.weight(1f))}
   }
  }
 }
}
}
@Composable private fun SettingsProposal() {
 Row(horizontalArrangement=Arrangement.spacedBy(24.dp)) {
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(20.dp)) {
   Panel {Text(tr(R.string.general),style=MaterialTheme.typography.titleLarge);Setting(tr(R.string.language),"English");Setting(tr(R.string.appearance),"System");Setting(tr(R.string.favorites),"4")}
   Panel {Text(tr(R.string.display_layout),style=MaterialTheme.typography.titleLarge)
    listOf(R.string.layout_automatic,R.string.layout_phone,R.string.layout_tablet).forEach {Row(verticalAlignment=Alignment.CenterVertically) {RadioButton(it==R.string.layout_automatic,{});Text(tr(it))}}
    HorizontalDivider();Row(verticalAlignment=Alignment.CenterVertically) {Text(tr(R.string.keep_screen_on),Modifier.weight(1f));Switch(false,{})}
   }
  }
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(20.dp)) {
   Panel {Text(tr(R.string.receiver),style=MaterialTheme.typography.titleLarge);Setting("R-N301",tr(R.string.connected));Setting(tr(R.string.report_title),"");Setting(tr(R.string.connect_receiver),"")}
   Panel {Text(tr(R.string.application),style=MaterialTheme.typography.titleLarge);Setting(tr(R.string.about),"1.2.0")}
  }
 }
}
@Composable private fun Setting(title:String,value:String) {
 Row(Modifier.fillMaxWidth().heightIn(min=56.dp),verticalAlignment=Alignment.CenterVertically) {Text(title,Modifier.weight(1f),style=MaterialTheme.typography.bodyLarge);Text(value,color=MaterialTheme.colorScheme.onSurfaceVariant);Spacer(Modifier.width(12.dp));Icon(painterResource(R.drawable.ic_chevron_right),null)}
}
@Composable private fun BrowserProposal() {
 Row(horizontalArrangement=Arrangement.spacedBy(24.dp)) {
  Column(Modifier.weight(1.2f),verticalArrangement=Arrangement.spacedBy(12.dp)) {
   Row(verticalAlignment=Alignment.CenterVertically) {IconButton(onClick={}) {Icon(painterResource(R.drawable.ic_back),tr(R.string.back))};Text("Server / Music",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge);IconButton(onClick={}) {Icon(painterResource(R.drawable.ic_catalogue_root),null)}}
   OutlinedTextField("",{},Modifier.fillMaxWidth(),placeholder={Text(tr(R.string.search))},leadingIcon={Icon(painterResource(R.drawable.ic_search),null)})
   listOf("Brothers in Arms","Communiqué","Love over Gold","Making Movies","On Every Street").forEach {name->Surface(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.small,color=MaterialTheme.colorScheme.surfaceContainerLow) {Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {Icon(painterResource(R.drawable.ic_folder),null);Spacer(Modifier.width(16.dp));Text(name,Modifier.weight(1f));Icon(painterResource(R.drawable.ic_chevron_right),null)}}}
  }
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(16.dp)) {ActivePanel("SERVER",Modifier.height(340.dp));Text(tr(R.string.now_playing),style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)}
 }
}

package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.player.PlayerSources
import kotlin.math.sin

/** Decorative static artwork, not audio analysis or a signal-strength display. */
@Composable
internal fun EmeraldWave(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        repeat(13) { line ->
            val path = Path()
            for (step in 0..100) {
                val x = step / 100f
                val y = .52f + sin(x * 7.5f + line * .055f) * (.10f + line * .012f)
                if (step == 0) path.moveTo(x * size.width, y * size.height)
                else path.lineTo(x * size.width, y * size.height)
            }
            drawPath(path, Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(alpha = .04f + line * .009f))), style = Stroke(1.dp.toPx()))
        }
    }
}

@Composable
internal fun ActiveSourceCard(vm: ReceiverViewModel, enabled: Boolean, modifier: Modifier = Modifier, showNavigation: Boolean = true) {
    val receiver by vm.status.collectAsStateWithLifecycle()
    val tuner by vm.tuner.collectAsStateWithLifecycle()
    val names by vm.settings.presetNames.state.collectAsStateWithLifecycle()
    val labelReceiver by vm.labelReceiver.collectAsStateWithLifecycle()
    val player by vm.player.collectAsStateWithLifecycle()
    val wide = LocalSupportingLayout.current
    val source = receiver.currentSource
    val id = source?.id.orEmpty()
    val media = PlayerSources.supported(id)
    val playing = player.nowPlaying?.takeIf { it.source == id }
    val canOpen = showNavigation && (id == "TUNER" || media)
    val open = { if (id == "TUNER") vm.openTuner() else if (media) vm.openPlayer() }
    val openLabel = tr(if (id == "TUNER") R.string.tuner else R.string.open_player)
    HiFiCard(modifier.testTag("active_source_card")) {
        Box(Modifier.fillMaxWidth()) {
            EmeraldWave(Modifier.matchParentSize().padding(start = 90.dp))
            Column(Modifier.fillMaxWidth().heightIn(min = if (LocalSupportingLayout.current) 236.dp else 196.dp)
                .padding(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (id == "Spotify") Image(painterResource(R.drawable.spotify_wordmark), source?.localized(),
                        Modifier.width(if(wide) 108.dp else 84.dp).height(if(wide) 36.dp else 28.dp).testTag("spotify_now_playing_artwork"),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary))
                    else {
                        Icon(painterResource(sourceDrawable(id)), null, Modifier.size(if(wide) 36.dp else 28.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(source?.localized() ?: tr(R.string.sources), style = MaterialTheme.typography.titleMedium,
                            fontSize=if(wide && !media && id!="TUNER") 32.sp else if(wide) 22.sp else if(!media && id!="TUNER") 22.sp else 16.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    if (canOpen) IconButton(onClick = open, modifier = Modifier.size(48.dp)) {
                        Icon(painterResource(R.drawable.ic_chevron_right), openLabel, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                if (id == "TUNER") TunerHeroInformation(tuner.status, compact = true, customName=names.activeName(labelReceiver,tuner))
                else {
                    val presentation = PlayerPresentation.from(playing)
                    presentation.primary?.let { Text(it,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize=if(wide) 32.sp else 22.sp,lineHeight=if(wide) 38.sp else 26.sp), maxLines = if (showNavigation) 1 else 2, overflow = TextOverflow.Ellipsis) }
                    presentation.secondary.forEach { Text(it, style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize=if(it==presentation.album) {if(wide) 18.sp else 14.sp} else {if(wide) 22.sp else 16.sp},
                        lineHeight=if(it==presentation.album) {if(wide) 24.sp else 20.sp} else {if(wide) 28.sp else 22.sp}),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = if (showNavigation) 1 else 2, overflow = TextOverflow.Ellipsis) }
                    if (media) Text(playbackLabel(playing), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    else if (source != null) Text(tr(R.string.ui_selected), color = MaterialTheme.colorScheme.primary)
                }
                if (receiver.powerState != PowerState.ON || receiver.stale) Text(tr(
                    if (receiver.stale) R.string.receiver_unavailable else R.string.standby), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (media) {
                    player.error?.let { ErrorMessage(it.localized()) }
                    PlayerControls(playing, enabled && player.error == null, vm::playerAction, compact = true)
                }
            }
        }
    }
}

@Composable
internal fun TunerHeroInformation(info: TunerStatus?, compact: Boolean = false, customName: String? = null) {
    val station = customName ?: info?.nowPlaying?.station?.trim()?.takeIf { it.isNotEmpty() }
    val frequency = info?.frequency?.display
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(station ?: frequency ?: tr(R.string.tuner), style = MaterialTheme.typography.titleLarge.copy(fontSize=if(LocalSupportingLayout.current) 32.sp else 22.sp,
                lineHeight=if(LocalSupportingLayout.current) 38.sp else 26.sp),
            maxLines = if (compact) 1 else 2, overflow = TextOverflow.Ellipsis)
        if (station != null && frequency != null && tunerMetadataKey(station) != tunerMetadataKey(frequency))
            Text(frequency, style = MaterialTheme.typography.titleMedium.copy(fontSize=if(LocalSupportingLayout.current) 22.sp else 16.sp,
                lineHeight=if(LocalSupportingLayout.current) 28.sp else 22.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        info?.nowPlaying?.title?.trim()?.takeIf { it.isNotEmpty() && it != station && it != frequency }?.let {
            Text(it, maxLines = if (compact) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val details = listOfNotNull(info?.band, info?.preset?.let { tr(R.string.preset_number, it) }, tunerSignal(info))
        if (details.isNotEmpty()) Text(details.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        when {
            info == null -> Text(tr(R.string.waiting_tuner))
            info.availability != "Ready" -> Text(tr(R.string.tuner_not_ready))
            info.tuningState != null -> Text(tr(R.string.seeking))
        }
    }
}

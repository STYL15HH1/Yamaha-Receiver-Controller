package com.styl15hh1.rn301controller.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.*
import com.styl15hh1.rn301controller.data.player.PlayerSources
import com.styl15hh1.rn301controller.data.settings.AppSettings
import com.styl15hh1.rn301controller.data.settings.QuickSources
import com.styl15hh1.rn301controller.data.discovery.DiscoveryPhase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiverScreen(vm: ReceiverViewModel, settings: AppSettings, selectLanguage: (String) -> Unit) {
    val state by vm.status.collectAsStateWithLifecycle()
    val preferences by settings.state.collectAsStateWithLifecycle()
    val browser by vm.browser.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val page by vm.page.collectAsStateWithLifecycle()
    val scan by vm.discoveryState.collectAsStateWithLifecycle()
    val rotary by vm.rotaryState.collectAsStateWithLifecycle()
    val powered = ControlPolicy.powered(state, busy)
    BackHandler(page != ReceiverPage.HOME) { if (!busy) vm.back() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
    val supporting = AdaptiveLayoutPolicy.supporting(maxWidth.value, maxHeight.value, LocalDensity.current.fontScale, preferences.displayLayout)
    // Cancel a captured gesture when its coordinate space changes, never finish it at a new position.
    DisposableEffect(maxWidth, maxHeight) { onDispose { vm.cancelRotation() } }
    CompositionLocalProvider(LocalSupportingLayout provides supporting) {
    Scaffold(topBar = {
        ReceiverHeader(state, busy || rotary.active, vm::reconnect, vm::power, vm::settings,
            home = if (!supporting && page != ReceiverPage.HOME) vm::home else null, showSettings = !supporting)
    }) { padding ->
        Row(Modifier.fillMaxSize().padding(padding).imePadding()) {
        if (supporting) ReceiverNavigationRail(page, !busy && !rotary.active, vm)
        Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (page != ReceiverPage.HOME && page != ReceiverPage.BROWSER) Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = vm::back, enabled = !busy) {
                    Icon(painterResource(R.drawable.ic_back), tr(R.string.back))
                }
                Text(when(page) {
                    ReceiverPage.COMPATIBILITY -> tr(R.string.report_title)
                    ReceiverPage.SETTINGS -> tr(R.string.settings)
                    ReceiverPage.ABOUT -> tr(R.string.about)
                    ReceiverPage.TUNER -> tr(R.string.tuner)
                    ReceiverPage.PLAYER -> tr(R.string.now_playing)
                    ReceiverPage.BROWSER -> Source(browser.source).localized()
                    ReceiverPage.CONNECTION -> tr(R.string.receiver)
                    ReceiverPage.HOME -> ""
                }, style = MaterialTheme.typography.titleLarge)
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(it.localized(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = vm::dismissError) { Text(tr(R.string.dismiss)) }
                }
            }
            if (page == ReceiverPage.BROWSER) {
                Row(Modifier.weight(1f).widthIn(max = 1280.dp).fillMaxWidth()) {
                    MediaBrowserScreen(vm, powered && state.currentSource?.id == browser.source, Modifier.weight(if (supporting) 1.6f else 1f))
                    if (supporting) Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        CompositionLocalProvider(LocalSupportingLayout provides false) { PlayerScreen(vm, powered) }
                    }
                }
            } else {
                Column(Modifier.widthIn(max = if (supporting && page in setOf(ReceiverPage.HOME, ReceiverPage.TUNER, ReceiverPage.PLAYER, ReceiverPage.SETTINGS)) 1280.dp else 720.dp).fillMaxWidth().weight(1f)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when(page) {
                        ReceiverPage.CONNECTION -> ConnectionControls(vm)
                        ReceiverPage.COMPATIBILITY -> CompatibilityScreen(vm)
                        ReceiverPage.SETTINGS -> SettingsScreen(vm, settings, selectLanguage)
                        ReceiverPage.ABOUT -> { AboutSection(); ReceiverInformation(state) }
                        ReceiverPage.TUNER -> TunerScreen(vm, powered && state.currentSource?.id == "TUNER")
                        ReceiverPage.PLAYER -> PlayerScreen(vm, powered)
                        ReceiverPage.BROWSER -> Unit
                        ReceiverPage.HOME -> {
                            if (state.connectionState != ConnectionState.CONNECTED) {
                                if (scan.phase == DiscoveryPhase.SEARCHING) Text(tr(R.string.searching))
                                if (scan.phase == DiscoveryPhase.FOUND) Text(tr(R.string.receivers_found, scan.receivers.size))
                                TextButton(onClick = vm::reconnect) { Text(tr(R.string.connect_receiver)) }
                            }
                            HomeDashboard(vm, settings, powered)
                        }
                    }
                    if (page == ReceiverPage.SETTINGS || page == ReceiverPage.ABOUT) Text(tr(R.string.direct_connection), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
}
}
}
@Composable
internal fun Section(title: String, centered: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    HiFiCard {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}
@Composable internal fun ErrorMessage(message: String) {
    Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}

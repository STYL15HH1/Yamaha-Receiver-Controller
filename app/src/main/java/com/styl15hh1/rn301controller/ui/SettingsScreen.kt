package com.styl15hh1.rn301controller.ui

import android.content.Intent
import android.content.ActivityNotFoundException
import androidx.core.net.toUri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.styl15hh1.rn301controller.BuildConfig
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.settings.*

@Composable
fun SettingsScreen(vm: ReceiverViewModel, settings: AppSettings, selectLanguage: (String) -> Unit) {
    val preferences by settings.state.collectAsState()
    val receiver by vm.status.collectAsState()
    var languages by rememberSaveable { mutableStateOf(false) }
    var themes by rememberSaveable { mutableStateOf(false) }
    var quick by rememberSaveable { mutableStateOf(false) }

    val screenAwakeLabel = tr(R.string.keep_screen_on)
    var layouts by rememberSaveable { mutableStateOf(false) }
    val holder = rememberSaveableStateHolder()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val wide = LocalSupportingLayout.current
    val active = selected?.let { SettingsCategory.valueOf(it) } ?: if (wide) SettingsCategory.GENERAL else null
    val detail: @Composable (SettingsCategory) -> Unit = { category ->
        holder.SaveableStateProvider(category.name) {
        Column(Modifier.fillMaxWidth().padding(12.dp).testTag("settings_detail_${category.name}"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when(category) {
                SettingsCategory.GENERAL -> SettingsRow(tr(R.string.language), languageName(preferences.language), R.drawable.ic_language) { languages = true }
                SettingsCategory.FAVORITES -> {
                    SettingsRow(tr(R.string.quick_sources), tr(R.string.favorites_count, QuickSources.ids(preferences,receiver.sources).size,QuickSources.MAX), R.drawable.ic_star) { quick = true }
                    Text(tr(R.string.quick_sources_hint, QuickSources.MAX), style = MaterialTheme.typography.bodySmall)
                }
                SettingsCategory.DISPLAY -> {
                    SettingsRow(tr(R.string.display_layout), tr(layoutLabel(preferences.displayLayout)), R.drawable.ic_display) { layouts = true }
                    Text(tr(R.string.dark_theme), style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_display),null,Modifier.padding(end=12.dp))
                        Text(tr(R.string.keep_screen_on), Modifier.weight(1f))
                        Switch(checked = preferences.keepScreenOn, onCheckedChange = settings::keepScreenOn,
                            modifier = Modifier.semantics { contentDescription = screenAwakeLabel })
                    }
                }
                SettingsCategory.RECEIVER -> {
                    Text(tr(R.string.connected_receiver),style=MaterialTheme.typography.titleMedium)
                    Text(tr(if (!receiver.stale && receiver.connectionState == com.styl15hh1.rn301controller.data.model.ConnectionState.CONNECTED) R.string.connected else R.string.disconnected))
                    Text(receiver.modelName ?: tr(R.string.disconnected))
                    if(receiver.address.isNotBlank()) Text(receiver.address)
                    val busy by vm.busy.collectAsState()
                    OutlinedButton(onClick = {vm.connect()},enabled = !busy && receiver.address.isNotBlank()) {Text(tr(R.string.test_connection))}
                    SettingsRow(tr(R.string.report_title),tr(R.string.report_hint),R.drawable.ic_info) {vm.compatibility()}
                }
                SettingsCategory.NETWORK -> ConnectionControls(vm)
                SettingsCategory.WIDGET -> SettingsRow(tr(R.string.widget_appearance),appearanceName(preferences.appearance),R.drawable.ic_widget) {themes=true}
                SettingsCategory.ABOUT -> AboutSection()
            }
        }
        }
    }
    val categories: @Composable () -> Unit = {
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            SettingsCategory.entries.forEach { category ->
                HiFiCard {
                    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).clickable {
                        selected = if(!wide && active==category) null else category.name
                    }.semantics { this.selected = active==category }.testTag("settings_category_${category.name}").background(if(active==category) MaterialTheme.colorScheme.primaryContainer else Color.Transparent).padding(horizontal=16.dp,vertical=8.dp),
                        verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        Icon(painterResource(category.icon),null,tint=MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Text(tr(category.label), style=MaterialTheme.typography.titleMedium,
                                color=if(active==category) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            if(category==SettingsCategory.FAVORITES) Text(tr(R.string.favorites_count,QuickSources.ids(preferences,receiver.sources).size,QuickSources.MAX),style=MaterialTheme.typography.labelSmall)
                        }
                        Icon(painterResource(R.drawable.ic_chevron_right),null,Modifier.rotate(if(!wide && active==category) -90f else if(!wide) 90f else 0f))
                    }
                    if(!wide && active==category) detail(category)
                }
            }
        }
    }
    if(wide) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(16.dp)) {
        Box(Modifier.weight(.36f)) {categories()}
        HiFiCard(Modifier.weight(.64f)) {active?.let {detail(it)}}
    } else categories()
    if (layouts) AlertDialog(onDismissRequest = { layouts = false }, title = { Text(tr(R.string.display_layout)) },
        text = { Column { DisplayLayout.entries.forEach { mode ->
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = preferences.displayLayout == mode, role = Role.RadioButton,
                onClick = { settings.displayLayout(mode); layouts = false }), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = preferences.displayLayout == mode, onClick = null)
                Text(tr(layoutLabel(mode)))
            }
        } } }, confirmButton = { TextButton(onClick = { layouts = false }) { Text(tr(R.string.dismiss)) } })
    if (quick) QuickSourceChoices(settings, receiver.sources) { quick = false }
    if (languages) AlertDialog(onDismissRequest = { languages = false },
        title = { Text(tr(R.string.application_language)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                AppLanguages.choices.forEach { tag ->
                    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(
                        selected = tag == preferences.language, role = Role.RadioButton,
                        onClick = { languages = false; if (tag != preferences.language) selectLanguage(tag) }),
                        verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = tag == preferences.language, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(languageName(tag))
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { languages = false }) { Text(tr(R.string.dismiss)) } })
    if (themes) AlertDialog(onDismissRequest = { themes = false },
        title = { Text(tr(R.string.widget_appearance)) },
        text = {
            Column {
                Appearance.entries.forEach { theme ->
                    TextButton(onClick = { settings.appearance(theme); themes = false }) { Text(appearanceName(theme)) }
                }
            }
        }, confirmButton = { TextButton(onClick = { themes = false }) { Text(tr(R.string.dismiss)) } })
}
@Composable private fun SettingsRow(title: String, subtitle: String? = null, icon: Int = R.drawable.ic_settings, action: () -> Unit) {
    ListItem(modifier = Modifier.fillMaxWidth().clickable(onClick = action),
        colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        leadingContent = { Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary) },
        headlineContent = { Text(title) },
        supportingContent = subtitle?.let { { Text(it) } },
        trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), null) })
}
@Composable private fun languageName(tag: String) = tr(when(tag) {
    AppLanguages.SYSTEM -> R.string.system_default
    "es" -> R.string.language_es; "de" -> R.string.language_de; "fr" -> R.string.language_fr
    "it" -> R.string.language_it; "pl" -> R.string.language_pl; "ko" -> R.string.language_ko
    "ja" -> R.string.language_ja; else -> R.string.language_en
})
@Composable private fun appearanceName(value: Appearance) = tr(when(value) {
    Appearance.SYSTEM -> R.string.system_theme; Appearance.LIGHT -> R.string.light_theme; Appearance.DARK -> R.string.dark_theme
})
@Composable fun AboutSection() {
    val info = AboutInfo(BuildConfig.VERSION_NAME)
    val context = LocalContext.current
    var failed by rememberSaveable { mutableStateOf(false) }
    Section(tr(R.string.about)) {
        Text(tr(R.string.app_name), style = MaterialTheme.typography.titleLarge)
        Text(tr(R.string.version, info.version))
        Text(tr(R.string.author) + ": " + info.author)
        Text(tr(R.string.unofficial))
        TextButton(onClick = {
            try { context.startActivity(Intent(Intent.ACTION_VIEW, info.github.toUri())) }
            catch (_: ActivityNotFoundException) { failed = true }
        }) { Text(tr(R.string.github) + " · " + info.github) }
        if (failed) Text(tr(R.string.open_link_failed))
    }
}

internal fun layoutLabel(mode: DisplayLayout) = when(mode) {
    DisplayLayout.AUTOMATIC -> R.string.layout_automatic
    DisplayLayout.PHONE -> R.string.layout_phone
    DisplayLayout.TABLET -> R.string.layout_tablet
}

internal enum class SettingsCategory(val label:Int,val icon:Int) {
 GENERAL(R.string.general,R.drawable.ic_settings), FAVORITES(R.string.quick_sources,R.drawable.ic_star),
 DISPLAY(R.string.display_appearance,R.drawable.ic_display), RECEIVER(R.string.receiver,R.drawable.ic_server),
 NETWORK(R.string.network_connection,R.drawable.ic_connect), WIDGET(R.string.widget_settings,R.drawable.ic_widget), ABOUT(R.string.about,R.drawable.ic_info)
}

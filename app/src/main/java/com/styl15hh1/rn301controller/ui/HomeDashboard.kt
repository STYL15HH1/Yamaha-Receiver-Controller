package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.settings.*

@Composable
internal fun HomeDashboard(vm: ReceiverViewModel, settings: AppSettings, enabled: Boolean) {
    val state by vm.status.collectAsStateWithLifecycle()
    val prefs by settings.state.collectAsStateWithLifecycle()
    val rotary by vm.rotaryState.collectAsStateWithLifecycle()
    val wide = LocalSupportingLayout.current
    Layout(modifier = Modifier.fillMaxWidth().testTag(if (wide) "supporting_sections" else "single_sections"), content = {
        Column { ExpandableVolume(state, wide || prefs.volumeExpanded, settings::volumeExpanded, enabled && !rotary.active, vm::toggleMute) { VolumeControls(state, enabled, vm) } }
        ActiveSourceCard(vm, enabled)
    }) { children, constraints ->
        val gap = 10.dp.roundToPx()
        if (wide) {
            val volumeWidth = ((constraints.maxWidth - gap) * .32f).toInt().coerceAtLeast(270.dp.roundToPx())
            val volume = children[0].measure(constraints.copy(minWidth = volumeWidth, maxWidth = volumeWidth, minHeight = 0))
            val sourceWidth = constraints.maxWidth - gap - volumeWidth
            val source = children[1].measure(constraints.copy(minWidth = sourceWidth, maxWidth = sourceWidth, minHeight = volume.height))
            layout(constraints.maxWidth, maxOf(volume.height, source.height)) { source.placeRelative(0,0); volume.placeRelative(sourceWidth + gap,0) }
        } else {
            val items = children.map { it.measure(constraints.copy(minHeight = 0)) }
            layout(constraints.maxWidth, items.sumOf { it.height } + gap) {
                items[0].placeRelative(0,0); items[1].placeRelative(0,items[0].height + gap)
            }
        }
    }
    val quick = QuickSources.available(QuickSources.ids(prefs, state.sources), state.sources)
    HomeSectionHeading(tr(R.string.favorites))
    QuickSourceRow(quick, state.currentSource, enabled, vm::source)
    val remaining = homeRemainingSources(state.sources, quick)
    ExpandableSources(remaining, state.currentSource?.takeUnless { selected -> quick.any { it.id == selected.id } }, enabled,
        prefs.sourcesExpanded, settings::sourcesExpanded, vm::source)
    val recent = QuickSources.available(listOfNotNull(prefs.lastSource), state.sources)
        .firstOrNull { it.id != state.currentSource?.id && quick.none { favorite -> favorite.id == it.id } }
    recent?.takeIf { prefs.sourcesExpanded }?.let { TextButton(onClick = { vm.source(it.id) }, enabled = enabled) { Text(tr(R.string.last_used_source,it.localized())) } }
}

/** Display-only partition; the settings inventory and canonical source IDs remain untouched. */
internal fun homeRemainingSources(sources: List<com.styl15hh1.rn301controller.data.model.Source>,
    favorites: List<com.styl15hh1.rn301controller.data.model.Source>) = sources.filter { source -> favorites.none { it.id == source.id } }

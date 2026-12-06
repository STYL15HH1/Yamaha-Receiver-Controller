package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.R

@Composable
internal fun ReceiverNavigationRail(page: ReceiverPage, enabled: Boolean, vm: ReceiverViewModel) {
    NavigationRail(Modifier.width(104.dp).fillMaxHeight().verticalScroll(rememberScrollState()).testTag("side_navigation"),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        val destinations = listOf(Triple(ReceiverPage.HOME, R.drawable.ic_home, R.string.app_home),
            Triple(ReceiverPage.TUNER, R.drawable.ic_radio, R.string.tuner),
            Triple(ReceiverPage.PLAYER, R.drawable.ic_music, R.string.now_playing),
            Triple(ReceiverPage.SETTINGS, R.drawable.ic_settings, R.string.settings))
        destinations.forEach { (target, icon, label) ->
            NavigationRailItem(selected = page == target || (target == ReceiverPage.PLAYER && page == ReceiverPage.BROWSER) ||
                (target == ReceiverPage.SETTINGS && page in setOf(ReceiverPage.ABOUT,ReceiverPage.CONNECTION,ReceiverPage.COMPATIBILITY)),
                onClick = { when(target) { ReceiverPage.HOME -> vm.home(); ReceiverPage.TUNER -> vm.openTuner(); ReceiverPage.PLAYER -> vm.openPlayer(); else -> vm.settings() } },
                enabled = enabled, icon = { Icon(painterResource(icon), null) }, label = { Text(tr(label)) },
                modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

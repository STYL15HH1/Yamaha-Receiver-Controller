package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.styl15hh1.rn301controller.R
import com.styl15hh1.rn301controller.data.model.Source

/** Shared heading keeps visual alignment identical even when only Sources has an action. */
@Composable
internal fun HomeSectionHeading(title: String, expanded: Boolean? = null, actionLabel: String? = null, action: (() -> Unit)? = null) {
    Box(Modifier.fillMaxWidth().heightIn(min = 40.dp)
        .then(if (action != null) Modifier.heightIn(min = 48.dp).clickable(onClick = action).semantics {
            contentDescription = actionLabel.orEmpty()
        } else Modifier), contentAlignment = Alignment.Center) {
        Text(title, Modifier.fillMaxWidth().padding(horizontal = 48.dp), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        if (expanded != null) Icon(painterResource(R.drawable.ic_chevron_right), null,
            Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).rotate(if (expanded) -90f else 90f),
            tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun ExpandableSources(sources: List<Source>, current: Source?, enabled: Boolean,
    expanded: Boolean, onExpandedChange: (Boolean) -> Unit, select: (String) -> Unit) {
    Column {
        HomeSectionHeading(tr(R.string.sources), expanded,
            tr(if (expanded) R.string.collapse_sources else R.string.expand_sources)) { onExpandedChange(!expanded) }
        if (expanded) SourceTiles(sources, current, enabled, select)
    }
}

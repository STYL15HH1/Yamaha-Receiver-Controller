package com.styl15hh1.rn301controller.ui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.testTag

val LocalSupportingLayout = compositionLocalOf { false }

/** Placement changes, composition does not: remembered controls survive live resizing. */
@Composable
internal fun AdaptiveSections(primary: Set<Int> = setOf(0), content: @Composable () -> Unit) {
    val supporting = LocalSupportingLayout.current
    Layout(content, Modifier.fillMaxWidth().testTag(if (supporting) "supporting_sections" else "single_sections")) { children, constraints ->
        val gap = 12.dp.roundToPx()
        val width = constraints.maxWidth
        val childWidth = if (supporting) (width - gap) / 2 else width
        val measured = children.map { it.measure(Constraints.fixedWidth(childWidth)) }
        val y = intArrayOf(0, 0)
        val positions = measured.mapIndexed { index, placeable ->
            val column = if (supporting && index !in primary) 1 else 0
            val position = column * (childWidth + gap) to y[column]
            if (placeable.height > 0) y[column] += placeable.height + gap
            position
        }
        layout(width, (y.max() - gap).coerceAtLeast(0)) {
            measured.forEachIndexed { index, placeable -> placeable.placeRelative(positions[index].first, positions[index].second) }
        }
    }
}

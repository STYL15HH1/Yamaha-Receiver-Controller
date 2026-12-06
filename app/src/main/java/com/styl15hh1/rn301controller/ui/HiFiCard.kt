package com.styl15hh1.rn301controller.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Static, shared card treatment: no animation, receiver state or side effects. */
@Composable
internal fun HiFiCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Column(modifier.fillMaxWidth().clip(shape)
        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, Color(0xFF101A1D))))
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape), content = content)
}

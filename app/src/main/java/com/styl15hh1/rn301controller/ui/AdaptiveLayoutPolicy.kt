package com.styl15hh1.rn301controller.ui

import com.styl15hh1.rn301controller.data.settings.DisplayLayout

enum class WindowWidth { COMPACT, MEDIUM, EXPANDED }
object AdaptiveLayoutPolicy {
    fun widthClass(width: Float) = when { width < 600 -> WindowWidth.COMPACT; width < 840 -> WindowWidth.MEDIUM; else -> WindowWidth.EXPANDED }
    fun supporting(width: Float, height: Float, fontScale: Float, preference: DisplayLayout): Boolean {
        if (preference == DisplayLayout.PHONE) return false
        val minimum = if (preference == DisplayLayout.TABLET) 720f else 840f
        return width >= maxOf(minimum, 720f * fontScale.coerceAtLeast(1f)) && height >= 240f
    }
}

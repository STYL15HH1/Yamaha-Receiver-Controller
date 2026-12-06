package com.styl15hh1.rn301controller.ui

import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner

internal class ScreenAwakeController(private val window: Window) {
    fun update(enabled: Boolean, visible: Boolean) {
        if (enabled && visible) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}

@Composable
fun KeepScreenOn(window: Window, enabled: Boolean) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(window, lifecycle, enabled) {
        val controller = ScreenAwakeController(window)
        val observer = LifecycleEventObserver { _, _ -> controller.update(enabled, lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
        lifecycle.addObserver(observer)
        controller.update(enabled, lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
        onDispose { lifecycle.removeObserver(observer); controller.update(false, false) }
    }
}

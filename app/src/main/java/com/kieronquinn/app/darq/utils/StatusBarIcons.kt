package com.kieronquinn.app.darq.utils

import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController

// NOTE: An app asks for dark status bar icons through the view flag or through the insets controller, so both are cleared.
// NOTE: The controller is changed only when it asks for dark icons, so an app that uses the view flag keeps its own handling.
@Suppress("DEPRECATION")
fun Window.clearLightStatusBar() {
    decorView.post {
        decorView.systemUiVisibility = decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val controller = decorView.windowInsetsController ?: return@post
            if(controller.systemBarsAppearance and WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS != 0) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS)
            }
        }
    }
}

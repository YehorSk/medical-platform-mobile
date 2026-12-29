package com.yehorsk.medical_platform_mobile

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yehorsk.medical_platform_mobile.core.ui.AppTray
import com.yehorsk.medical_platform_mobile.core.ui.appTitle
import com.yehorsk.medical_platform_mobile.di.initKoin
import io.github.vinceglb.filekit.FileKit

fun main() {
    initKoin()
    FileKit.init(appId = "com.yehorsk.medical_platform_mobile")
    application {
        val windowState = rememberWindowState()
        var openRequests by remember { mutableIntStateOf(0) }

        AppTray(
            onOpenApp = {
                windowState.isMinimized = false
                openRequests++
            }
        )
        Window(
            state = windowState,
            onCloseRequest = ::exitApplication,
            title = appTitle(),
        ) {
            LaunchedEffect(openRequests) {
                if (openRequests > 0) window.toFront()
            }
            App()
        }
    }
}
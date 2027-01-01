package com.yehorsk.medical_platform_mobile

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yehorsk.medical_platform_mobile.core.ui.AppTray
import com.yehorsk.medical_platform_mobile.core.ui.appTitle
import com.yehorsk.medical_platform_mobile.di.initKoin
import io.github.vinceglb.filekit.FileKit
import javax.imageio.ImageIO

private fun loadAppIcon(): Painter? =
    Thread.currentThread().contextClassLoader.getResource("likiatra.png")
        ?.let { ImageIO.read(it) }
        ?.toPainter()

fun main() {
    initKoin()
    FileKit.init(appId = "com.yehorsk.medical_platform_mobile")
    application {
        val windowState = rememberWindowState()
        val appIcon = remember { loadAppIcon() }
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
            icon = appIcon,
        ) {
            LaunchedEffect(openRequests) {
                if (openRequests > 0) window.toFront()
            }
            App()
        }
    }
}
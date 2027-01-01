package com.yehorsk.medical_platform_mobile

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.yehorsk.medical_platform_mobile.core.data.push.PushIntentHandler
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.manualFileKitCoreInitialization

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        var isReady = false
        installSplashScreen().setKeepOnScreenCondition { !isReady }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val isDebugBuild = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebugBuild) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        FileKit.manualFileKitCoreInitialization(this)
        if (savedInstanceState == null) {
            PushIntentHandler.handle(intent)
        }
        setContent {
            App(onReady = { isReady = true })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PushIntentHandler.handle(intent)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}

package com.yehorsk.medical_platform_mobile.core.ui.locale

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

actual fun systemLocale(): Locale = Resources.getSystem().configuration.locales[0]

@Composable
actual fun ProvidePlatformLocale(locale: Locale, content: @Composable () -> Unit) {
    val resources = LocalContext.current.resources
    val current = LocalConfiguration.current
    val configuration = remember(current, locale) {
        Configuration(current).apply { setLocale(locale) }.also {
            @Suppress("DEPRECATION")
            resources.updateConfiguration(it, resources.displayMetrics)
        }
    }
    CompositionLocalProvider(
        LocalConfiguration provides configuration,
        content = content
    )
}

fun Context.withAppLocale(): Context =
    createConfigurationContext(
        Configuration(resources.configuration).apply { setLocale(Locale.getDefault()) }
    )

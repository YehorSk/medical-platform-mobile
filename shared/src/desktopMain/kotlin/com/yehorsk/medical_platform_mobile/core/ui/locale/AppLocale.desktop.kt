package com.yehorsk.medical_platform_mobile.core.ui.locale

import androidx.compose.runtime.Composable
import java.util.Locale

private val initialLocale: Locale = Locale.getDefault()

actual fun systemLocale(): Locale = initialLocale

@Composable
actual fun ProvidePlatformLocale(locale: Locale, content: @Composable () -> Unit) {
    content()
}

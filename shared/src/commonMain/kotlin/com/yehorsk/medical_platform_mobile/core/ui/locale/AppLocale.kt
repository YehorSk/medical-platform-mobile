package com.yehorsk.medical_platform_mobile.core.ui.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import java.util.Locale

val LocalAppLocale = staticCompositionLocalOf<Locale> { Locale.getDefault() }

expect fun systemLocale(): Locale

@Composable
expect fun ProvidePlatformLocale(locale: Locale, content: @Composable () -> Unit)

fun AppLanguage.toLocale(): Locale {
    val system = systemLocale()
    val supported = AppLanguage.entries.mapNotNull { it.code }
    val language = code
        ?: system.language.takeIf { it in supported }
        ?: Locale.ENGLISH.language
    return Locale.Builder()
        .setLanguage(language)
        .setRegion(system.country)
        .build()
}

@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val locale = remember(language) {
        language.toLocale().also { Locale.setDefault(it) }
    }
    CompositionLocalProvider(LocalAppLocale provides locale) {
        ProvidePlatformLocale(locale = locale, content = content)
    }
}

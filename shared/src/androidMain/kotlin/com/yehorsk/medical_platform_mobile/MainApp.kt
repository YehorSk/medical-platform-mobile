package com.yehorsk.medical_platform_mobile

import android.app.Application
import com.yehorsk.medical_platform_mobile.core.data.push.NotificationChannels
import com.yehorsk.medical_platform_mobile.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.core.ui.locale.toLocale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.android.ext.android.inject
import java.util.Locale

class MainApp: Application() {

    private val settingsStorage: SettingsStorage by inject()
    private val applicationScope: CoroutineScope by inject()

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MainApp)
        }
        NotificationChannels.createAll(this)
        settingsStorage.observeLanguage()
            .onEach { language ->
                Locale.setDefault(language.toLocale())
                NotificationChannels.createAll(this)
            }
            .launchIn(applicationScope)
    }

}
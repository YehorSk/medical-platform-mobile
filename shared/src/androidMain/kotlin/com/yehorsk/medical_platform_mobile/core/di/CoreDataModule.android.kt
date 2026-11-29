package com.yehorsk.medical_platform_mobile.core.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.yehorsk.medical_platform_mobile.core.data.database.getDatabaseBuilder
import com.yehorsk.medical_platform_mobile.core.data.datastore.createDataStore
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLifecycleObserver
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectionErrorHandler
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenProvider
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val platformCoreDataModule = module {
    single<HttpClientEngine> { OkHttp.create() }
    singleOf(::AppLifecycleObserver)
    single<DataStore<Preferences>> {
        createDataStore(androidContext())
    }
    singleOf(::ConnectivityObserver)
    singleOf(::ConnectionErrorHandler)
    singleOf(::PushTokenProvider)
    single { getDatabaseBuilder(androidContext()) }
}
package com.yehorsk.medical_platform_mobile.di

import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.domain.DeviceSessionService
import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.MainViewModel
import com.yehorsk.medical_platform_mobile.core.data.network.KtorWebSocketConnector
import com.yehorsk.medical_platform_mobile.core.data.network.TokenRefresher
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.di.coreDataModule
import com.yehorsk.medical_platform_mobile.feature.appointments.di.appointmentModule
import com.yehorsk.medical_platform_mobile.feature.auth.di.authModule
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.chat.di.chatModule
import com.yehorsk.medical_platform_mobile.feature.connections.di.connectionsModule
import com.yehorsk.medical_platform_mobile.feature.dashboard.di.dashboardModule
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.di.medicalRecordModule
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel.RecordHistoryViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel.RecordVersionViewModel
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import com.yehorsk.medical_platform_mobile.feature.notifications.di.notificationsModule
import com.yehorsk.medical_platform_mobile.feature.settings.di.settingsModule
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel.UpdatePasswordViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.testing.InMemoryNotificationDao
import com.yehorsk.medical_platform_mobile.testing.InMemoryPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

class KoinModulesTest {

    @Test
    fun sessionDependenciesAreWired(): Unit = runBlocking {
        val app = koinApplication {
            modules(
                authModule,
                settingsModule,
                chatModule,
                dashboardModule,
                medicalRecordModule,
                coreDataModule,
                connectionsModule,
                appointmentModule,
                notificationsModule,
                module {
                    single<DataStore<Preferences>> { InMemoryPreferences() }
                    single<NotificationDao> { InMemoryNotificationDao() }
                }
            )
        }
        withContext(Dispatchers.Main) {
            with(app.koin) {
                get<SessionManager>()
                get<TokenRefresher>()
                get<PushTokenManager>()
                get<KtorWebSocketConnector>()
                get<MainViewModel>()
                get<LoginScreenViewModel>()
                get<SettingsViewModel>()
                get<UpdatePasswordViewModel>()
                get<DashboardViewModel>()
                get<TermsViewModel>()
                get<DeviceSessionService>()
                val record = SavedStateHandle(mapOf("recordId" to "m", "number" to 1))
                get<MedicalRecordDetailsViewModel> { parametersOf(record) }
                get<CorrectMedicalRecordViewModel> { parametersOf(record) }
                get<RecordHistoryViewModel> { parametersOf(record) }
                get<RecordVersionViewModel> { parametersOf(record) }
                get<LocalAuthScreenViewModel> {
                    parametersOf(SavedStateHandle(mapOf("userId" to "user", "userRole" to "\"PATIENT\"")))
                }
            }
        }
        app.close()
    }
}

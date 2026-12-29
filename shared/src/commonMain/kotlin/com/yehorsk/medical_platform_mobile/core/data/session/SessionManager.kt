package com.yehorsk.medical_platform_mobile.core.data.session

import com.yehorsk.medical_platform_mobile.core.data.database.LocalDatabaseCleaner
import com.yehorsk.medical_platform_mobile.core.domain.repository.PinStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class SessionManager(
    private val sessionStorage: SessionStorage,
    private val pinStorage: PinStorage,
    private val localDatabaseCleaner: LocalDatabaseCleaner,
    private val authEventManager: AuthEventManager
) {
    private val mutex = Mutex()

    suspend fun signIn(authData: AuthDataDto) = mutex.withLock {
        localDatabaseCleaner.clear()
        sessionStorage.setAuthData(authData)
    }

    suspend fun signOut(message: UiText? = null) = withContext(NonCancellable) {
        mutex.withLock {
            if (sessionStorage.getRefreshToken() != null) {
                sessionStorage.clearAuthData()
                pinStorage.clearPin()
                localDatabaseCleaner.clear()
                authEventManager.triggerSignedOut(message)
            }
        }
    }
}

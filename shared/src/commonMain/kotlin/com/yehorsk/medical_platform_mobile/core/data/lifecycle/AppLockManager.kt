package com.yehorsk.medical_platform_mobile.core.data.lifecycle

import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class AppLockManager(
    appLifecycleObserver: AppLifecycleObserver,
    sessionStorage: SessionStorage,
    applicationScope: CoroutineScope
) {

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private var backgroundedAt: Long? = null

    init {
        applicationScope.launch {
            appLifecycleObserver.isInForeground
                .distinctUntilChanged()
                .collect { isInForeground ->
                    if (!isInForeground) {
                        backgroundedAt = elapsedRealtimeMillis()
                        return@collect
                    }
                    val since = backgroundedAt
                    backgroundedAt = null
                    if (since != null && elapsedRealtimeMillis() - since >= RELOCK_AFTER_MS) {
                        _isUnlocked.value = false
                    }
                }
        }

        applicationScope.launch {
            sessionStorage.observeAuthData()
                .map { it != null }
                .distinctUntilChanged()
                .collect { hasSession ->
                    if (hasSession) {
                        _isUnlocked.value = false
                    }
                }
        }
    }

    fun markUnlocked() {
        _isUnlocked.value = true
    }

    private companion object {
        const val RELOCK_AFTER_MS = 60_000L
    }
}

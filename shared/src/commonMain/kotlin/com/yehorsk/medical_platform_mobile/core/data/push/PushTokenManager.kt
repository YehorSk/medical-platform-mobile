package com.yehorsk.medical_platform_mobile.core.data.push

import com.yehorsk.medical_platform_mobile.core.data.session.sessionId
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import co.touchlab.kermit.Logger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.service.DeviceTokenService
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Keeps the backend's device-token registration in sync with the session:
 * - a session appears (every login, or app start with a saved session) or the user accepts
 *   the Terms -> register the token; the backend refuses it until the Terms are accepted
 * - FCM rotates the token while logged in -> register the new one
 * - the session goes away (logout or forced logout) -> delete the token locally,
 *   which invalidates it at FCM even when the backend can no longer be reached.
 *   The backend removes the registration itself when the session ends.
 */
class PushTokenManager(
    private val sessionStorage: SessionStorage,
    private val deviceTokenService: DeviceTokenService,
    private val pushTokenProvider: PushTokenProvider,
    private val applicationScope: CoroutineScope
) {

    private val logger = Logger.withTag("PushTokenManager")
    private var hadSession = false

    init {
        sessionStorage
            .observeAuthData()
            // Token refreshes re-emit auth data; only react to a new session or accepted Terms.
            .map { it?.toPushSession() }
            .distinctUntilChanged()
            .onEach { session ->
                when {
                    session != null -> if (session.termsAccepted) registerCurrentToken()
                    // Only on a real logout, not on every start without a session.
                    hadSession -> deleteLocalToken()
                }
                hadSession = session != null
            }
            .launchIn(applicationScope)
    }

    fun onNewToken(token: String) {
        applicationScope.launch {
            if (sessionStorage.observeAuthData().first() != null) {
                register(token)
            }
        }
    }

    private fun AuthData.toPushSession() = PushSession(
        id = sessionId(),
        termsAccepted = user.termsAccepted
    )

    private suspend fun registerCurrentToken() {
        val token = runCatchingToken { pushTokenProvider.getToken() } ?: return
        register(token)
    }

    private suspend fun register(token: String) {
        deviceTokenService.register(token)
            .onFailure { logger.w { "Failed to register device token: $it" } }
    }

    private suspend fun deleteLocalToken() {
        runCatchingToken { pushTokenProvider.deleteToken() }
    }

    // FCM calls fail without Play Services or network; push is best-effort and must not crash the app.
    private suspend fun <T> runCatchingToken(block: suspend () -> T): T? {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.w(e) { "Push token operation failed" }
            null
        }
    }

    private data class PushSession(val id: String, val termsAccepted: Boolean)

}

package com.yehorsk.medical_platform_mobile.core.data.datastore

import com.yehorsk.medical_platform_mobile.testing.InMemoryPreferences
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.TestCrypto
import com.yehorsk.medical_platform_mobile.testing.authDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionDataStoreTest {

    init {
        TestCrypto.useTemporaryKey()
    }

    private val storage = SessionDataStore(InMemoryPreferences(), SilentLogger)

    @Test
    fun simultaneousTokenAndProfileUpdatesAreBothKept() = runBlocking {
        repeat(20) { round ->
            storage.setAuthData(authDto("user", "old", "old"))
            val refresh = launch(Dispatchers.Default) {
                storage.updateAuthData { it.copy(accessToken = "access$round", refreshToken = "refresh$round") }
            }
            val profile = launch(Dispatchers.Default) {
                storage.updateAuthData { it.copy(user = it.user.copy(firstName = "name$round")) }
            }
            refresh.join()
            profile.join()
            val saved = storage.observeAuthData().first()!!
            assertEquals("refresh$round" to "name$round", saved.refreshToken to saved.user.firstName)
        }
    }

    @Test
    fun updateDoesNotRestoreAnEndedSession() = runBlocking {
        storage.setAuthData(authDto("user", "access", "refresh"))
        storage.clearAuthData()
        storage.updateAuthData { it.copy(accessToken = "access2") }
        assertNull(storage.observeAuthData().first())
    }
}

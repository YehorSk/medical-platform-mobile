package com.yehorsk.medical_platform_mobile.core.data.session

import com.yehorsk.medical_platform_mobile.core.data.datastore.PinDataStore
import com.yehorsk.medical_platform_mobile.core.util.AuthEvent
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationEntity
import com.yehorsk.medical_platform_mobile.testing.InMemoryNotificationDao
import com.yehorsk.medical_platform_mobile.testing.InMemoryPreferences
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SessionManagerTest {

    private val session = InMemorySession(authDto("user", "access", "refresh"))
    private val pinStorage = PinDataStore(InMemoryPreferences(), SilentLogger)
    private val notificationDao = InMemoryNotificationDao()
    private val events = AuthEventManager()
    private val manager = sessionManager(session, pinStorage, notificationDao, events)
    private val notification = NotificationEntity("1", "NEW_MESSAGE", "chat", 0L, false)

    @Test
    fun signOutClearsTokensPinAndCacheAndReportsTheMessage() = runBlocking {
        pinStorage.setPin("user", "729416")
        notificationDao.upsertAll(listOf(notification))

        manager.signOut(UiText.DynamicString("Bye"))

        assertNull(session.getRefreshToken())
        assertFalse(pinStorage.hasPin("user"))
        assertEquals(emptyList(), notificationDao.rows.value)
        assertEquals(AuthEvent.SignedOut(UiText.DynamicString("Bye")), withTimeout(5_000) { events.authEvents.first() })
    }

    @Test
    fun simultaneousSignOutsOpenLoginOnce() = runBlocking {
        List(20) { launch(Dispatchers.Default) { manager.signOut() } }.forEach { it.join() }

        assertEquals(AuthEvent.SignedOut(null), withTimeout(5_000) { events.authEvents.first() })
        assertNull(withTimeoutOrNull(200) { events.authEvents.first() })
    }

    @Test
    fun signInRemovesDataSavedAfterThePreviousSignOut() = runBlocking {
        manager.signOut()
        notificationDao.upsertAll(listOf(notification))

        manager.signIn(authDto("next", "access2", "refresh2"))

        assertEquals(emptyList(), notificationDao.rows.value)
        assertEquals("refresh2", session.getRefreshToken())
    }
}

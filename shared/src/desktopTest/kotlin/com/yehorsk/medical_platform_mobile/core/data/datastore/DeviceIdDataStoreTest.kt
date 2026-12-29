package com.yehorsk.medical_platform_mobile.core.data.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.yehorsk.medical_platform_mobile.testing.InMemoryPreferences
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.TestCrypto
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

class DeviceIdDataStoreTest {

    init {
        TestCrypto.useTemporaryKey()
    }

    private val preferences = InMemoryPreferences()
    private val storage = DeviceIdDataStore(preferences, SilentLogger)
    private val key = stringPreferencesKey("KEY_DEVICE_ID")

    @Test
    fun simultaneousFirstReadsGetTheSameValidId() = runBlocking {
        val ids = List(20) { async(Dispatchers.Default) { storage.getDeviceId() } }.awaitAll().distinct()
        assertEquals(1, ids.size)
        assertEquals(ids.single(), UUID.fromString(ids.single()).toString())
        assertFalse(ids.single() in preferences.data.first()[key]!!)
    }

    @Test
    fun idSurvivesSignOut() = runBlocking {
        val id = storage.getDeviceId()
        val session = SessionDataStore(preferences, SilentLogger)
        session.setAuthData(authDto("user", "access", "refresh"))
        sessionManager(session, PinDataStore(preferences, SilentLogger)).signOut()
        assertEquals(id, storage.getDeviceId())
    }

    @Test
    fun unreadableIdIsReplacedOnce() = runBlocking {
        val old = storage.getDeviceId()
        preferences.edit { it[key] = "broken" }
        val new = storage.getDeviceId()
        assertNotEquals(old, new)
        assertEquals(new, storage.getDeviceId())
    }
}

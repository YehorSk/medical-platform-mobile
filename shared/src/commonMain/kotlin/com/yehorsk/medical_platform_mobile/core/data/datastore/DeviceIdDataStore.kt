package com.yehorsk.medical_platform_mobile.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.DeviceIdStorage
import kotlin.io.encoding.Base64
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DeviceIdDataStore(
    private val dataStore: DataStore<Preferences>,
    private val logger: MainLogger
) : DeviceIdStorage {

    private val deviceIdKey = stringPreferencesKey("KEY_DEVICE_ID")

    override suspend fun getDeviceId(): String {
        var deviceId = ""
        dataStore.edit { prefs ->
            deviceId = prefs[deviceIdKey]?.let { decode(it) }
                ?: Uuid.random().toString().also { prefs[deviceIdKey] = encode(it) }
        }
        return deviceId
    }

    private fun encode(deviceId: String): String =
        Base64.encode(Crypto.encrypt(deviceId.encodeToByteArray()))

    private fun decode(base64: String): String? =
        try {
            Uuid.parse(Crypto.decrypt(Base64.decode(base64)).decodeToString()).toString()
        } catch (e: Exception) {
            logger.error("Stored device ID can't be read, creating a new one", e)
            null
        }
}

package com.yehorsk.medical_platform_mobile.core.data.database

import androidx.room.TypeConverter
import com.yehorsk.medical_platform_mobile.core.data.datastore.Crypto

data class SensitiveString(val value: String)

class SensitiveStringConverter {
    @TypeConverter
    fun toBytes(value: SensitiveString?): ByteArray? =
        value?.let { Crypto.encrypt(it.value.encodeToByteArray()) }

    @TypeConverter
    fun fromBytes(bytes: ByteArray?): SensitiveString? =
        bytes?.let { SensitiveString(Crypto.decrypt(it).decodeToString()) }
}

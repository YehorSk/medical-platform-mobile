package com.yehorsk.medical_platform_mobile.core.domain.repository

interface DeviceIdStorage {

    suspend fun getDeviceId(): String

}

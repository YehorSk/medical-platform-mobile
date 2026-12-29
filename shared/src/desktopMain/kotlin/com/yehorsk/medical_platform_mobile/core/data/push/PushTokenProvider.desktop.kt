package com.yehorsk.medical_platform_mobile.core.data.push

// No push support on desktop.
actual open class PushTokenProvider {
    actual open suspend fun getToken(): String? = null
    actual open suspend fun deleteToken() = Unit
}

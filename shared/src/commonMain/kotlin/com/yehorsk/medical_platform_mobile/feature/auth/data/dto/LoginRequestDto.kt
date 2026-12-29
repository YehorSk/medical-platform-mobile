package com.yehorsk.medical_platform_mobile.feature.auth.data.dto

import com.yehorsk.medical_platform_mobile.core.domain.model.UserLang
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val lang: UserLang?,
    val deviceId: String,
    val deviceName: String
)

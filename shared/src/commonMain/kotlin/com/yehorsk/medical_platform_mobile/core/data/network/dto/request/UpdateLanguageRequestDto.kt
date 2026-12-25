package com.yehorsk.medical_platform_mobile.core.data.network.dto.request

import com.yehorsk.medical_platform_mobile.core.domain.model.UserLang
import kotlinx.serialization.Serializable

@Serializable
data class UpdateLanguageRequestDto(
    val lang: UserLang
)

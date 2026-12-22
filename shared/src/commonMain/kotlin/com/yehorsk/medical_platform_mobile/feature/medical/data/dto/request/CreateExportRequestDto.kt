package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class CreateExportRequestDto(
    val recordId: String
)

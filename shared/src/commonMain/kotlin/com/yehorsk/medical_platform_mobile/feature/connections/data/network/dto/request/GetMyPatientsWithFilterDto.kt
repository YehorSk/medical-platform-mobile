package com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class GetMyPatientsWithFilterDto(
    val search: String? = null,
    val genders: List<String>? = null,
    val bloodTypes: List<String>? = null,
    val bornFrom: String? = null,
    val bornTo: String? = null,
    val sortDirection: String = "ASC"
)

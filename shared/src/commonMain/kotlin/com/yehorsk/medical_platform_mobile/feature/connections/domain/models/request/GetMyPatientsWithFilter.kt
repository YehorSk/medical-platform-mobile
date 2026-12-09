package com.yehorsk.medical_platform_mobile.feature.connections.domain.models.request

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import kotlinx.datetime.LocalDate

data class GetMyPatientsWithFilter(
    val search: String = "",
    val genders: Set<Gender> = setOf(),
    val bloodTypes: Set<BloodType> = setOf(),
    val bornFrom: LocalDate? = null,
    val bornTo: LocalDate? = null,
    val sortDirection: SortDirection = SortDirection.ASC
) {
    val isActive: Boolean
        get() = genders.isNotEmpty() || bloodTypes.isNotEmpty() || bornFrom != null || bornTo != null

    val hasInvalidRange: Boolean
        get() = bornFrom != null && bornTo != null && bornFrom > bornTo
}

package com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.mappers

import com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.request.GetMyPatientsWithFilterDto
import com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.response.MyPatientSummaryDto
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.request.GetMyPatientsWithFilter
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.MyPatientSummary
import com.yehorsk.medical_platform_mobile.util.getGender
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

fun GetMyPatientsWithFilter.toDto() = GetMyPatientsWithFilterDto(
    search = search.trim().ifBlank { null },
    genders = genders.takeIf { it.isNotEmpty() }?.map { it.name },
    bloodTypes = bloodTypes.takeIf { it.isNotEmpty() }?.map { it.name },
    bornFrom = bornFrom?.toString(),
    bornTo = bornTo?.toString(),
    sortDirection = sortDirection.name
)

fun MyPatientSummaryDto.toDomain() = MyPatientSummary(
    relationId = relationId,
    patientId = patientId,
    title = title,
    firstName = firstName,
    lastName = lastName,
    dateOfBirth = dateOfBirth?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
    gender = getGender(gender),
    accessSince = Instant.parse(accessSince)
)

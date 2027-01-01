package com.yehorsk.medical_platform_mobile.feature.appointments.domain.model

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import kotlinx.datetime.LocalDate

data class AppointmentsFilter(
    val statuses: Set<AppointmentStatus> = emptySet(),
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val upcoming: Boolean = false,
    val sortDirection: SortDirection = SortDirection.DESC
) {
    val isActive: Boolean
        get() = statuses.isNotEmpty() || from != null || to != null || upcoming

    val hasInvalidRange: Boolean
        get() = from != null && to != null && from > to
}

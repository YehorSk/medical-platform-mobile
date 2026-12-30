package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import kotlinx.datetime.LocalDate

data class MedicalRecordsFilter(
    val search: String = "",
    val types: Set<MedicalRecordType> = emptySet(),
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    // false means "any", not "without attachments"
    val hasAttachments: Boolean = false,
    val includeEnteredInError: Boolean = false,
    val sortDirection: SortDirection = SortDirection.DESC
) {
    // Search and sort are left out: they have their own controls
    val isActive: Boolean
        get() = types.isNotEmpty() || from != null || to != null || hasAttachments || includeEnteredInError

    val hasInvalidRange: Boolean
        get() = from != null && to != null && from > to
}

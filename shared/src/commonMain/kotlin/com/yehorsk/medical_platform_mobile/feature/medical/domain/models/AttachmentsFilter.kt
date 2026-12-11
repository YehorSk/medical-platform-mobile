package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import kotlinx.datetime.LocalDate

data class AttachmentsFilter(
    val search: String = "",
    val recordTypes: Set<MedicalRecordType> = emptySet(),
    val kinds: Set<AttachmentKind> = emptySet(),
    val statuses: Set<AttachmentStatus> = emptySet(),
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val sortDirection: SortDirection = SortDirection.DESC
) {
    val isActive: Boolean
        get() = recordTypes.isNotEmpty() || kinds.isNotEmpty() || statuses.isNotEmpty() || from != null || to != null

    val hasInvalidRange: Boolean
        get() = from != null && to != null && from > to
}

package com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response

import com.yehorsk.medical_platform_mobile.core.domain.model.AuditLogOutcome
import kotlin.time.Instant

/** Someone else accessing (or trying to access) the patient's data */
data class AuditLog(
    val id: String,
    val action: AuditLogAction,
    val subject: AuditLogSubject,
    val outcome: AuditLogOutcome,
    val createdAt: Instant?,
    val actor: AuditLogActor
)

data class AuditLogActor(
    /** User id */
    val id: String,
    /** Doctor id for opening the doctor's profile; null when the actor isn't a doctor */
    val doctorId: String?,
    val name: String,
    val role: AuditLogActorRole
)

/** Only the backend actions that appear in this feed */
enum class AuditLogAction { READ, CREATE, UPDATE, DELETE, EXPORT_REQUESTED, EXPORT_DOWNLOADED, UNKNOWN }

/** What the entry is about; UNKNOWN also covers old entries saved without a subject */
enum class AuditLogSubject {
    MEDICAL_CARD, MEDICAL_RECORD, ATTACHMENT, APPOINTMENT, CONVERSATION, PDF_EXPORT, DOCTOR_ACCESS, UNKNOWN;

    /** Data a doctor can only see with the patient's approval (appointments don't need it) */
    val needsApprovedAccess: Boolean
        get() = when (this) {
            MEDICAL_CARD, MEDICAL_RECORD, ATTACHMENT, CONVERSATION, PDF_EXPORT -> true
            APPOINTMENT, DOCTOR_ACCESS, UNKNOWN -> false
        }
}

// Separate from UserRole: audit actors can also be ADMIN
enum class AuditLogActorRole { PATIENT, DOCTOR, ADMIN, UNKNOWN }

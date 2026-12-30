package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import kotlin.time.Instant

data class MedicalRecordDetails(
    val id: String,
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String,
    val description: String,
    val recommendations: String,
    val bodyParts: List<BodyPartSelection>,
    val doctorId: String,
    val doctorName: String,
    val appointmentId: String?,
    val createdAt: Instant?,
    val attachments: List<MedicalRecordAttachment>,
    val patientGender: Gender? = null,
    val version: Int = 1,
    val status: MedicalRecordStatus = MedicalRecordStatus.ACTIVE,
    val correctedAt: Instant? = null,
    val correctionReason: String? = null,
    val enteredInErrorAt: Instant? = null,
    val errorReason: String? = null
)

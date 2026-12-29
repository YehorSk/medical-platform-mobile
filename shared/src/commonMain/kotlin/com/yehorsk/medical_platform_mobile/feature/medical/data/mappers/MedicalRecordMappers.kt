package com.yehorsk.medical_platform_mobile.feature.medical.data.mappers

import com.yehorsk.medical_platform_mobile.util.getGender
import com.yehorsk.medical_platform_mobile.core.data.mappers.toInstantOrNull
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.SearchMedicalRecordsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordSummaryDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlin.time.Duration.Companion.milliseconds
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.BodyPartSelectionDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.CreateMedicalRecordRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.CreateMedicalRecordResponseDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordAttachmentDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordDetailsDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.CreatedMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.NewMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.SearchAttachmentsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.PatientAttachmentDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment

fun NewMedicalRecord.toCreateMedicalRecordRequestDto() = CreateMedicalRecordRequestDto(
    appointmentId = appointmentId,
    patientId = patientId,
    title = title.trim(),
    diagnosis = diagnosis.trim(),
    description = description.trim(),
    recommendations = recommendations.trim(),
    type = type,
    bodyParts = bodyParts.map { it.toBodyPartSelectionDto() }.toSet()
)

fun BodyPartSelection.toBodyPartSelectionDto() = BodyPartSelectionDto(
    bodyPart = part,
    bodyRegion = region
)

fun CreateMedicalRecordResponseDto.toCreatedMedicalRecord() = CreatedMedicalRecord(
    id = id,
    message = message,
    attachments = attachments.map { it.toMedicalRecordAttachment() }
)

// Dates are whole days in the device's time zone: from = start of day, to = end of day
fun MedicalRecordsFilter.toSearchMedicalRecordsRequestDto(
    patientId: String? = null,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
) = SearchMedicalRecordsRequestDto(
    patientId = patientId,
    search = search.trim().ifBlank { null },
    types = types.toList().ifEmpty { null },
    from = from?.atStartOfDayIn(timeZone)?.toString(),
    to = to?.plus(1, DateTimeUnit.DAY)?.atStartOfDayIn(timeZone)?.minus(1.milliseconds)?.toString(),
    hasAttachments = if (hasAttachments) true else null,
    sortDirection = sortDirection.name
)

fun MedicalRecordSummaryDto.toMedicalRecordSummary() = MedicalRecordSummary(
    id = id,
    title = title,
    type = type,
    doctorId = doctorId,
    doctorName = doctorName,
    appointmentId = appointmentId,
    createdAt = createdAt.toInstantOrNull(),
    attachmentCount = attachmentCount
)

fun MedicalRecordDetailsDto.toMedicalRecordDetails() = MedicalRecordDetails(
    id = id,
    title = title,
    type = type,
    diagnosis = diagnosis,
    description = description,
    recommendations = recommendations,
    bodyParts = bodyParts.map { BodyPartSelection(part = it.bodyPart, region = it.bodyRegion) },
    doctorId = doctorId,
    doctorName = doctorName,
    appointmentId = appointmentId,
    createdAt = createdAt.toInstantOrNull(),
    updatedAt = updatedAt?.toInstantOrNull(),
    attachments = attachments.map { it.toMedicalRecordAttachment() },
    patientGender = patientGender?.let(::getGender)
)

fun MedicalRecordAttachmentDto.toMedicalRecordAttachment() =MedicalRecordAttachment(
    id = id,
    originalFilename = originalFilename,
    contentType = contentType,
    sizeBytes = sizeBytes,
    status = status.toAttachmentStatus(),
    virusName = virusName
)

fun AttachmentsFilter.toSearchAttachmentsRequestDto(
    patientId: String? = null,
    timeZone: TimeZone = TimeZone.currentSystemDefault()
) = SearchAttachmentsRequestDto(
    patientId = patientId,
    search = search.trim().ifBlank { null },
    recordTypes = recordTypes.toList().ifEmpty { null },
    kinds = kinds.filter { it != AttachmentKind.UNKNOWN }.map { it.name }.ifEmpty { null },
    statuses = statuses.filter { it != AttachmentStatus.UNKNOWN }.map { it.name }.ifEmpty { null },
    from = from?.atStartOfDayIn(timeZone)?.toString(),
    to = to?.plus(1, DateTimeUnit.DAY)?.atStartOfDayIn(timeZone)?.minus(1.milliseconds)?.toString(),
    sortDirection = sortDirection.name
)

fun PatientAttachmentDto.toPatientAttachment() = PatientAttachment(
    id = id,
    originalFilename = originalFilename,
    contentType = contentType,
    kind = AttachmentKind.entries.firstOrNull { it.name == kind } ?: AttachmentKind.UNKNOWN,
    sizeBytes = sizeBytes,
    status = status.toAttachmentStatus(),
    createdAt = createdAt.toInstantOrNull(),
    recordId = recordId,
    recordTitle = recordTitle,
    recordType = recordType,
    recordCreatedAt = recordCreatedAt.toInstantOrNull(),
    doctorId = doctorId,
    doctorName = doctorName
)

private fun String.toAttachmentStatus() =
    AttachmentStatus.entries.firstOrNull { it.name == this } ?: AttachmentStatus.UNKNOWN

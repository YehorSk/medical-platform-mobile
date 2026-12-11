package com.yehorsk.medical_platform_mobile.feature.medical.domain.service

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.CreatedMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.NewMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.UploadFile

interface MedicalRecordService {

    // Creates the record and uploads its files in one multipart request. Files are optional.
    suspend fun createMedicalRecord(
        record: NewMedicalRecord,
        files: List<UploadFile>
    ): Result<CreatedMedicalRecord, DataError.Remote>

    suspend fun searchMedicalRecords(
        filter: MedicalRecordsFilter,
        patientId: String?,
        page: Int,
        size: Int
    ): Result<PagedResponseDto<MedicalRecordSummary>, DataError.Remote>

    suspend fun searchAttachments(
        filter: AttachmentsFilter,
        patientId: String?,
        page: Int,
        size: Int
    ): Result<PagedResponseDto<PatientAttachment>, DataError.Remote>

    suspend fun getMedicalRecord(recordId: String): Result<MedicalRecordDetails, DataError.Remote>

    suspend fun downloadAttachment(recordId: String, attachmentId: String): Result<ByteArray, DataError.Remote>

}

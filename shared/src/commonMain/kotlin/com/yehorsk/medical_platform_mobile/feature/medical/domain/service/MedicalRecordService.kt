package com.yehorsk.medical_platform_mobile.feature.medical.domain.service

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.CreatedMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordCorrection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersionDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.NewMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.UploadFile

interface MedicalRecordService {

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

    suspend fun correctMedicalRecord(
        recordId: String,
        correction: MedicalRecordCorrection
    ): Result<String, DataError.Remote>

    suspend fun markEnteredInError(
        recordId: String,
        reason: String,
        expectedVersion: Int
    ): Result<String, DataError.Remote>

    suspend fun getMedicalRecordVersions(recordId: String): Result<List<MedicalRecordVersion>, DataError.Remote>

    suspend fun getMedicalRecordVersion(
        recordId: String,
        number: Int
    ): Result<MedicalRecordVersionDetails, DataError.Remote>

    suspend fun downloadAttachment(recordId: String, attachmentId: String): Result<ByteArray, DataError.Remote>

    suspend fun requestExport(recordId: String): Result<ExportJob, DataError.Remote>

    suspend fun getMyExports(page: Int, size: Int): Result<PagedResponseDto<ExportJob>, DataError.Remote>

    suspend fun getExport(exportId: String): Result<ExportJob, DataError.Remote>

    suspend fun downloadExport(exportId: String): Result<ByteArray, DataError.Remote>

    suspend fun deleteExport(exportId: String): Result<String, DataError.Remote>

}

package com.yehorsk.medical_platform_mobile.feature.medical.data.service

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.UPLOAD_REQUEST_TIMEOUT_MILLIS
import com.yehorsk.medical_platform_mobile.core.data.network.UPLOAD_SOCKET_TIMEOUT_MILLIS
import com.yehorsk.medical_platform_mobile.core.data.network.get
import com.yehorsk.medical_platform_mobile.core.data.network.delete
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import io.ktor.client.plugins.timeout
import com.yehorsk.medical_platform_mobile.core.data.network.post
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordDetailsDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toMedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import io.ktor.http.encodeURLPathPart
import com.yehorsk.medical_platform_mobile.core.data.network.postMultipart
import com.yehorsk.medical_platform_mobile.core.data.network.put
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.CorrectMedicalRecordRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.MarkEnteredInErrorRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordVersionDetailsDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordVersionDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toCorrectMedicalRecordRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toMedicalRecordVersion
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toMedicalRecordVersionDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordCorrection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersionDetails
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.SearchMedicalRecordsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.CreateMedicalRecordResponseDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.MedicalRecordSummaryDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toCreateMedicalRecordRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toCreatedMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toMedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toSearchMedicalRecordsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.CreatedMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.NewMedicalRecord
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.UploadFile
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.SearchAttachmentsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.PatientAttachmentDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toPatientAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toSearchAttachmentsRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.CreateExportRequestDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.ExportJobResponseDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.mappers.toExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.InputProvider
import io.ktor.client.request.forms.formData
import io.ktor.http.ContentDisposition
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.quote
import kotlinx.io.buffered
import kotlinx.serialization.json.Json

class MedicalRecordServiceImpl(
    private val httpClient: HttpClient
): MedicalRecordService {

    private val json = Json { encodeDefaults = true }

    override suspend fun createMedicalRecord(
        record: NewMedicalRecord,
        files: List<UploadFile>
    ): Result<CreatedMedicalRecord, DataError.Remote> {
        val data = json.encodeToString(record.toCreateMedicalRecordRequestDto())
        val parts = formData {
            append(
                key = "data",
                value = data,
                headers = Headers.build {
                    append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                }
            )
            files.forEach { file ->
                append(
                    key = "files",
                    value = InputProvider(file.sizeBytes) { file.openSource().buffered() },
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, file.contentType)
                        append(
                            HttpHeaders.ContentDisposition,
                            "${ContentDisposition.Parameters.FileName}=${file.name.toSafeFilename().quote()}"
                        )
                    }
                )
            }
        }
        return httpClient
            .postMultipart<CreateMedicalRecordResponseDto>(
                route = "/medical-records",
                parts = parts
            )
            .map { it.toCreatedMedicalRecord() }
    }

    override suspend fun searchMedicalRecords(
        filter: MedicalRecordsFilter,
        patientId: String?,
        page: Int,
        size: Int
    ): Result<PagedResponseDto<MedicalRecordSummary>, DataError.Remote> {
        return httpClient.post<SearchMedicalRecordsRequestDto, PagedResponseDto<MedicalRecordSummaryDto>>(
            route = "/medical-records/search",
            body = filter.toSearchMedicalRecordsRequestDto(patientId = patientId),
            queryParams = mapOf(
                "page" to page.coerceAtLeast(0),
                "size" to size.coerceIn(1, 200)
            )
        ).map { paged ->
            PagedResponseDto(
                content = paged.content.map { it.toMedicalRecordSummary() },
                page = paged.page,
                size = paged.size,
                hasNext = paged.hasNext,
                totalElements = paged.totalElements,
                totalPages = paged.totalPages
            )
        }
    }

    override suspend fun searchAttachments(
        filter: AttachmentsFilter,
        patientId: String?,
        page: Int,
        size: Int
    ): Result<PagedResponseDto<PatientAttachment>, DataError.Remote> {
        return httpClient.post<SearchAttachmentsRequestDto, PagedResponseDto<PatientAttachmentDto>>(
            route = "/medical-records/attachments/search",
            body = filter.toSearchAttachmentsRequestDto(patientId = patientId),
            queryParams = mapOf(
                "page" to page.coerceAtLeast(0),
                "size" to size.coerceIn(1, 200)
            )
        ).map { paged ->
            PagedResponseDto(
                content = paged.content.map { it.toPatientAttachment() },
                page = paged.page,
                size = paged.size,
                hasNext = paged.hasNext,
                totalElements = paged.totalElements,
                totalPages = paged.totalPages
            )
        }
    }

    override suspend fun getMedicalRecord(recordId: String): Result<MedicalRecordDetails, DataError.Remote> {
        return httpClient
            .get<MedicalRecordDetailsDto>(route = "/medical-records/${recordId.encodeURLPathPart()}")
            .map { it.toMedicalRecordDetails() }
    }

    override suspend fun correctMedicalRecord(
        recordId: String,
        correction: MedicalRecordCorrection
    ): Result<String, DataError.Remote> {
        return httpClient
            .put<CorrectMedicalRecordRequestDto, ApiResponseDto>(
                route = "/medical-records/${recordId.encodeURLPathPart()}",
                body = correction.toCorrectMedicalRecordRequestDto()
            )
            .map { it.message }
    }

    override suspend fun markEnteredInError(
        recordId: String,
        reason: String,
        expectedVersion: Int
    ): Result<String, DataError.Remote> {
        return httpClient
            .post<MarkEnteredInErrorRequestDto, ApiResponseDto>(
                route = "/medical-records/${recordId.encodeURLPathPart()}/entered-in-error",
                body = MarkEnteredInErrorRequestDto(reason = reason.trim(), expectedVersion = expectedVersion)
            )
            .map { it.message }
    }

    override suspend fun getMedicalRecordVersions(
        recordId: String
    ): Result<List<MedicalRecordVersion>, DataError.Remote> {
        return httpClient
            .get<ApiResponseWithData<List<MedicalRecordVersionDto>>>(
                route = "/medical-records/${recordId.encodeURLPathPart()}/versions"
            )
            .map { response -> response.data.map { it.toMedicalRecordVersion() } }
    }

    override suspend fun getMedicalRecordVersion(
        recordId: String,
        number: Int
    ): Result<MedicalRecordVersionDetails, DataError.Remote> {
        return httpClient
            .get<ApiResponseWithData<MedicalRecordVersionDetailsDto>>(
                route = "/medical-records/${recordId.encodeURLPathPart()}/versions/$number"
            )
            .map { it.data.toMedicalRecordVersionDetails() }
    }

    override suspend fun downloadAttachment(
        recordId: String,
        attachmentId: String
    ): Result<ByteArray, DataError.Remote> {
        return httpClient.get<ByteArray>(
            route = "/medical-records/${recordId.encodeURLPathPart()}/attachments/${attachmentId.encodeURLPathPart()}"
        ) {
            timeout {
                requestTimeoutMillis = UPLOAD_REQUEST_TIMEOUT_MILLIS
                socketTimeoutMillis = UPLOAD_SOCKET_TIMEOUT_MILLIS
            }
        }
    }

    override suspend fun requestExport(recordId: String): Result<ExportJob, DataError.Remote> {
        return httpClient
            .post<CreateExportRequestDto, ApiResponseWithData<ExportJobResponseDto>>(
                route = "/exports",
                body = CreateExportRequestDto(recordId = recordId)
            )
            .map { it.data.toExportJob() }
    }

    override suspend fun getMyExports(page: Int, size: Int): Result<PagedResponseDto<ExportJob>, DataError.Remote> {
        return httpClient.get<ApiResponseWithData<PagedResponseDto<ExportJobResponseDto>>>(
            route = "/exports",
            queryParams = mapOf(
                "page" to page.coerceAtLeast(0),
                "size" to size.coerceIn(1, 100)
            )
        ).map { response ->
            val paged = response.data
            PagedResponseDto(
                content = paged.content.map { it.toExportJob() },
                page = paged.page,
                size = paged.size,
                hasNext = paged.hasNext,
                totalElements = paged.totalElements,
                totalPages = paged.totalPages
            )
        }
    }

    override suspend fun getExport(exportId: String): Result<ExportJob, DataError.Remote> {
        return httpClient
            .get<ApiResponseWithData<ExportJobResponseDto>>(route = "/exports/${exportId.encodeURLPathPart()}")
            .map { it.data.toExportJob() }
    }

    override suspend fun downloadExport(exportId: String): Result<ByteArray, DataError.Remote> {
        return httpClient.get<ByteArray>(route = "/exports/${exportId.encodeURLPathPart()}/file") {
            timeout {
                requestTimeoutMillis = UPLOAD_REQUEST_TIMEOUT_MILLIS
                socketTimeoutMillis = UPLOAD_SOCKET_TIMEOUT_MILLIS
            }
        }
    }

    override suspend fun deleteExport(exportId: String): Result<String, DataError.Remote> {
        return httpClient
            .delete<ApiResponseDto>(route = "/exports/${exportId.encodeURLPathPart()}")
            .map { it.message }
    }

     private fun String.toSafeFilename(): String =
        map { if (it.isISOControl()) '_' else it }.joinToString("").ifBlank { "file" }
}

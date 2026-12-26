package com.yehorsk.medical_platform_mobile.core.data.network.service

import com.yehorsk.medical_platform_mobile.core.data.mappers.toDoctorSummary
import com.yehorsk.medical_platform_mobile.core.data.mappers.toDoctorDetailsResponse
import com.yehorsk.medical_platform_mobile.core.data.mappers.toGetDoctorsWithFilterDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.request.GetDoctorsWithFilterDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.DoctorDetailsResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.DoctorSummaryDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.get
import com.yehorsk.medical_platform_mobile.core.data.network.post
import com.yehorsk.medical_platform_mobile.core.domain.model.DoctorSummary
import com.yehorsk.medical_platform_mobile.core.domain.model.DoctorDetailsResponse
import com.yehorsk.medical_platform_mobile.core.domain.service.DoctorService
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.viewmodel.GetDoctorsWithFilter
import io.ktor.client.HttpClient
import io.ktor.http.encodeURLPathPart

class DoctorServiceImpl(
    private val httpClient: HttpClient
): DoctorService {

    override suspend fun getDoctors(request:  GetDoctorsWithFilter, page: Int, size: Int): Result<PagedResponseDto<DoctorSummary>, DataError.Remote> {
        return httpClient.post<GetDoctorsWithFilterDto, PagedResponseDto<DoctorSummaryDto>>(
            body = request.toGetDoctorsWithFilterDto(),
            route = "/doctors/search",
            queryParams = mapOf(
                "page" to page,
                "size" to size
            )
        ).map { response ->
            PagedResponseDto(
                content = response.content.map { it.toDoctorSummary() },
                page = response.page,
                size = response.size,
                totalElements = response.totalElements,
                totalPages = response.totalPages,
                hasNext = response.hasNext
            )
        }
    }

    override suspend fun getDoctorById(id: String): Result<ApiResponseWithData<DoctorDetailsResponse>, DataError.Remote> {
        return httpClient.get<ApiResponseWithData<DoctorDetailsResponseDto>>(
            route = "/doctors/get-doctor",
            queryParams = mapOf(
                "doctorId" to id
            )
        ).map { response ->
            ApiResponseWithData(
                data = response.data.toDoctorDetailsResponse(),
                message = response.message
            )
        }
    }

    override suspend fun setMySpecialization(specializationId: String): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post<Unit, ApiResponseDto>(
            route = "/doctors/specializations/${specializationId.encodeURLPathPart()}",
            body = Unit
        )
    }

}
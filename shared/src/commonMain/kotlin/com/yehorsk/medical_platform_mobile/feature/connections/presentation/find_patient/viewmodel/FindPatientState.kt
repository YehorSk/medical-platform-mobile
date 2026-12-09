package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel

import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.request.GetMyPatientsWithFilter
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.MyPatientSummary

data class FindPatientState(
    val isLoading: Boolean = false,
    val isConnected: Boolean = true,
    val patients: List<MyPatientSummary> = listOf(),
    val showFilterSheet: Boolean = false,
    val filter: GetMyPatientsWithFilter = GetMyPatientsWithFilter(),
    val filterDraft: GetMyPatientsWithFilter = GetMyPatientsWithFilter()
) {
    val isFiltering: Boolean
        get() = filter.isActive || filter.search.isNotBlank()
}

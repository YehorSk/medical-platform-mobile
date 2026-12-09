package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import kotlinx.datetime.LocalDate

sealed interface FindPatientAction {
    data class OnPatientClicked(val id: String): FindPatientAction
    data class OnSearchTextChanged(val value: String): FindPatientAction
    data object OnFiltersClicked: FindPatientAction
    data object OnDismissFilters: FindPatientAction
    data class OnGenderClicked(val gender: Gender): FindPatientAction
    data class OnBloodTypeClicked(val bloodType: BloodType): FindPatientAction
    data class OnBornFromChanged(val date: LocalDate?): FindPatientAction
    data class OnBornToChanged(val date: LocalDate?): FindPatientAction
    data class OnSortDirectionChanged(val direction: SortDirection): FindPatientAction
    data object OnClearFiltersClicked: FindPatientAction
    data object OnApplyFiltersClicked: FindPatientAction
}

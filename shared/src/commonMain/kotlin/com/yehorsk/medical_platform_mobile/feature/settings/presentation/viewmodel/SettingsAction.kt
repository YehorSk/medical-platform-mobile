package com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.Specialization

sealed interface SettingsAction {

    data class UpdateFirstName(val value: String): SettingsAction

    data class UpdateSecondName(val value: String): SettingsAction

    data class UpdateTitle(val value: String): SettingsAction

    data class UpdatePhone(val value: String): SettingsAction

    data class UpdateAddress(val value: String): SettingsAction

    data class UpdateEmergencyContactName(val value: String): SettingsAction

    data class UpdateEmergencyContactPhone(val value: String): SettingsAction

    data class UpdateSpecialization(val value: Specialization): SettingsAction

    data object OnDoctorProfileOpened: SettingsAction

    data object OnSaveDataClicked: SettingsAction

    data object OnGoBackClicked: SettingsAction

    data object GoToProfileScreen: SettingsAction

    data object GoToUpdatePwdScreen: SettingsAction

    data object OnLogoutClicked: SettingsAction

    data object GoToMyScheduleClicked: SettingsAction

    data object GoToAccountActivityClicked: SettingsAction

    data object GoToDevicesClicked: SettingsAction

    data object GoToLanguageClicked: SettingsAction

    data object ShowLogoutConfirmationDialog: SettingsAction

    data object HideLogoutConfirmationDialog: SettingsAction

}
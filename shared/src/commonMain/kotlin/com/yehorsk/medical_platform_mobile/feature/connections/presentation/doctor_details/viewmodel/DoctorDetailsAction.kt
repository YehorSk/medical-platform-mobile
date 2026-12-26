package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel

sealed interface DoctorDetailsAction {

    data class OnGetDoctorById(val id: String): DoctorDetailsAction

    data object GoBackClicked: DoctorDetailsAction

    data object OnGrantAccessClicked: DoctorDetailsAction

    data object OnOpenChatClicked: DoctorDetailsAction

    data object OnRevokeAccessClicked: DoctorDetailsAction

    data object OnBookAppointmentClicked: DoctorDetailsAction

    data object ShowConfirmationDialog: DoctorDetailsAction

    data object HideConfirmationDialog: DoctorDetailsAction

    data object ShowRevokeConfirmationDialog: DoctorDetailsAction

    data object HideRevokeConfirmationDialog: DoctorDetailsAction



}
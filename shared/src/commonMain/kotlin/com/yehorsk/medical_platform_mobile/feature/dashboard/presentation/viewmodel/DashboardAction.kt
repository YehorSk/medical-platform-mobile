package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

sealed interface DashboardAction {

    data object OnNavigateToDoctorsScreen: DashboardAction

    data object OnNavigateToChatScreen: DashboardAction

    data object OnNavigateToAppointmentsScreen: DashboardAction

    data object OnNavigateToNotifications: DashboardAction

    data class OnConversationClick(val conversationId: String): DashboardAction

    data class OnAppointmentClick(val appointmentId: String): DashboardAction

    data object OnNavigateToMedicalRecords: DashboardAction

    data class OnMedicalRecordClick(val recordId: String): DashboardAction

    data object OnAcceptTerms: DashboardAction

    data object OnDismissTermsDialog: DashboardAction

    data object OnReadTermsClicked: DashboardAction

    data object OnReviewTermsClicked: DashboardAction

}

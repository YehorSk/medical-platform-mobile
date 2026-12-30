package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.util.UiText

data class DashboardState(
    val user: User ?= null,
    val isLoading: Boolean = false,
    val authData: AuthData? = null,
    val recentConversations: List<Conversation> = emptyList(),
    val isLoadingConversations: Boolean = false,
    val appointmentRequests: List<Appointment> = emptyList(),
    val appointmentRequestsCount: Int = 0,
    val todayAppointments: List<Appointment> = emptyList(),
    val upcomingAppointments: List<Appointment> = emptyList(),
    val isLoadingAppointments: Boolean = false,
    val appointmentsError: UiText? = null,
    val latestRecords: List<MedicalRecordSummary> = emptyList(),
    val isLoadingRecords: Boolean = false,
    val recordsError: UiText? = null,
    val unreadNotificationCount: Int = 0,
    val needsTermsAcceptance: Boolean = false,
    val showTermsDialog: Boolean = false,
    val isAcceptingTerms: Boolean = false
)

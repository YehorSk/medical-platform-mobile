package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation

data class DashboardState(
    val user: User ?= null,
    val isLoading: Boolean = false,
    val authData: AuthData? = null,
    val recentConversations: List<Conversation> = emptyList(),
    val isLoadingConversations: Boolean = false,
    val upcomingAppointments: List<Appointment> = emptyList(),
    val isLoadingAppointments: Boolean = false,
    val unreadNotificationCount: Int = 0,
    val needsTermsAcceptance: Boolean = false,
    val showTermsDialog: Boolean = false,
    val isAcceptingTerms: Boolean = false
)

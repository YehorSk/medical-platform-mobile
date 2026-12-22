package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.AppointmentService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentStatus
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Message
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ConversationService
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Instant

class DashboardViewModel(
    private val sessionStorage: SessionStorage,
    private val conversationService: ConversationService,
    private val appointmentService: AppointmentService,
    private val connectionClient: ChatConnectionClient,
    private val notificationRepository: NotificationRepository,
    private val authService: AuthService,
    private val logger: MainLogger
): ViewModel() {

    private var authJob: Job? = null
    private var conversationsJob: Job? = null
    private var appointmentsJob: Job? = null
    private var notificationsJob: Job? = null
    private var termsJob: Job? = null
    private var isTermsDialogDismissed = false

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState = _uiState
        .onStart { observeAuthData() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DashboardState()
        )

    init {
        observeIncomingMessages()
        observeUnreadNotifications()
    }

    fun onAction(action: DashboardAction) {
        when (action) {
            DashboardAction.OnAcceptTerms -> acceptTerms()
            DashboardAction.OnDismissTermsDialog -> {
                isTermsDialogDismissed = true
                _uiState.update { it.copy(showTermsDialog = false) }
            }
            DashboardAction.OnReviewTermsClicked -> {
                isTermsDialogDismissed = false
                _uiState.update { it.copy(showTermsDialog = true) }
            }
            else -> Unit
        }
    }

    fun onResume() {
        loadRecentConversations()
        loadUpcomingAppointments()
        refreshNotifications()
        checkTermsAccepted()
    }

    private fun checkTermsAccepted() {
        if (termsJob?.isActive == true) return
        termsJob = viewModelScope.launch {
            authService
                .me()
                .onSuccess { response ->
                    saveTermsAccepted(response.data)
                    _uiState.update {
                        it.copy(
                            needsTermsAcceptance = !response.data.termsAccepted,
                            showTermsDialog = !response.data.termsAccepted && !isTermsDialogDismissed
                        )
                    }
                }
                .onFailure { error -> logger.debug("Dashboard user refresh failed -> $error") }
        }
    }

    private fun acceptTerms() {
        if (_uiState.value.isAcceptingTerms) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAcceptingTerms = true) }
            authService
                .acceptTerms()
                .onSuccess { response ->
                    saveTermsAccepted(response.data)
                    _uiState.update {
                        it.copy(
                            isAcceptingTerms = false,
                            needsTermsAcceptance = !response.data.termsAccepted,
                            showTermsDialog = !response.data.termsAccepted
                        )
                    }
                    SnackbarController.sendEvent(SnackbarEvent(message = response.message))
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isAcceptingTerms = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private suspend fun saveTermsAccepted(user: User) {
        val current = sessionStorage.observeAuthData().firstOrNull() ?: return
        if (current.user.termsAccepted == user.termsAccepted) return
        val updated = current.copy(user = current.user.copy(termsAccepted = user.termsAccepted))
        sessionStorage.setAuthData(updated.toAuthDataDto())
    }

    private fun refreshNotifications() {
        if (notificationsJob?.isActive == true) return
        notificationsJob = viewModelScope.launch {
            notificationRepository
                .refresh()
                .onFailure { error -> logger.debug("Dashboard notifications refresh failed -> $error") }
        }
    }

    private fun observeAuthData() {
        if (authJob?.isActive == true) return
        authJob = sessionStorage
            .observeAuthData()
            .onEach { authData ->
                _uiState.update {
                    it.copy(
                        user = authData?.user ?: it.user,
                        authData = authData
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadRecentConversations() {
        if (conversationsJob?.isActive == true) return
        conversationsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingConversations = true) }
            conversationService
                .getAllConversations()
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            recentConversations = response.data.newestFirst().take(RECENT_CONVERSATIONS_COUNT),
                            isLoadingConversations = false
                        )
                    }
                }
                .onFailure { error ->
                    logger.debug("Dashboard conversations failed -> $error")
                    _uiState.update { it.copy(isLoadingConversations = false) }
                }
        }
    }

    private fun loadUpcomingAppointments() {
        if (appointmentsJob?.isActive == true) return
        appointmentsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAppointments = true) }
            appointmentService
                .getMyAppointments(
                    filter = AppointmentsFilter(
                        upcoming = true,
                        statuses = setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)
                    ),
                    page = 0,
                    size = UPCOMING_APPOINTMENTS_COUNT
                )
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            upcomingAppointments = response.content,
                            isLoadingAppointments = false
                        )
                    }
                }
                .onFailure { error ->
                    logger.debug("Dashboard appointments failed -> $error")
                    _uiState.update { it.copy(isLoadingAppointments = false) }
                }
        }
    }

    private fun observeIncomingMessages() {
        connectionClient.chatMessages
            .onEach { message ->
                val isKnown = _uiState.value.recentConversations.any { it.id == message.conversationId }
                if (!isKnown) {
                    loadRecentConversations()
                    return@onEach
                }
                _uiState.update { state ->
                    state.copy(recentConversations = state.recentConversations.withNewMessage(message))
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeUnreadNotifications() {
        notificationRepository
            .observeUnreadCount()
            .onEach { count -> _uiState.update { it.copy(unreadNotificationCount = count) } }
            .launchIn(viewModelScope)
    }

    private fun List<Conversation>.withNewMessage(message: Message): List<Conversation> {
        val conversation = first { it.id == message.conversationId }
        val previous = conversation.lastMessage
        if (previous != null && (previous.id == message.id || previous.createdAt > message.createdAt)) {
            return this
        }
        val updated = conversation.copy(lastMessage = message, lastMessageAt = message.createdAt)
        return (listOf(updated) + filter { it.id != message.conversationId }).take(RECENT_CONVERSATIONS_COUNT)
    }

    private fun List<Conversation>.newestFirst(): List<Conversation> =
        sortedByDescending { it.lastMessageAt ?: it.lastMessage?.createdAt ?: Instant.DISTANT_PAST }

    companion object {
        const val RECENT_CONVERSATIONS_COUNT = 3
        const val UPCOMING_APPOINTMENTS_COUNT = 3
    }

}

package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.AppointmentService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Message
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ConversationService
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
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
    private val logger: MainLogger
): ViewModel() {

    private var authJob: Job? = null
    private var conversationsJob: Job? = null
    private var appointmentsJob: Job? = null
    private var notificationsJob: Job? = null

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

    fun onAction(action: DashboardAction) = null

    // Called on every ON_RESUME (first show and each return), so the blocks stay fresh
    fun onResume() {
        loadRecentConversations()
        loadUpcomingAppointments()
        refreshNotifications()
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
                    filter = AppointmentsFilter(upcoming = true),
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

    // New messages (including our own echo) move their conversation to the top with a fresh preview
    private fun observeIncomingMessages() {
        connectionClient.chatMessages
            .onEach { message ->
                val isKnown = _uiState.value.recentConversations.any { it.id == message.conversationId }
                if (!isKnown) {
                    // Outside the top few, so refetch to get it with its details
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
        // Ignore duplicates and messages older than the current preview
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

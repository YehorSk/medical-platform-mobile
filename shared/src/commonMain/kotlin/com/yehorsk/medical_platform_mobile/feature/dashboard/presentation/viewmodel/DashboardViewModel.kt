package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.setTermsAccepted
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.fold
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.AppointmentService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentStatus
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Conversation
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Message
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ConversationService
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class DashboardViewModel(
    private val sessionStorage: SessionStorage,
    private val conversationService: ConversationService,
    private val appointmentService: AppointmentService,
    private val medicalRecordService: MedicalRecordService,
    private val connectionClient: ChatConnectionClient,
    private val notificationRepository: NotificationRepository,
    private val authService: AuthService,
    private val logger: MainLogger
): ViewModel() {

    private var authJob: Job? = null
    private var conversationsJob: Job? = null
    private var appointmentsJob: Job? = null
    private var recordsJob: Job? = null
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

    fun onResume(role: UserRole) {
        loadRecentConversations()
        when (role) {
            UserRole.DOCTOR -> loadDoctorAppointments()
            UserRole.PATIENT -> {
                loadPatientAppointments()
                loadLatestRecords()
            }
        }
        refreshNotifications()
        checkTermsAccepted()
    }

    private fun checkTermsAccepted() {
        if (termsJob?.isActive == true) return
        termsJob = viewModelScope.launch {
            authService
                .me()
                .onSuccess { response ->
                    sessionStorage.setTermsAccepted(response.data.termsAccepted)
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
                    sessionStorage.setTermsAccepted(response.data.termsAccepted)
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

    private fun loadPatientAppointments() {
        if (appointmentsJob?.isActive == true) return
        appointmentsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAppointments = true) }
            getAppointments(
                filter = AppointmentsFilter(
                    upcoming = true,
                    statuses = setOf(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED),
                    sortDirection = SortDirection.ASC
                ),
                size = UPCOMING_APPOINTMENTS_COUNT
            )
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            upcomingAppointments = response.content,
                            isLoadingAppointments = false,
                            appointmentsError = null
                        )
                    }
                }
                .onFailure(::onAppointmentsFailed)
        }
    }

    private fun loadLatestRecords() {
        if (recordsJob?.isActive == true) return
        recordsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRecords = true) }
            medicalRecordService
                .searchMedicalRecords(
                    filter = MedicalRecordsFilter(),
                    patientId = null,
                    page = 0,
                    size = LATEST_RECORDS_COUNT
                )
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            latestRecords = response.content,
                            isLoadingRecords = false,
                            recordsError = null
                        )
                    }
                }
                .onFailure { error ->
                    logger.debug("Dashboard medical records failed -> $error")
                    _uiState.update {
                        it.copy(
                            isLoadingRecords = false,
                            recordsError = error.toUiText()
                        )
                    }
                }
        }
    }

    private fun loadDoctorAppointments() {
        if (appointmentsJob?.isActive == true) return
        appointmentsJob = viewModelScope.launch {
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            _uiState.update { state ->
                state.copy(
                    isLoadingAppointments = true,
                    todayAppointments = state.todayAppointments.filter { it.date == today }
                )
            }
            val (requestsResult, todayResult, upcomingResult) = awaitAll(
                async {
                    getAppointments(
                        filter = AppointmentsFilter(
                            statuses = setOf(AppointmentStatus.PENDING),
                            upcoming = true,
                            sortDirection = SortDirection.ASC
                        ),
                        size = APPOINTMENT_REQUESTS_COUNT
                    )
                },
                async {
                    getAppointments(
                        filter = AppointmentsFilter(
                            statuses = setOf(AppointmentStatus.CONFIRMED),
                            from = today,
                            to = today,
                            sortDirection = SortDirection.ASC
                        ),
                        size = TODAY_APPOINTMENTS_COUNT
                    )
                },
                async {
                    getAppointments(
                        filter = AppointmentsFilter(
                            statuses = setOf(AppointmentStatus.CONFIRMED),
                            from = today.plus(1, DateTimeUnit.DAY),
                            sortDirection = SortDirection.ASC
                        ),
                        size = UPCOMING_APPOINTMENTS_COUNT
                    )
                }
            )
            val requests = requestsResult.fold({ it }, { return@launch onAppointmentsFailed(it) })
            val todays = todayResult.fold({ it }, { return@launch onAppointmentsFailed(it) })
            val upcoming = upcomingResult.fold({ it }, { return@launch onAppointmentsFailed(it) })
            _uiState.update {
                it.copy(
                    appointmentRequests = requests.content,
                    appointmentRequestsCount = requests.totalElements?.toInt() ?: requests.content.size,
                    todayAppointments = todays.content,
                    upcomingAppointments = upcoming.content,
                    isLoadingAppointments = false,
                    appointmentsError = null
                )
            }
        }
    }

    private suspend fun getAppointments(filter: AppointmentsFilter, size: Int) =
        appointmentService.getMyAppointments(filter = filter, page = 0, size = size)

    private fun onAppointmentsFailed(error: DataError.Remote) {
        logger.debug("Dashboard appointments failed -> $error")
        _uiState.update {
            it.copy(
                isLoadingAppointments = false,
                appointmentsError = error.toUiText()
            )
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
        filter { it.lastMessage != null }
            .sortedByDescending { it.lastMessageAt ?: it.lastMessage?.createdAt ?: Instant.DISTANT_PAST }

    companion object {
        const val RECENT_CONVERSATIONS_COUNT = 3
        const val UPCOMING_APPOINTMENTS_COUNT = 3
        const val APPOINTMENT_REQUESTS_COUNT = 3
        const val TODAY_APPOINTMENTS_COUNT = 50
        const val LATEST_RECORDS_COUNT = 3
    }

}

package com.yehorsk.medical_platform_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage

class MainViewModel(
    private val sessionStorage: SessionStorage,
    private val authService: AuthService,
    private val appLockManager: AppLockManager,
    private val notificationRepository: NotificationRepository,
    private val connectionClient: ChatConnectionClient,
    private val settingsStorage: SettingsStorage
): ViewModel() {

    private val eventChannel = Channel<MainEvent>()
    val events = eventChannel.receiveAsFlow()

    private var hasLoadedInitialData = false

    private val _uiState = MutableStateFlow(MainState())
    val uiState = _uiState
        .onStart {
            if(!hasLoadedInitialData){
                observeAuthData()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MainState()
        )

    init {
        viewModelScope.launch {
            val authInfo = sessionStorage.observeAuthData().firstOrNull()
            _uiState.update { it.copy(
                isCheckingAuth = false,
                isLoggedIn = authInfo != null,
                userId = authInfo?.user?.id,
                userRole = authInfo?.user?.getUserRole()
            ) }
        }

        settingsStorage
            .observeLanguage()
            .onEach { language -> _uiState.update { it.copy(language = language) } }
            .launchIn(viewModelScope)

        appLockManager.lockEvents
            .onEach {
                val userId = _uiState.value.userId
                val userRole = _uiState.value.userRole
                if (userId != null && userRole != null) {
                    eventChannel.send(MainEvent.OnAppLocked(userId, userRole))
                }
            }
            .launchIn(viewModelScope)

        notificationRepository
            .observeUnreadMessageCount()
            .onEach { count -> _uiState.update { it.copy(unreadMessageCount = count) } }
            .launchIn(viewModelScope)

        connectionClient.chatMessages
            .filter { it.sender.userId != _uiState.value.userId }
            .onEach { notificationRepository.refresh() }
            .launchIn(viewModelScope)
    }

    private var previousRefreshToken: String? = null

    fun observeAuthData() {
        sessionStorage
            .observeAuthData()
            .onEach { authData ->
                val currentRefreshToken = authData?.refreshToken
                val isSessionExpired = previousRefreshToken != null && currentRefreshToken == null
                if(isSessionExpired){
                    sessionStorage.clearAuthData()
                    _uiState.update {
                        it.copy(
                            isLoggedIn = false
                        )
                    }
                    eventChannel.send(MainEvent.OnSessionExpired)
                }
                authData?.let { data ->
                    _uiState.update {
                        it.copy(
                            isLoggedIn = true,
                            userRole = data.user.getUserRole(),
                            userId = data.user.id
                        )
                    }
                }
                previousRefreshToken = currentRefreshToken
            }
            .launchIn(viewModelScope)
    }

}
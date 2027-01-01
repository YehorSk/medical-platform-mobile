package com.yehorsk.medical_platform_mobile

import com.yehorsk.medical_platform_mobile.core.domain.repository.setTermsAccepted
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage

class MainViewModel(
    private val sessionStorage: SessionStorage,
    private val authService: AuthService,
    private val notificationRepository: NotificationRepository,
    private val connectionClient: ChatConnectionClient,
    private val settingsStorage: SettingsStorage
): ViewModel() {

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

        notificationRepository
            .observeUnreadMessageCount()
            .onEach { count -> _uiState.update { it.copy(unreadMessageCount = count) } }
            .launchIn(viewModelScope)

        connectionClient.chatMessages
            .filter { it.sender.userId != _uiState.value.userId }
            .onEach { notificationRepository.refreshNewest() }
            .launchIn(viewModelScope)
    }

    fun checkSession() {
        viewModelScope.launch {
            if (sessionStorage.getRefreshToken() == null) return@launch
            authService
                .me()
                .onSuccess { response ->
                    if (response.data.termsAccepted) sessionStorage.setTermsAccepted(true)
                }
        }
    }

    fun observeAuthData() {
        sessionStorage
            .observeAuthData()
            .onEach { authData ->
                _uiState.update {
                    if (authData == null) {
                        it.copy(isLoggedIn = false)
                    } else {
                        it.copy(
                            isLoggedIn = true,
                            userRole = authData.user.getUserRole(),
                            userId = authData.user.id
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

}
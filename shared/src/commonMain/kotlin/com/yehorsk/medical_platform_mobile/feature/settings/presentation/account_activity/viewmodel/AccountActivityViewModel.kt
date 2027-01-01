package com.yehorsk.medical_platform_mobile.feature.settings.presentation.account_activity.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.paging.pagingFlow
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.settings.domain.AccountActivityService
import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.AuthEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class AccountActivityViewModel(
    private val accountActivityService: AccountActivityService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(AccountActivityState())
    val uiState = _uiState.asStateFlow()

    val events: Flow<PagingData<AuthEvent>> = reloadTrigger
        .flatMapLatest {
            pagingFlow(itemId = { it.id }) { page, size ->
                accountActivityService.getMyAuthEvents(page, size)
                    .onFailure { error -> mainLogger.debug("Auth events error: $error") }
            }
        }
        .cachedIn(viewModelScope)

    init {
        observeConnectivity()
    }

    fun onAction(action: AccountActivityAction) {
        when (action) {
            AccountActivityAction.OnGoBackClicked -> {}
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected) reloadTrigger.update { it + 1 }
            }
            .launchIn(viewModelScope)
    }
}

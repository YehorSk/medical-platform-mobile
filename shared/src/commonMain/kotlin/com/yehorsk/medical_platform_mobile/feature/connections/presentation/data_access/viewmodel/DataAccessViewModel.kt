package com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.paging.pagingFlow
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLog
import com.yehorsk.medical_platform_mobile.feature.connections.domain.service.AuditLogService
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
class DataAccessViewModel(
    private val auditLogService: AuditLogService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(DataAccessState())
    val uiState = _uiState.asStateFlow()

    val logs: Flow<PagingData<AuditLog>> = reloadTrigger
        .flatMapLatest {
            pagingFlow(itemId = { it.id }) { page, size ->
                auditLogService.getMyAuditLogs(page, size)
                    .onFailure { error -> mainLogger.debug("Audit logs error: $error") }
            }
        }
        .cachedIn(viewModelScope)

    init {
        observeConnectivity()
    }

    fun onAction(action: DataAccessAction) {
        when (action) {
            DataAccessAction.OnGoBackClicked -> {}
            is DataAccessAction.OnLogClicked -> {}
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

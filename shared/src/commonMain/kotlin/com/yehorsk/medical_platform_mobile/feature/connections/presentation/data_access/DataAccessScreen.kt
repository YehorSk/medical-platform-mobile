package com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultPagedGrid
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultOutcomeBadge
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.DataErrorException
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLog
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common.icon
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common.subtitle
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common.title
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.viewmodel.DataAccessAction
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.viewmodel.DataAccessState
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.viewmodel.DataAccessViewModel
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import kotlinx.coroutines.flow.flowOf
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.audit_empty
import medicalplatformmobile.shared.generated.resources.audit_no_medical_card
import medicalplatformmobile.shared.generated.resources.data_access
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DataAccessScreen(
    modifier: Modifier = Modifier,
    viewModel: DataAccessViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onLogClicked: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val logs = viewModel.logs.collectAsLazyPagingItems()

    DataAccessScreenRoot(
        modifier = modifier,
        state = state,
        logs = logs,
        onAction = { action ->
            when (action) {
                DataAccessAction.OnGoBackClicked -> onGoBackClicked()
                is DataAccessAction.OnLogClicked -> onLogClicked(action.logId)
            }
        }
    )
}

@Composable
fun DataAccessScreenRoot(
    modifier: Modifier = Modifier,
    state: DataAccessState,
    logs: LazyPagingItems<AuditLog>,
    onAction: (DataAccessAction) -> Unit
) {
    val columns = if (currentWindowLayout().isExpanded) 2 else 1
    val loadError = ((logs.loadState.refresh as? LoadState.Error)?.error as? DataErrorException)?.error

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.data_access),
            showGoBackButton = true,
            onGoBackClicked = { onAction(DataAccessAction.OnGoBackClicked) }
        )
        when {
            !state.isConnected -> NoConnectionBanner(modifier = Modifier.fillMaxSize())
            loadError == DataError.Remote.Status.NOT_FOUND ->
                DefaultEmptyState(stringResource(UiRes.string.audit_no_medical_card))
            else -> DefaultPagedGrid(
                items = logs,
                itemId = { it.id },
                emptyText = stringResource(UiRes.string.audit_empty),
                columns = columns
            ) { log ->
                DefaultActivityCard(
                    icon = log.icon(),
                    title = log.title(),
                    details = listOf(log.actor.subtitle()),
                    timestamp = log.createdAt?.toLocalShortDisplay(),
                    highlighted = log.outcome.isWarning,
                    onClick = { onAction(DataAccessAction.OnLogClicked(log.id)) },
                    badges = { DefaultOutcomeBadge(outcome = log.outcome) }
                )
            }
        }
    }
}

@Preview
@Composable
private fun DataAccessScreenRootPreview() {
    AppTheme {
        DataAccessScreenRoot(
            state = DataAccessState(),
            logs = remember { flowOf(PagingData.empty<AuditLog>()) }.collectAsLazyPagingItems(),
            onAction = {}
        )
    }
}

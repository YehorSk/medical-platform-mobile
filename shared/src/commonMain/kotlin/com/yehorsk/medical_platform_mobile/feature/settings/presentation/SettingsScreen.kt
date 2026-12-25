package com.yehorsk.medical_platform_mobile.feature.settings.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsListItem
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsMainHeader
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsScreenEvent
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.util.getRole
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.account_activity
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.do_you_want_to_logout
import medicalplatformmobile.shared.generated.resources.do_you_want_to_logout_desc
import medicalplatformmobile.shared.generated.resources.logout
import medicalplatformmobile.shared.generated.resources.my_schedule
import medicalplatformmobile.shared.generated.resources.settings_account_header
import medicalplatformmobile.shared.generated.resources.settings_change_password
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import medicalplatformmobile.shared.generated.resources.language

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
    navigateToProfilePage: () -> Unit,
    navigateToUpdatePwdPage: () -> Unit,
    navigateToMySchedulePage: () -> Unit = {},
    navigateToAccountActivityPage: () -> Unit,
    navigateToLanguagePage: () -> Unit,
    onLogoutClicked: () -> Unit,
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when(event){
            SettingsScreenEvent.OnLogoutSuccess -> onLogoutClicked()
        }
    }

    SettingsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when(action){
                is SettingsAction.GoToProfileScreen -> {
                    navigateToProfilePage()
                }
                is SettingsAction.GoToUpdatePwdScreen -> {
                    navigateToUpdatePwdPage()
                }
                is SettingsAction.GoToMyScheduleClicked -> {
                    navigateToMySchedulePage()
                }
                is SettingsAction.GoToAccountActivityClicked -> {
                    navigateToAccountActivityPage()
                }
                is SettingsAction.GoToLanguageClicked -> {
                    navigateToLanguagePage()
                }
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun SettingsScreenRoot(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsAction) -> Unit
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        state.user?.let {
            SettingsMainHeader(
                state = state
            )
            SettingsList(
                modifier = Modifier.weight(1f),
                onAction = onAction,
                userRole = getRole(state.user.role)
            )
        }
    }
    if(state.showLogoutConfirmation) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.do_you_want_to_logout),
            description = stringResource(UiRes.string.do_you_want_to_logout_desc),
            confirmButtonText = stringResource(UiRes.string.logout),
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onDismiss = {
                onAction(SettingsAction.HideLogoutConfirmationDialog)
            },
            onCancelClick = {
                onAction(SettingsAction.HideLogoutConfirmationDialog)
            },
            onConfirmClick = {
                onAction(SettingsAction.OnLogoutClicked)
            },
        )
    }
}

@Composable
fun SettingsList(
    modifier: Modifier = Modifier,
    userRole: UserRole,
    onAction: (SettingsAction) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
    ) {
        item {
            SettingsListItem(
                text = stringResource(UiRes.string.settings_account_header),
                onClick = { onAction(SettingsAction.GoToProfileScreen) }
            )
        }
        item {
            SettingsListItem(
                text = stringResource(UiRes.string.settings_change_password),
                onClick = { onAction(SettingsAction.GoToUpdatePwdScreen) }
            )
        }
        item {
            SettingsListItem(
                text = stringResource(UiRes.string.account_activity),
                onClick = { onAction(SettingsAction.GoToAccountActivityClicked) }
            )
        }
        item {
            SettingsListItem(
                text = stringResource(UiRes.string.language),
                onClick = { onAction(SettingsAction.GoToLanguageClicked) }
            )
        }
        if(userRole == UserRole.DOCTOR){
            item {
                SettingsListItem(
                    text = stringResource(UiRes.string.my_schedule),
                    onClick = { onAction(SettingsAction.GoToMyScheduleClicked) }
                )
            }
        }
        item {
            SettingsListItem(
                text = stringResource(UiRes.string.logout),
                onClick = { onAction(SettingsAction.ShowLogoutConfirmationDialog) }
            )
        }
    }
}
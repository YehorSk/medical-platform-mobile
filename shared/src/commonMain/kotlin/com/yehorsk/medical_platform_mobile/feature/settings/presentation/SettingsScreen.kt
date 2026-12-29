package com.yehorsk.medical_platform_mobile.feature.settings.presentation

import medicalplatformmobile.shared.generated.resources.devices_24px
import medicalplatformmobile.shared.generated.resources.your_devices
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsMainHeader
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsMenuItem
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsMenuSection
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsSection
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.util.getRole
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.account_activity
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.do_you_want_to_logout
import medicalplatformmobile.shared.generated.resources.do_you_want_to_logout_desc
import medicalplatformmobile.shared.generated.resources.history_24px
import medicalplatformmobile.shared.generated.resources.language
import medicalplatformmobile.shared.generated.resources.language_24px
import medicalplatformmobile.shared.generated.resources.lock_24px
import medicalplatformmobile.shared.generated.resources.logout
import medicalplatformmobile.shared.generated.resources.logout_24px
import medicalplatformmobile.shared.generated.resources.my_schedule
import medicalplatformmobile.shared.generated.resources.person_24px
import medicalplatformmobile.shared.generated.resources.schedule_24px
import medicalplatformmobile.shared.generated.resources.settings_account_header
import medicalplatformmobile.shared.generated.resources.settings_change_password
import medicalplatformmobile.shared.generated.resources.settings_section_preferences
import medicalplatformmobile.shared.generated.resources.settings_section_profile
import medicalplatformmobile.shared.generated.resources.settings_section_security
import medicalplatformmobile.shared.generated.resources.settings_section_session
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
    navigateToProfilePage: () -> Unit,
    navigateToUpdatePwdPage: () -> Unit,
    navigateToMySchedulePage: () -> Unit = {},
    navigateToAccountActivityPage: () -> Unit,
    navigateToDevicesPage: () -> Unit,
    navigateToLanguagePage: () -> Unit,
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                is SettingsAction.GoToDevicesClicked -> {
                    navigateToDevicesPage()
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
        modifier = modifier.fillMaxSize()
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
    val large = currentWindowLayout().isExpanded
    val sections = remember(userRole) { settingsSections(userRole) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(if (large) 2 else 1),
            modifier = Modifier
                .widthIn(max = 1000.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(if (large) 24.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalItemSpacing = 20.dp
        ) {
            items(sections, key = { it.title.key }) { section ->
                SettingsSection(
                    section = section,
                    onAction = onAction
                )
            }
        }
    }
}

private fun settingsSections(role: UserRole): List<SettingsMenuSection> = listOf(
    SettingsMenuSection(
        title = UiRes.string.settings_section_profile,
        items = buildList {
            add(SettingsMenuItem(UiRes.string.settings_account_header, UiRes.drawable.person_24px, SettingsAction.GoToProfileScreen))
            if (role == UserRole.DOCTOR) {
                add(SettingsMenuItem(UiRes.string.my_schedule, UiRes.drawable.schedule_24px, SettingsAction.GoToMyScheduleClicked))
            }
        }
    ),
    SettingsMenuSection(
        title = UiRes.string.settings_section_security,
        items = listOf(
            SettingsMenuItem(UiRes.string.settings_change_password, UiRes.drawable.lock_24px, SettingsAction.GoToUpdatePwdScreen),
            SettingsMenuItem(UiRes.string.your_devices, UiRes.drawable.devices_24px, SettingsAction.GoToDevicesClicked),
            SettingsMenuItem(UiRes.string.account_activity, UiRes.drawable.history_24px, SettingsAction.GoToAccountActivityClicked)
        )
    ),
    SettingsMenuSection(
        title = UiRes.string.settings_section_preferences,
        items = listOf(
            SettingsMenuItem(UiRes.string.language, UiRes.drawable.language_24px, SettingsAction.GoToLanguageClicked)
        )
    ),
    SettingsMenuSection(
        title = UiRes.string.settings_section_session,
        items = listOf(
            SettingsMenuItem(UiRes.string.logout, UiRes.drawable.logout_24px, SettingsAction.ShowLogoutConfirmationDialog, isDestructive = true)
        )
    )
)

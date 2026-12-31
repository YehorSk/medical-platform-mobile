package com.yehorsk.medical_platform_mobile.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.rememberDiscardChangesGuard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultDropdownTextField
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.util.specializationDisplayName
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.address_input
import medicalplatformmobile.shared.generated.resources.emergency_contact_name_input
import medicalplatformmobile.shared.generated.resources.emergency_contact_phone_input
import medicalplatformmobile.shared.generated.resources.first_name_input
import medicalplatformmobile.shared.generated.resources.health_and_safety_24px
import medicalplatformmobile.shared.generated.resources.last_name_input
import medicalplatformmobile.shared.generated.resources.mail_24px
import medicalplatformmobile.shared.generated.resources.person_24px
import medicalplatformmobile.shared.generated.resources.phone_input
import medicalplatformmobile.shared.generated.resources.profile_section_contact
import medicalplatformmobile.shared.generated.resources.profile_section_emergency
import medicalplatformmobile.shared.generated.resources.profile_section_personal
import medicalplatformmobile.shared.generated.resources.save_btn
import medicalplatformmobile.shared.generated.resources.select_specialization
import medicalplatformmobile.shared.generated.resources.settings_account_header
import medicalplatformmobile.shared.generated.resources.specialization
import medicalplatformmobile.shared.generated.resources.title_input
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val leave = rememberDiscardChangesGuard(
        hasUnsavedChanges = state.hasUnsavedChanges,
        isSaving = state.isLoading,
        onLeave = onGoBackClicked
    )

    LaunchedEffect(state.isDoctor) {
        if (state.isDoctor) {
            viewModel.onAction(SettingsAction.OnDoctorProfileOpened)
        }
    }

    ProfileScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when(action){
                is SettingsAction.OnGoBackClicked -> {
                    leave()
                }
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun ProfileScreenRoot(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsAction) -> Unit
){
    val large = currentWindowLayout().isExpanded

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.settings_account_header),
            showGoBackButton = true,
            onGoBackClicked = { onAction(SettingsAction.OnGoBackClicked) }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1000.dp)
                    .fillMaxWidth()
                    .padding(if (large) 24.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                state.user?.let { ProfileIdentity(user = it) }
                ProfileForm(
                    state = state,
                    large = large,
                    onAction = onAction
                )
            }
        }
    }
}

@Composable
private fun ProfileIdentity(
    user: User
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${user.firstName.take(1)}${user.lastName.take(1)}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "${user.title} ${user.firstName} ${user.lastName}".trim(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileForm(
    state: SettingsState,
    large: Boolean,
    onAction: (SettingsAction) -> Unit
){
    val phoneFocus = remember { FocusRequester() }
    val canSubmit = state.hasUnsavedChanges && !state.isLoading
    val onSubmit = { if (canSubmit) onAction(SettingsAction.OnSaveDataClicked) }

    if (large) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                PersonalDetailsCard(state = state, phoneFocus = phoneFocus, onAction = onAction)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ContactCard(state = state, phoneFocus = phoneFocus, onAction = onAction)
                EmergencyContactCard(state = state, onSubmit = onSubmit, onAction = onAction)
            }
        }
    } else {
        PersonalDetailsCard(state = state, phoneFocus = phoneFocus, onAction = onAction)
        ContactCard(state = state, phoneFocus = phoneFocus, onAction = onAction)
        EmergencyContactCard(state = state, onSubmit = onSubmit, onAction = onAction)
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        DefaultButton(
            modifier = if (large) Modifier.width(240.dp) else Modifier,
            text = stringResource(UiRes.string.save_btn),
            loading = state.isLoading,
            enabled = canSubmit,
            onClick = onSubmit
        )
    }
}

@Composable
private fun PersonalDetailsCard(
    state: SettingsState,
    phoneFocus: FocusRequester,
    onAction: (SettingsAction) -> Unit
) {
    ProfileCard(
        title = stringResource(UiRes.string.profile_section_personal),
        icon = painterResource(UiRes.drawable.person_24px)
    ) {
        DefaultTextField(
            value = state.form.firstName,
            header = stringResource(UiRes.string.first_name_input),
            placeholder = stringResource(UiRes.string.first_name_input),
            onValueChange = { onAction(SettingsAction.UpdateFirstName(it)) },
            imeAction = ImeAction.Next,
            enabled = !state.isLoading
        )
        DefaultTextField(
            value = state.form.lastName,
            header = stringResource(UiRes.string.last_name_input),
            placeholder = stringResource(UiRes.string.last_name_input),
            onValueChange = { onAction(SettingsAction.UpdateSecondName(it)) },
            imeAction = ImeAction.Next,
            enabled = !state.isLoading
        )
        DefaultTextField(
            value = state.form.title,
            header = stringResource(UiRes.string.title_input),
            placeholder = stringResource(UiRes.string.title_input),
            onValueChange = { onAction(SettingsAction.UpdateTitle(it)) },
            imeAction = ImeAction.Next,
            onImeAction = { phoneFocus.requestFocus() },
            enabled = !state.isLoading
        )
        if (state.isDoctor && state.specializations.isNotEmpty()) {
            Column {
                DefaultDropdownTextField(
                    value = state.selectedSpecialization,
                    header = stringResource(UiRes.string.specialization),
                    placeholder = stringResource(UiRes.string.select_specialization),
                    options = state.specializations,
                    optionText = { specializationDisplayName(it.name).asString() },
                    onOptionSelected = { onAction(SettingsAction.UpdateSpecialization(it)) }
                )
            }
        }
    }
}

@Composable
private fun ContactCard(
    state: SettingsState,
    phoneFocus: FocusRequester,
    onAction: (SettingsAction) -> Unit
) {
    ProfileCard(
        title = stringResource(UiRes.string.profile_section_contact),
        icon = painterResource(UiRes.drawable.mail_24px)
    ) {
        DefaultTextField(
            modifier = Modifier.focusRequester(phoneFocus),
            value = state.form.phone,
            header = stringResource(UiRes.string.phone_input),
            placeholder = stringResource(UiRes.string.phone_input),
            onValueChange = { onAction(SettingsAction.UpdatePhone(it)) },
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next,
            enabled = !state.isLoading
        )
        DefaultTextField(
            value = state.form.address,
            header = stringResource(UiRes.string.address_input),
            placeholder = stringResource(UiRes.string.address_input),
            onValueChange = { onAction(SettingsAction.UpdateAddress(it)) },
            imeAction = ImeAction.Next,
            enabled = !state.isLoading
        )
    }
}

@Composable
private fun EmergencyContactCard(
    state: SettingsState,
    onSubmit: () -> Unit,
    onAction: (SettingsAction) -> Unit
) {
    ProfileCard(
        title = stringResource(UiRes.string.profile_section_emergency),
        icon = painterResource(UiRes.drawable.health_and_safety_24px)
    ) {
        DefaultTextField(
            value = state.form.emergencyContactName,
            header = stringResource(UiRes.string.emergency_contact_name_input),
            placeholder = stringResource(UiRes.string.emergency_contact_name_input),
            onValueChange = { onAction(SettingsAction.UpdateEmergencyContactName(it)) },
            imeAction = ImeAction.Next,
            enabled = !state.isLoading
        )
        DefaultTextField(
            value = state.form.emergencyContactPhone,
            header = stringResource(UiRes.string.emergency_contact_phone_input),
            placeholder = stringResource(UiRes.string.emergency_contact_phone_input),
            onValueChange = { onAction(SettingsAction.UpdateEmergencyContactPhone(it)) },
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
            enabled = !state.isLoading
        )
    }
}

@Composable
private fun ProfileCard(
    title: String,
    icon: Painter,
    content: @Composable ColumnScope.() -> Unit
) {
    DefaultContentCard(
        title = title,
        leadingIcon = icon
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}

package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kizitonwose.calendar.core.now
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultAssistChip
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultDatePicker
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultDropdownTextField
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.InsuranceCompany
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.response.MedicalCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardViewModel
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.theme.AppTheme
import kotlinx.datetime.LocalDate
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.blood_type_title
import medicalplatformmobile.shared.generated.resources.calendar_month_24px
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.date_of_birth_title
import medicalplatformmobile.shared.generated.resources.gender_title
import medicalplatformmobile.shared.generated.resources.insurance_policy_member_id
import medicalplatformmobile.shared.generated.resources.insurance_provider
import medicalplatformmobile.shared.generated.resources.insurance_title
import medicalplatformmobile.shared.generated.resources.medical_card
import medicalplatformmobile.shared.generated.resources.please_verify_medical_card
import medicalplatformmobile.shared.generated.resources.save_medical_card
import medicalplatformmobile.shared.generated.resources.save_medical_card_btn
import medicalplatformmobile.shared.generated.resources.select_date
import medicalplatformmobile.shared.generated.resources.shield_24px
import medicalplatformmobile.shared.generated.resources.try_again
import medicalplatformmobile.shared.generated.resources.update_medical_card
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MedicalCardScreen(
    modifier: Modifier = Modifier,
    viewModel: MedicalCardViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MedicalCardScreenRoot(
        modifier = modifier,
        onAction = { action ->
            when(action){
                MedicalCardAction.OnGoBackClicked -> onGoBackClicked()
                else -> viewModel.onAction(action)
            }
        },
        state = uiState
    )
}

@Composable
fun MedicalCardScreenRoot(
    modifier: Modifier = Modifier,
    onAction: (MedicalCardAction) -> Unit,
    state: MedicalCardState
){
    val isExpanded = currentWindowLayout().isExpanded

    val cards = listOf<@Composable (Modifier) -> Unit>(
            { cardModifier ->
                DefaultContentCard(
                    modifier = cardModifier,
                    title = stringResource(UiRes.string.date_of_birth_title),
                    content = {
                        DefaultDatePicker(
                            value = state.form.dateOfBirth,
                            placeholder = stringResource(UiRes.string.select_date),
                            maxDate = LocalDate.now(),
                            onValueChange = { onAction(MedicalCardAction.BirthOfDateChanged(it)) },
                            trailingIcon = painterResource(UiRes.drawable.calendar_month_24px)
                        )
                    }
                )
            },
            { cardModifier ->
                DefaultContentCard(
                    modifier = cardModifier,
                    title = stringResource(UiRes.string.gender_title),
                    content = {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            maxItemsInEachRow = if (isExpanded) 3 else 2,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Gender.entries.forEach { type ->
                                DefaultAssistChip(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    textStyle = MaterialTheme.typography.labelLarge,
                                    label = type.toDisplayName().asString(),
                                    isSelected = state.form.gender == type,
                                    onClick = {
                                        onAction(MedicalCardAction.GenderSelected(type))
                                    }
                                )
                            }
                        }
                    }
                )
            },
            { cardModifier ->
                DefaultContentCard(
                    modifier = cardModifier,
                    title = stringResource(UiRes.string.blood_type_title),
                    content = {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            maxItemsInEachRow = 4,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BloodType.entries.dropLast(1).forEach { type ->
                                DefaultAssistChip(
                                    modifier = Modifier
                                        .weight(1f),
                                    textStyle = MaterialTheme.typography.labelLarge,
                                    label = type.toDisplayName().asString(),
                                    isSelected = state.form.bloodType == type,
                                    onClick = {
                                        onAction(MedicalCardAction.BloodTypeSelected(type))
                                    }
                                )
                            }
                        }
                    }
                )
            },
            { cardModifier ->
                DefaultContentCard(
                    modifier = cardModifier,
                    leadingIcon = painterResource(UiRes.drawable.shield_24px),
                    title = stringResource(UiRes.string.insurance_title),
                    content = {
                        Column {
                            DefaultDropdownTextField(
                                value = state.form.insuranceCompany,
                                onOptionSelected = {
                                    onAction(
                                        MedicalCardAction.InsuranceProviderChanged(it)
                                    )
                                },
                                placeholder = stringResource(UiRes.string.insurance_provider),
                                header = stringResource(UiRes.string.insurance_provider),
                                options = InsuranceCompany.entries,
                                optionText = {
                                    it.toString()
                                },
                            )
                            DefaultTextField(
                                value = state.form.insuranceNumber,
                                onValueChange = {
                                    onAction(
                                        MedicalCardAction.InsurancePolicyMemberIdChanged(it)
                                    )
                                },
                                placeholder = stringResource(UiRes.string.insurance_policy_member_id),
                                header = stringResource(UiRes.string.insurance_policy_member_id)
                            )
                        }
                    }
                )
            }
    )

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.medical_card),
            showGoBackButton = true,
            onGoBackClicked = { onAction(MedicalCardAction.OnGoBackClicked) }
        )
        if (state.medicalCard == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    DefaultButton(
                        text = stringResource(UiRes.string.try_again),
                        onClick = { onAction(MedicalCardAction.OnRetryClicked) }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                cards.chunked(if (isExpanded) 2 else 1).forEach { rowCards ->
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowCards.forEach { card ->
                            card(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
                DefaultButton(
                    text = stringResource(UiRes.string.save_medical_card),
                    loading = state.isLoading,
                    enabled = !state.isLoading,
                    onClick = {
                        onAction(
                            MedicalCardAction.ShowSaveConfirmationDialog
                        )
                    }
                )
            }
        }
    }
    if(state.showUpdateConfirmation) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.update_medical_card),
            description = stringResource(UiRes.string.please_verify_medical_card),
            confirmButtonText = stringResource(UiRes.string.save_medical_card_btn),
            isConfirmLoading = state.isLoading,
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onDismiss = {
                onAction(MedicalCardAction.HideSaveConfirmationDialog)
            },
            onCancelClick = {
                onAction(MedicalCardAction.HideSaveConfirmationDialog)
            },
            onConfirmClick = {
                onAction(MedicalCardAction.OnSaveClicked)
            },
        )
    }
}

@Preview
@Composable
fun MedicalCardScreenRootPreview(){
    AppTheme {
        MedicalCardScreenRoot(
            onAction = {},
            state = MedicalCardState(
                isLoading = false,
                medicalCard = MedicalCard(
                    id = "",
                    bloodType = null,
                    gender = null,
                    insuranceProvider = null,
                    insuranceNumber = null,
                    dateOfBirth = null,
                    patient = null,
                    createdAt = "",
                    updatedAt = ""
                )
            )
        )
    }
}
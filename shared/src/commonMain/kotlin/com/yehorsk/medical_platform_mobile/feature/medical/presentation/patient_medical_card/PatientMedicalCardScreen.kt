package com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultInfoCard
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultListCard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.InsuranceCompany
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.response.MedicalCard
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.response.MedicalCardPatient
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel.PatientMedicalCardAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel.PatientMedicalCardState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel.PatientMedicalCardViewModel
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.theme.AppTheme
import kotlinx.datetime.LocalDate
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.blood_type_title
import medicalplatformmobile.shared.generated.resources.calendar_month_24px
import medicalplatformmobile.shared.generated.resources.date_of_birth_title
import medicalplatformmobile.shared.generated.resources.files_24px
import medicalplatformmobile.shared.generated.resources.gender_title
import medicalplatformmobile.shared.generated.resources.insurance_title
import medicalplatformmobile.shared.generated.resources.lab_profile_24px
import medicalplatformmobile.shared.generated.resources.medical_card
import medicalplatformmobile.shared.generated.resources.medical_card_not_found
import medicalplatformmobile.shared.generated.resources.medical_files
import medicalplatformmobile.shared.generated.resources.medical_information_24px
import medicalplatformmobile.shared.generated.resources.medical_records
import medicalplatformmobile.shared.generated.resources.patient_medical_files_subtitle
import medicalplatformmobile.shared.generated.resources.patient_medical_records_subtitle
import medicalplatformmobile.shared.generated.resources.person_24px
import medicalplatformmobile.shared.generated.resources.record_not_specified
import medicalplatformmobile.shared.generated.resources.shield_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PatientMedicalCardScreen(
    modifier: Modifier = Modifier,
    viewModel: PatientMedicalCardViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onMedicalRecordsClicked: () -> Unit,
    onMedicalFilesClicked: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PatientMedicalCardScreenRoot(
        modifier = modifier,
        state = uiState,
        onAction = { action ->
            when (action) {
                PatientMedicalCardAction.OnGoBackClicked -> onGoBackClicked()
                PatientMedicalCardAction.OnMedicalRecordsClicked -> onMedicalRecordsClicked()
                PatientMedicalCardAction.OnMedicalFilesClicked -> onMedicalFilesClicked()
            }
        }
    )
}

@Composable
fun PatientMedicalCardScreenRoot(
    modifier: Modifier = Modifier,
    state: PatientMedicalCardState,
    onAction: (PatientMedicalCardAction) -> Unit
) {
    val card = state.medicalCard
    val title = card?.patient
        ?.let { "${it.firstName} ${it.lastName}" }
        ?: stringResource(UiRes.string.medical_card)

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = title,
            showGoBackButton = true,
            onGoBackClicked = { onAction(PatientMedicalCardAction.OnGoBackClicked) }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                card != null -> PatientMedicalCardContent(
                    card = card,
                    onAction = onAction
                )
                !state.isLoading -> DefaultEmptyState(stringResource(UiRes.string.medical_card_not_found))
            }
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun PatientMedicalCardContent(
    card: MedicalCard,
    onAction: (PatientMedicalCardAction) -> Unit
) {
    val isExpanded = currentWindowLayout().isExpanded
    val notSpecified = stringResource(UiRes.string.record_not_specified)

    val cards = listOf<@Composable (Modifier) -> Unit>(
        { cardModifier ->
            DefaultInfoCard(
                modifier = cardModifier,
                iconRes = painterResource(UiRes.drawable.calendar_month_24px),
                title = stringResource(UiRes.string.date_of_birth_title),
                content = card.dateOfBirth?.toString() ?: notSpecified
            )
        },
        { cardModifier ->
            DefaultInfoCard(
                modifier = cardModifier,
                iconRes = painterResource(UiRes.drawable.person_24px),
                title = stringResource(UiRes.string.gender_title),
                content = card.gender?.toDisplayName()?.asString() ?: notSpecified
            )
        },
        { cardModifier ->
            DefaultInfoCard(
                modifier = cardModifier,
                iconRes = painterResource(UiRes.drawable.medical_information_24px),
                title = stringResource(UiRes.string.blood_type_title),
                content = card.bloodType?.toDisplayName()?.asString() ?: notSpecified
            )
        },
        { cardModifier ->
            DefaultInfoCard(
                modifier = cardModifier,
                iconRes = painterResource(UiRes.drawable.shield_24px),
                title = stringResource(UiRes.string.insurance_title),
                content = card.insuranceProvider?.toDisplayName()?.asString() ?: notSpecified,
                secondContent = card.insuranceNumber?.takeIf { it.isNotBlank() }
            )
        }
    )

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
                rowCards.forEach { item ->
                    item(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        DefaultListCard(
            title = stringResource(UiRes.string.medical_records),
            subtitle = stringResource(UiRes.string.patient_medical_records_subtitle),
            icon = painterResource(UiRes.drawable.lab_profile_24px),
            onClick = { onAction(PatientMedicalCardAction.OnMedicalRecordsClicked) }
        )
        DefaultListCard(
            title = stringResource(UiRes.string.medical_files),
            subtitle = stringResource(UiRes.string.patient_medical_files_subtitle),
            icon = painterResource(UiRes.drawable.files_24px),
            onClick = { onAction(PatientMedicalCardAction.OnMedicalFilesClicked) }
        )
    }
}

@Preview
@Composable
fun PatientMedicalCardScreenRootPreview() {
    AppTheme {
        PatientMedicalCardScreenRoot(
            state = PatientMedicalCardState(
                isLoading = false,
                medicalCard = MedicalCard(
                    id = "1",
                    bloodType = BloodType.entries.first(),
                    gender = Gender.entries.first(),
                    insuranceProvider = InsuranceCompany.entries.first(),
                    insuranceNumber = "44821-JW",
                    dateOfBirth = LocalDate(1990, 9, 19),
                    patient = MedicalCardPatient(
                        id = "p1",
                        firstName = "John",
                        lastName = "Doe",
                        title = ""
                    ),
                    createdAt = "",
                    updatedAt = ""
                )
            ),
            onAction = {}
        )
    }
}

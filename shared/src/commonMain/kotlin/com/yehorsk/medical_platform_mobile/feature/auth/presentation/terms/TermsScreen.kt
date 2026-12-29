package com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms

import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsEvent
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsViewModel
import medicalplatformmobile.shared.generated.resources.terms_dialog_accept
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.terms_intro
import medicalplatformmobile.shared.generated.resources.terms_section_access_body
import medicalplatformmobile.shared.generated.resources.terms_section_access_title
import medicalplatformmobile.shared.generated.resources.terms_section_account_body
import medicalplatformmobile.shared.generated.resources.terms_section_account_title
import medicalplatformmobile.shared.generated.resources.terms_section_appointments_body
import medicalplatformmobile.shared.generated.resources.terms_section_appointments_title
import medicalplatformmobile.shared.generated.resources.terms_section_audit_body
import medicalplatformmobile.shared.generated.resources.terms_section_audit_title
import medicalplatformmobile.shared.generated.resources.terms_section_chat_body
import medicalplatformmobile.shared.generated.resources.terms_section_chat_title
import medicalplatformmobile.shared.generated.resources.terms_section_doctors_body
import medicalplatformmobile.shared.generated.resources.terms_section_doctors_title
import medicalplatformmobile.shared.generated.resources.terms_section_exports_body
import medicalplatformmobile.shared.generated.resources.terms_section_exports_title
import medicalplatformmobile.shared.generated.resources.terms_section_files_body
import medicalplatformmobile.shared.generated.resources.terms_section_files_title
import medicalplatformmobile.shared.generated.resources.terms_section_medical_card_body
import medicalplatformmobile.shared.generated.resources.terms_section_medical_card_title
import medicalplatformmobile.shared.generated.resources.terms_section_not_collected_body
import medicalplatformmobile.shared.generated.resources.terms_section_not_collected_title
import medicalplatformmobile.shared.generated.resources.terms_section_notifications_body
import medicalplatformmobile.shared.generated.resources.terms_section_notifications_title
import medicalplatformmobile.shared.generated.resources.terms_section_records_body
import medicalplatformmobile.shared.generated.resources.terms_section_records_title
import medicalplatformmobile.shared.generated.resources.terms_section_sessions_body
import medicalplatformmobile.shared.generated.resources.terms_section_sessions_title
import medicalplatformmobile.shared.generated.resources.terms_section_third_party_body
import medicalplatformmobile.shared.generated.resources.terms_section_third_party_title
import medicalplatformmobile.shared.generated.resources.terms_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultLanguageMenu
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

private val termsSections: List<Pair<StringResource, StringResource>> = listOf(
    UiRes.string.terms_section_account_title to UiRes.string.terms_section_account_body,
    UiRes.string.terms_section_medical_card_title to UiRes.string.terms_section_medical_card_body,
    UiRes.string.terms_section_records_title to UiRes.string.terms_section_records_body,
    UiRes.string.terms_section_files_title to UiRes.string.terms_section_files_body,
    UiRes.string.terms_section_appointments_title to UiRes.string.terms_section_appointments_body,
    UiRes.string.terms_section_chat_title to UiRes.string.terms_section_chat_body,
    UiRes.string.terms_section_access_title to UiRes.string.terms_section_access_body,
    UiRes.string.terms_section_exports_title to UiRes.string.terms_section_exports_body,
    UiRes.string.terms_section_audit_title to UiRes.string.terms_section_audit_body,
    UiRes.string.terms_section_sessions_title to UiRes.string.terms_section_sessions_body,
    UiRes.string.terms_section_notifications_title to UiRes.string.terms_section_notifications_body,
    UiRes.string.terms_section_third_party_title to UiRes.string.terms_section_third_party_body,
    UiRes.string.terms_section_not_collected_title to UiRes.string.terms_section_not_collected_body,
    UiRes.string.terms_section_doctors_title to UiRes.string.terms_section_doctors_body,
)

@Composable
fun TermsScreen(
    modifier: Modifier = Modifier,
    canAccept: Boolean,
    viewModel: TermsViewModel = koinViewModel(),
    languageViewModel: LanguageViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val languageState by languageViewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            TermsEvent.Accepted -> onGoBackClicked()
        }
    }

    TermsScreenRoot(
        modifier = modifier,
        selectedLanguage = languageState.selectedLanguage,
        onLanguageSelected = { languageViewModel.onAction(LanguageAction.OnLanguageSelected(it)) },
        canAccept = canAccept,
        isAccepting = state.isAccepting,
        onAcceptClicked = { viewModel.onAction(TermsAction.OnAcceptClicked) },
        onGoBackClicked = onGoBackClicked
    )
}

@Composable
fun TermsScreenRoot(
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    canAccept: Boolean = false,
    isAccepting: Boolean = false,
    onAcceptClicked: () -> Unit = {},
    onGoBackClicked: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.terms_title),
            showGoBackButton = true,
            onGoBackClicked = onGoBackClicked,
            actions = {
                DefaultLanguageMenu(
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = onLanguageSelected
                )
            }
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = stringResource(UiRes.string.terms_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                termsSections.forEach { (title, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(body),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        if (canAccept) {
            DefaultButton(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                text = stringResource(UiRes.string.terms_dialog_accept),
                loading = isAccepting,
                enabled = !isAccepting,
                onClick = onAcceptClicked
            )
        }
    }
}

@Preview
@Composable
fun TermsScreenPreview() {
    AppTheme {
        TermsScreenRoot(onGoBackClicked = {})
    }
}

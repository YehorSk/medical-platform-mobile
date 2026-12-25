package com.yehorsk.medical_platform_mobile.feature.settings.presentation.language

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageViewModel
import com.yehorsk.medical_platform_mobile.util.label
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.check_24px
import medicalplatformmobile.shared.generated.resources.language
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LanguageScreen(
    modifier: Modifier = Modifier,
    viewModel: LanguageViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LanguageScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                LanguageAction.OnGoBackClicked -> onGoBackClicked()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun LanguageScreenRoot(
    modifier: Modifier = Modifier,
    state: LanguageState,
    onAction: (LanguageAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.language),
            showGoBackButton = true,
            onGoBackClicked = { onAction(LanguageAction.OnGoBackClicked) }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .selectableGroup()
        ) {
            AppLanguage.entries.forEach { language ->
                LanguageRow(
                    language = language,
                    selected = language == state.selectedLanguage,
                    onClick = { onAction(LanguageAction.OnAccountLanguageSelected(language)) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(language.label()),
            style = MaterialTheme.typography.bodyLarge
        )
        if (selected) {
            Icon(
                painter = painterResource(UiRes.drawable.check_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview
@Composable
private fun LanguageScreenPreview() {
    AppTheme {
        LanguageScreenRoot(
            state = LanguageState(selectedLanguage = AppLanguage.SLOVAK),
            onAction = {}
        )
    }
}

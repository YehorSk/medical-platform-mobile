package com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.core.util.WindowLayout
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.component.authFormWidth
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthEvent
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthState
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthType
import com.yehorsk.medical_platform_mobile.util.UiText
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.confirm_button
import medicalplatformmobile.shared.generated.resources.continue_button
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.logout
import medicalplatformmobile.shared.generated.resources.pin_forgot_button
import medicalplatformmobile.shared.generated.resources.pin_forgot_description
import medicalplatformmobile.shared.generated.resources.pin_forgot_title
import medicalplatformmobile.shared.generated.resources.error_pin_incorrect
import medicalplatformmobile.shared.generated.resources.pin_confirm_description
import medicalplatformmobile.shared.generated.resources.pin_confirm_input
import medicalplatformmobile.shared.generated.resources.pin_confirm_input_placeholder
import medicalplatformmobile.shared.generated.resources.pin_confirm_title
import medicalplatformmobile.shared.generated.resources.pin_create_description
import medicalplatformmobile.shared.generated.resources.pin_create_title
import medicalplatformmobile.shared.generated.resources.pin_enter_description
import medicalplatformmobile.shared.generated.resources.pin_enter_title
import medicalplatformmobile.shared.generated.resources.pin_input
import medicalplatformmobile.shared.generated.resources.pin_input_placeholder
import medicalplatformmobile.shared.generated.resources.stethoscope_24px
import medicalplatformmobile.shared.generated.resources.pin_session_check_failed
import medicalplatformmobile.shared.generated.resources.try_again
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultLanguageMenu
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LocalAuthScreen(
    modifier: Modifier = Modifier,
    viewModel: LocalAuthScreenViewModel,
    languageViewModel: LanguageViewModel = koinViewModel(),
    onPinIsCorrect: (UserRole) -> Unit,
    onPinIsIncorrect: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val languageState by languageViewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    ObserveAsEvents(viewModel.events) { event ->
        // Close the keyboard before leaving: otherwise it stays up through the exit
        // transition, and MainScaffold keeps the nav bar hidden while it is visible
        focusManager.clearFocus()
        keyboardController?.hide()
        when (event) {
            LocalAuthEvent.Success -> onPinIsCorrect(state.userRole!!)
            LocalAuthEvent.TooManyFailedAttempts,
            LocalAuthEvent.SessionExpired,
            LocalAuthEvent.PinForgotten -> onPinIsIncorrect()
        }
    }

    LocalAuthScreenRoot(
        modifier = modifier,
        state = state,
        selectedLanguage = languageState.selectedLanguage,
        onLanguageSelected = { languageViewModel.onAction(LanguageAction.OnLanguageSelected(it)) },
        onAction = viewModel::onAction
    )
}


@Composable
fun LocalAuthScreenRoot(
    modifier: Modifier = Modifier,
    state: LocalAuthState,
    onAction: (LocalAuthAction) -> Unit,
    selectedLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    windowLayout: WindowLayout = currentWindowLayout()
) {
    // Until we know whether a PIN exists, show no form at all, so a "create PIN"
    // form can never appear for an account that already has one.
    val authType = state.localAuthType
    if (authType == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            val error = state.sessionCheckError
            if (error == null) {
                CircularProgressIndicator()
            } else {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (error == DataError.Remote.Status.NO_INTERNET ||
                        error == DataError.Connection.NOT_CONNECTED
                    ) {
                        NoConnectionBanner()
                    } else {
                        Text(
                            text = stringResource(UiRes.string.pin_session_check_failed),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error.toUiText().asString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    DefaultButton(
                        onClick = { onAction(LocalAuthAction.OnRetrySessionCheck) },
                        text = stringResource(UiRes.string.try_again)
                    )
                }
            }
        }
        return
    }

    var showForgotPinDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Color(0xFF4A72F0),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(
                                UiRes.drawable.stethoscope_24px
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = when (authType) {
                            LocalAuthType.CREATE_PIN ->
                                stringResource(UiRes.string.pin_create_title)

                            LocalAuthType.CONFIRM_PIN ->
                                stringResource(UiRes.string.pin_confirm_title)

                            LocalAuthType.ENTER_PIN ->
                                stringResource(UiRes.string.pin_enter_title)
                        },
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when (authType) {
                            LocalAuthType.CREATE_PIN ->
                                stringResource(
                                    UiRes.string.pin_create_description
                                )

                            LocalAuthType.CONFIRM_PIN ->
                                stringResource(
                                    UiRes.string.pin_confirm_description
                                )

                            LocalAuthType.ENTER_PIN ->
                                stringResource(
                                    UiRes.string.pin_enter_description
                                )
                        },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
                DefaultLanguageMenu(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = onLanguageSelected
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .authFormWidth(windowLayout)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 32.dp
                    )
            ) {

                Spacer(modifier = Modifier.height(24.dp))

                when (authType) {

                    LocalAuthType.CREATE_PIN -> {
                        DefaultTextField(
                            value = state.pinCode,
                            header = stringResource(
                                UiRes.string.pin_input
                            ),
                            placeholder = stringResource(
                                UiRes.string.pin_input_placeholder
                            ),
                            onValueChange = { value ->
                                if (
                                    value.length <= 6 &&
                                    value.all(Char::isDigit)
                                ) {
                                    onAction(
                                        LocalAuthAction.OnPinChanged(value)
                                    )
                                }
                            },
                            keyboardType = KeyboardType.NumberPassword,
                            error = state.error?.asString() ?: ""
                        )
                    }

                    LocalAuthType.CONFIRM_PIN -> {
                        DefaultTextField(
                            value = state.pinCodeConfirm,
                            header = stringResource(
                                UiRes.string.pin_confirm_input
                            ),
                            placeholder = stringResource(
                                UiRes.string.pin_confirm_input_placeholder
                            ),
                            onValueChange = { value ->
                                if (
                                    value.length <= 6 &&
                                    value.all(Char::isDigit)
                                ) {
                                    onAction(
                                        LocalAuthAction.OnConfirmPinChanged(
                                            value
                                        )
                                    )
                                }
                            },
                            keyboardType = KeyboardType.NumberPassword,
                            error = state.error?.asString() ?: ""
                        )
                    }

                    LocalAuthType.ENTER_PIN -> {
                        DefaultTextField(
                            value = state.pinCode,
                            header = stringResource(
                                UiRes.string.pin_input
                            ),
                            placeholder = stringResource(
                                UiRes.string.pin_input_placeholder
                            ),
                            onValueChange = { value ->
                                if (
                                    value.length <= 6 &&
                                    value.all(Char::isDigit)
                                ) {
                                    onAction(
                                        LocalAuthAction.OnPinChanged(value)
                                    )
                                }
                            },
                            keyboardType = KeyboardType.NumberPassword,
                            error = state.error?.asString() ?: ""
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        onAction(
                            LocalAuthAction.OnCheckPinClicked
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = state.isFormValid && !state.isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = when (authType) {
                            LocalAuthType.CREATE_PIN,
                            LocalAuthType.ENTER_PIN ->
                                stringResource(
                                    UiRes.string.continue_button
                                )

                            LocalAuthType.CONFIRM_PIN ->
                                stringResource(
                                    UiRes.string.confirm_button
                                )
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (authType == LocalAuthType.ENTER_PIN) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { showForgotPinDialog = true },
                        enabled = !state.isLoading,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(text = stringResource(UiRes.string.pin_forgot_button))
                    }
                }
            }
        }

        if (showForgotPinDialog) {
            DestructiveConfirmationDialog(
                title = stringResource(UiRes.string.pin_forgot_title),
                description = stringResource(UiRes.string.pin_forgot_description),
                confirmButtonText = stringResource(UiRes.string.logout),
                cancelButtonText = stringResource(UiRes.string.cancel_btn),
                onConfirmClick = {
                    showForgotPinDialog = false
                    onAction(LocalAuthAction.OnForgotPinConfirmed)
                },
                onCancelClick = { showForgotPinDialog = false },
                onDismiss = { showForgotPinDialog = false }
            )
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.7f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Preview(
    name = "Create PIN",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LocalAuthScreenRootCreatePinPreview() {
    AppTheme {
        LocalAuthScreenRoot(
            state = LocalAuthState(
                localAuthType = LocalAuthType.CREATE_PIN,
                pinCode = "1234",
                isFormValid = true
            ),
            onAction = {}
        )
    }
}

@Preview(
    name = "Confirm PIN",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LocalAuthScreenRootConfirmPinPreview() {
    AppTheme {
        LocalAuthScreenRoot(
            state = LocalAuthState(
                localAuthType = LocalAuthType.CONFIRM_PIN,
                pinCode = "1234",
                pinCodeConfirm = "1234",
                isFormValid = true
            ),
            onAction = {}
        )
    }
}

@Preview(
    name = "Enter PIN",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LocalAuthScreenRootEnterPinPreview() {
    AppTheme {
        LocalAuthScreenRoot(
            state = LocalAuthState(
                localAuthType = LocalAuthType.ENTER_PIN,
                pinCode = "1234",
                isFormValid = true
            ),
            onAction = {}
        )
    }
}

@Preview(
    name = "Incorrect PIN",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LocalAuthScreenRootErrorPreview() {
    AppTheme {
        LocalAuthScreenRoot(
            state = LocalAuthState(
                localAuthType = LocalAuthType.ENTER_PIN,
                pinCode = "1234",
                isFormValid = true,
                error = UiText.Resource(
                    UiRes.string.error_pin_incorrect
                )
            ),
            onAction = {}
        )
    }
}

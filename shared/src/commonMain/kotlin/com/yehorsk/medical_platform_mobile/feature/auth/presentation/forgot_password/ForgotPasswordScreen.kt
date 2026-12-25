package com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.core.util.WindowLayout
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.component.authFormWidth
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.components.ForgotPwdHeader
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.components.StepIndicator
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordForm
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordState
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPwdEvent
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.PasswordResetStep
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginEvent
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.forgot_password
import medicalplatformmobile.shared.generated.resources.forgot_password_instructions
import medicalplatformmobile.shared.generated.resources.mail_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultLanguageMenu
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageViewModel

@Composable
fun ForgotPasswordScreen(
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordScreenViewModel = koinViewModel(),
    languageViewModel: LanguageViewModel = koinViewModel(),
    onUpdatePwdSuccess: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val languageState by languageViewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            is ForgotPwdEvent.Success -> onUpdatePwdSuccess()
        }
    }

    ForgotPasswordScreenRoot(
        modifier = modifier,
        state = state,
        selectedLanguage = languageState.selectedLanguage,
        onLanguageSelected = { languageViewModel.onAction(LanguageAction.OnLanguageSelected(it)) },
        onAction = { action -> viewModel.onAction(action)}
    )

}

@Composable
fun ForgotPasswordScreenRoot(
    modifier: Modifier= Modifier,
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit,
    selectedLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    windowLayout: WindowLayout = currentWindowLayout()
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize(),
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            ForgotPwdHeader(
                icon = painterResource(UiRes.drawable.mail_24px),
                title = stringResource(UiRes.string.forgot_password),
                description = stringResource(UiRes.string.forgot_password_instructions),
                topEndContent = {
                    DefaultLanguageMenu(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = onLanguageSelected
                    )
                },
                content = {
                    StepIndicator(
                        currentStep = state.currentStep
                    )
                }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .authFormWidth(windowLayout)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                AnimatedContent(
                    targetState = state.currentStep,
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            fadeIn(tween(300)) + slideInHorizontally { it } togetherWith
                                    fadeOut(tween(300)) + slideOutHorizontally { -it }
                        } else {
                            fadeIn(tween(300)) + slideInHorizontally { -it } togetherWith
                                    fadeOut(tween(300)) + slideOutHorizontally { it }
                        }
                    },
                    label = "stepTransition"
                ) { step ->
                    when (step) {
                        PasswordResetStep.Email -> ForgotPwdFirstStep(
                            email = state.form.email,
                            isEntryValid = state.isEntryValid && !state.isLoading,
                            onEmailChanged = { onAction(ForgotPasswordAction.UpdateEmail(it)) },
                            onButtonClicked = { onAction(ForgotPasswordAction.OnSendResetTokenClicked) }
                        )
                        PasswordResetStep.Code -> ForgotPwdSecondStep(
                            code = state.form.code,
                            isEntryValid = state.isEntryValid && !state.isLoading,
                            onCodeChanged = { onAction(ForgotPasswordAction.UpdateCode(it)) },
                            onButtonClicked = { onAction(ForgotPasswordAction.OnSendCodeClicked) }
                        )
                        PasswordResetStep.Password -> ForgotPwdThirdStep(
                            pwd = state.form.password,
                            pwdConfirm = state.form.passwordConfirm,
                            isEntryValid = state.isEntryValid && !state.isLoading,
                            isVisible = state.isPwdVisible,
                            onPwdChanged = { onAction(ForgotPasswordAction.UpdatePassword(it)) },
                            onPwdConfirmChanged = { onAction(ForgotPasswordAction.UpdatePasswordConfirm(it)) },
                            onPwdVisibilityChanged = { onAction(ForgotPasswordAction.OnChangePwdVisibilityClicked) },
                            onButtonClicked = { onAction(ForgotPasswordAction.OnSendNewPwdClicked) }
                        )
                    }
                }
            }
        }
        if (state.isLoading) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Preview
@Composable
fun ForgotPasswordScreenRootPreview(){
    AppTheme { 
        ForgotPasswordScreenRoot(
            state = ForgotPasswordState(
                isLoading = false,
                isEntryValid = true,
                form = ForgotPasswordForm(email = "test@gmail.com")
            ),
            onAction = {}
        )
    }
}
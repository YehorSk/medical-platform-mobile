package com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultGenderSelector
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.PwdTextField
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterState
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.confirm_password
import medicalplatformmobile.shared.generated.resources.email_input
import medicalplatformmobile.shared.generated.resources.first_name
import medicalplatformmobile.shared.generated.resources.gender_title
import medicalplatformmobile.shared.generated.resources.last_name
import medicalplatformmobile.shared.generated.resources.password
import medicalplatformmobile.shared.generated.resources.phone
import org.jetbrains.compose.resources.stringResource

@Composable
fun PatientRegisterForm(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    onSubmit: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ){
        Spacer(modifier = Modifier.height(16.dp))
        Text(stringResource(UiRes.string.gender_title), fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        DefaultGenderSelector(
            selected = state.registerForm.gender,
            error = state.registerFormErrors.gender,
            onGenderSelected = { onAction(RegisterAction.UpdateGender(it)) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        DefaultTextField(
            value = state.registerForm.firstName,
            header = stringResource(UiRes.string.first_name),
            placeholder = stringResource(UiRes.string.first_name),
            error = state.registerFormErrors.firstName,
            onValueChange = { onAction(RegisterAction.UpdateFirstName(it)) },
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(8.dp))
        DefaultTextField(
            value = state.registerForm.lastName,
            header = stringResource(UiRes.string.last_name),
            placeholder = stringResource(UiRes.string.last_name),
            error = state.registerFormErrors.lastName,
            onValueChange = { onAction(RegisterAction.UpdateLastName(it)) },
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(8.dp))
        DefaultTextField(
            value = state.registerForm.email,
            header = stringResource(UiRes.string.email_input),
            placeholder = stringResource(UiRes.string.email_input),
            error = state.registerFormErrors.email,
            onValueChange = { onAction(RegisterAction.UpdateEmail(it)) },
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(8.dp))
        DefaultTextField(
            value = state.registerForm.phone,
            header = stringResource(UiRes.string.phone),
            placeholder = stringResource(UiRes.string.phone),
            error = state.registerFormErrors.phone,
            onValueChange = { onAction(RegisterAction.UpdatePhone(it)) },
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(8.dp))
        PwdTextField(
            value = state.registerForm.password,
            header = stringResource(UiRes.string.password),
            onValueChange = { onAction(RegisterAction.UpdatePwd(it)) },
            passwordVisible = state.passwordVisible,
            error = state.registerFormErrors.password,
            onPasswordVisibleChange = { onAction(RegisterAction.ChangePwdVisibility) },
            imeAction = ImeAction.Next
        )
        Spacer(modifier = Modifier.height(8.dp))
        PwdTextField(
            value = state.registerForm.passwordConfirm,
            header = stringResource(UiRes.string.confirm_password),
            onValueChange = { onAction(RegisterAction.UpdatePwdRepeat(it)) },
            passwordVisible = state.passwordVisible,
            error = state.registerFormErrors.passwordConfirm,
            onPasswordVisibleChange = { onAction(RegisterAction.ChangePwdVisibility) },
            imeAction = ImeAction.Done,
            onImeAction = onSubmit
        )
    }
}
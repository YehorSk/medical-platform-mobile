package com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender

sealed interface RegisterAction {
    data class UpdateFirstName(val firstName: String) : RegisterAction
    data class UpdateLastName(val lastName: String) : RegisterAction
    data class UpdateEmail(val email: String) : RegisterAction
    data class UpdatePhone(val phone: String) : RegisterAction
    data class UpdatePwd(val pwd: String) : RegisterAction
    data class UpdatePwdRepeat(val pwdRepeat: String) : RegisterAction
    data class UpdateRole(val role: String) : RegisterAction
    data class UpdateGender(val gender: Gender) : RegisterAction
    data class UpdateLicenseNumber(val licenseNumber: String) : RegisterAction
    data class UpdateTermsAccepted(val accepted: Boolean) : RegisterAction
    data object OnTermsClicked : RegisterAction
    data object ChangePwdVisibility : RegisterAction
    data object OnRegisterClicked : RegisterAction
    data object OnSignInClicked : RegisterAction
    data object OnValidateForm : RegisterAction
}
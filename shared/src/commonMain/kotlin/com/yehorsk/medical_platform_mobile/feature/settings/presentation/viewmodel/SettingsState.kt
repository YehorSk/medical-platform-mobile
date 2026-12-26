package com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.Specialization
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import kotlinx.serialization.Serializable

data class SettingsState(
    val user: User ?= null,
    val isLoading: Boolean = false,
    val form: ProfileForm = ProfileForm(),
    val showLogoutConfirmation: Boolean = false,
    val specializations: List<Specialization> = emptyList(),
    val savedSpecialization: Specialization? = null,
    val selectedSpecialization: Specialization? = null
){
    val isDoctor: Boolean
        get() = user?.getUserRole() == UserRole.DOCTOR

    val hasUnsavedChanges: Boolean
        get() = user != null &&
            (form != user.toProfileForm() || selectedSpecialization != savedSpecialization)
}

@Serializable
data class ProfileForm(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val title: String = "",
    val phone: String = "",
    val address: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
)

fun User.toProfileForm() = ProfileForm(
    firstName = firstName,
    lastName = lastName,
    email = email,
    title = title,
    phone = phone,
    address = address,
    emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone,
)

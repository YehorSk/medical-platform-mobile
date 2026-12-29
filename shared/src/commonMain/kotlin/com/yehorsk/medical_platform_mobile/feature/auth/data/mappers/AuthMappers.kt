package com.yehorsk.medical_platform_mobile.feature.auth.data.mappers

import com.yehorsk.medical_platform_mobile.core.data.mappers.toSpecialization
import com.yehorsk.medical_platform_mobile.core.data.mappers.toWorkplace
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.DoctorResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.LoginRequestDto
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginForm
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.UserResponseDto
import com.yehorsk.medical_platform_mobile.core.domain.model.Doctor
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import kotlin.time.Instant

private const val DEVICE_NAME_MAX_LENGTH = 100

fun LoginForm.toLoginRequestDto(deviceId: String, deviceName: String) = LoginRequestDto(
    email = email,
    password = password,
    lang = lang,
    deviceId = deviceId,
    deviceName = deviceName.trim().take(DEVICE_NAME_MAX_LENGTH)
)

fun AuthDataDto.toAuthData() = AuthData(
    user = user.toUser(),
    accessToken = accessToken,
    refreshToken = refreshToken
)

fun AuthData.toAuthDataDto() = AuthDataDto(
    user = user.toUserDto(),
    accessToken = accessToken,
    refreshToken = refreshToken
)

fun UserResponseDto.toUser() = User(
    id = id,
    email = email,
    doctor = doctor?.toDoctor(),
    firstName = firstName,
    lastName = lastName,
    role = role,
    phone = phone,
    address = address,
    title = title,
    emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone,
    termsAccepted = termsAccepted
)

fun DoctorResponseDto.toDoctor() = Doctor(
    id = id,
    licenseNumber = licenseNumber,
    approved = approved,
    description = description,
    specialization = specialization?.toSpecialization(),
    workplace = workplace?.toWorkplace(),
    createdAt = Instant.parse(createdAt),
    updatedAt = updatedAt?.let(Instant::parse),
    approvedAt = approvedAt?.let(Instant::parse),
    currentPatientHasDoctor = currentPatientHasDoctor
)

fun User.toUserDto() = UserResponseDto(
    id = id,
    email = email,
    firstName = firstName,
    lastName = lastName,
    role = role,
    title = title ,
    phone = phone,
    address = address,
    emergencyContactName = emergencyContactName,
    emergencyContactPhone = emergencyContactPhone,
    termsAccepted = termsAccepted
)
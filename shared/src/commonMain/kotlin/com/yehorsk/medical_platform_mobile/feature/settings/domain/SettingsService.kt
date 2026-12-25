package com.yehorsk.medical_platform_mobile.feature.settings.domain

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel.UpdatePwdForm
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.ProfileForm
import com.yehorsk.medical_platform_mobile.core.domain.model.UserLang

interface SettingsService {

    suspend fun updateUserData(form: ProfileForm): Result<ApiResponseWithData<User>, DataError.Remote>

    suspend fun updatePassword(form: UpdatePwdForm): Result<ApiResponseDto, DataError.Remote>

    suspend fun updateLanguage(lang: UserLang): Result<ApiResponseDto, DataError.Remote>

}
package com.yehorsk.medical_platform_mobile.feature.auth.data

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.domain.model.UserLang
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.core.ui.locale.toUserLang
import com.yehorsk.medical_platform_mobile.core.data.network.get
import com.yehorsk.medical_platform_mobile.core.data.network.post
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.RefreshTokenDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.UserResponseDto
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthData
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toUser
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordForm
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginForm
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterForm
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import kotlinx.coroutines.flow.first

class AuthServiceImpl(
    private val httpClient: HttpClient,
    private val settingsStorage: SettingsStorage
): AuthService {

    override suspend fun login(form: LoginForm): Result<ApiResponseWithData<AuthData>, DataError.Remote> {
        return httpClient.post<LoginForm, ApiResponseWithData<AuthDataDto>>(
            route = "/auth/login",
            body = form
        ).onSuccess {
            clearCachedToken()
        }.map { response ->
            ApiResponseWithData(
                data = response.data.toAuthData(),
                message = response.message
            )
        }
    }

    override suspend fun register(form: RegisterForm): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post<RegisterForm, ApiResponseDto>(
            route = "/auth/register",
            body = form
        )
    }

    override suspend fun refresh(token: RefreshTokenDto): Result<ApiResponseWithData<AuthData>, DataError.Remote> {
        return httpClient.post<RefreshTokenDto, ApiResponseWithData<AuthDataDto>>(
            route = "/auth/refresh",
            body = token
        ).map { response ->
            ApiResponseWithData(
                data = response.data.toAuthData(),
                message = response.message
            )
        }
    }

    override suspend fun me(): Result<ApiResponseWithData<User>, DataError.Remote> {
        return httpClient.get<ApiResponseWithData<UserResponseDto>>(
            route = "/user/me"
        ).map { response ->
            ApiResponseWithData(
                data = response.data.toUser(),
                message = response.message
            )
        }
    }

    override suspend fun acceptTerms(): Result<ApiResponseWithData<User>, DataError.Remote> {
        return httpClient.post<Unit, ApiResponseWithData<UserResponseDto>>(
            route = "/user/accept-terms",
            body = Unit
        ).map { response ->
            ApiResponseWithData(
                data = response.data.toUser(),
                message = response.message
            )
        }
    }

    override suspend fun logout(): Result<ApiResponseDto, DataError.Remote> {
        return try {
            httpClient.post<Unit, ApiResponseDto>(
                route = "/auth/logout",
                body = Unit
            )
        } finally {
            clearCachedToken()
        }
    }

    override suspend fun forgotPassword(form: ForgotPasswordForm): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post<ForgotPasswordForm, ApiResponseDto>(
            route = "/auth/forgot-password",
            body = form.copy(lang = currentLang())
        )
    }

    override suspend fun verifyResetCode(form: ForgotPasswordForm): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post<ForgotPasswordForm, ApiResponseDto>(
            route = "/auth/verify-reset-code",
            body = form.copy(lang = currentLang())
        )
    }

    override suspend fun resetPassword(form: ForgotPasswordForm): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post<ForgotPasswordForm, ApiResponseDto>(
            route = "/auth/reset-password",
            body = form.copy(lang = currentLang())
        )
    }

    override suspend fun verifyUsersEmail(token: String): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post(
            route = "/auth/verify",
            body = mapOf("token" to token, "lang" to currentLang().name)
        )
    }

    override suspend fun resendEmailVerification(email: String): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.post(
            route = "/auth/resend",
            body = mapOf("email" to email, "lang" to currentLang().name)
        )
    }

    private fun clearCachedToken() {
        httpClient.authProvider<BearerAuthProvider>()?.clearToken()
    }

    private suspend fun currentLang(): UserLang =
        settingsStorage.observeLanguage().first().toUserLang()

}
package com.yehorsk.medical_platform_mobile.feature.auth.di

import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsViewModel
import com.yehorsk.medical_platform_mobile.MainViewModel
import com.yehorsk.medical_platform_mobile.core.data.network.HttpClientFactory
import com.yehorsk.medical_platform_mobile.core.data.network.TokenRefresher
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.email_verification.viewmodel.EmailVerificationViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.viewmodel.ForgotPasswordScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register_success.viewmodel.RegisterSuccessScreenViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    viewModelOf(::LoginScreenViewModel)
    viewModelOf(::LocalAuthScreenViewModel)
    viewModelOf(::RegisterScreenViewModel)
    viewModelOf(::ForgotPasswordScreenViewModel)
    viewModelOf(::EmailVerificationViewModel)
    viewModelOf(::RegisterSuccessScreenViewModel)
    viewModelOf(::TermsViewModel)
    viewModelOf(::MainViewModel)
    single {
        HttpClientFactory(get(), get(), get(), get()).create(get())
    }
    single {
        TokenRefresher(get(), get(), get())
    }
    singleOf(::AuthServiceImpl) bind AuthService::class
}
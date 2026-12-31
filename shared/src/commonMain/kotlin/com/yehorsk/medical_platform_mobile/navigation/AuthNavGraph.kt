package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.email_verification.EmailVerificationScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.forgot_password.ForgotPasswordScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.LocalAuthScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.LoginScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.RegisterScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register_success.RegisterSuccessScreen
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register_success.viewmodel.RegisterSuccessScreenViewModel
import com.yehorsk.medical_platform_mobile.navigation.navTypes.serializableType
import org.koin.compose.viewmodel.koinViewModel
import kotlin.reflect.typeOf

fun NavGraphBuilder.authGraph(
    navController: NavController,
    startDestination: Screen
){
    navigation<Graph.Authentication>(
        startDestination = startDestination
    ){
        composable<Screen.Login> {
            LoginScreen(
                onSignUpClicked = {
                    navController.navigate(Screen.Register){
                        restoreState = true
                        launchSingleTop = true
                    }
                },
                onLoginSuccess = { id, role ->
                    navController.navigate(Screen.LocalAuth(userRole = role, userId = id)){
                        restoreState = true
                        launchSingleTop = true
                    }
                },
                onForgotPwdClicked = {
                    navController.navigate(Screen.ForgotPwd){
                        restoreState = true
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Screen.Register> {
            RegisterScreen(
                onSignInClicked = {
                    navController.navigate(Screen.Login){
                        popUpTo(Screen.Register) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                        launchSingleTop = true
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.RegisterSuccess(it))
                },
                onTermsClicked = {
                    navController.navigate(Screen.Terms()){
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Screen.LocalAuth>(
            typeMap = mapOf(
                typeOf<UserRole>() to serializableType<UserRole>()
            )
        ) {
            // The ViewModel reads userId/userRole from its SavedStateHandle (the route args)
            val viewModel: LocalAuthScreenViewModel = koinViewModel()
            BlockBackEffect(isEnabled = remember { navController.isLockedOverScreen() })
            LocalAuthScreen(
                viewModel = viewModel,
                onPinIsCorrect = { role ->
                    navController.openAfterUnlock(role)
                }
            )
        }
        composable<Screen.ForgotPwd> {
            ForgotPasswordScreen(
                onUpdatePwdSuccess = {
                    navController.navigate(Screen.Login){
                        restoreState = true
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Screen.RegisterSuccess> {
            RegisterSuccessScreen(
                onLoginClick = {
                    navController.navigate(Screen.Login){
                        popUpTo<Screen.RegisterSuccess> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<Screen.VerifyEmail>(
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "medicalplatform://app/verify-email?token={token}"
                }
            )
        ) {
            EmailVerificationScreen(
                goToLoginPage = {
                    navController.navigate(Screen.Login){
                        popUpTo<Screen.VerifyEmail> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

internal fun NavController.openAfterUnlock(role: UserRole) {
    if (isLockedOverScreen()) popBackStack() else navigateToMain(this, role)
}

private fun navigateToMain(navController: NavController, role: UserRole){
    when(role){
        UserRole.PATIENT -> navController.navigate(Graph.Patient){
            popUpTo(Graph.Authentication){
                inclusive = true
            }
        }
        UserRole.DOCTOR -> navController.navigate(Graph.Doctor){
            popUpTo(Graph.Authentication){
                inclusive = true
            }
        }
    }
}
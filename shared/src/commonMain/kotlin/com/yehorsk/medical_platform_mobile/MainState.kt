package com.yehorsk.medical_platform_mobile

import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage

data class MainState(
    val isLoggedIn: Boolean = false,
    val isCheckingAuth: Boolean = true,
    val userRole: UserRole? = null,
    val userId: String? = null,
    val unreadMessageCount: Int = 0,
    val language: AppLanguage? = null
)
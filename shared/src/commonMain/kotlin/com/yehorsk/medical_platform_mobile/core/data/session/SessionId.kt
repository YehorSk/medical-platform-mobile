package com.yehorsk.medical_platform_mobile.core.data.session

import com.yehorsk.medical_platform_mobile.core.data.network.JwtUtils
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData

fun AuthData.sessionId(): String = JwtUtils.sessionId(accessToken) ?: user.id

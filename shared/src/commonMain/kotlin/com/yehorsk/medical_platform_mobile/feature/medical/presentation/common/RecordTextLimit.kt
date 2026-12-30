package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import androidx.compose.runtime.Composable
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_error_too_long
import org.jetbrains.compose.resources.stringResource

fun String.isLongerThan(limit: Int): Boolean = trim().length > limit

@Composable
fun tooLongError(text: String, limit: Int): String =
    if (text.isLongerThan(limit)) stringResource(UiRes.string.record_error_too_long, text.trim().length, limit) else ""

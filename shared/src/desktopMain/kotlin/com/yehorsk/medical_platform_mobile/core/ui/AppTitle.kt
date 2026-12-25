package com.yehorsk.medical_platform_mobile.core.ui

import androidx.compose.runtime.Composable
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun appTitle(): String = stringResource(UiRes.string.app_name)

package com.yehorsk.medical_platform_mobile.core.data.device

import android.os.Build

actual fun deviceName(): String {
    val manufacturer = Build.MANUFACTURER
    val model = Build.MODEL
    return if (model.startsWith(manufacturer, ignoreCase = true)) model
    else "${manufacturer.replaceFirstChar { it.uppercase() }} $model"
}

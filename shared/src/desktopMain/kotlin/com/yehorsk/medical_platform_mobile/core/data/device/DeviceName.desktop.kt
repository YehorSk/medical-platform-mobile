package com.yehorsk.medical_platform_mobile.core.data.device

actual fun deviceName(): String = System.getProperty("os.name").orEmpty()

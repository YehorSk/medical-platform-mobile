package com.yehorsk.medical_platform_mobile.core.domain.model

enum class AppLanguage(val code: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    UKRAINIAN("uk"),
    RUSSIAN("ru"),
    SLOVAK("sk");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.find { it.code == code } ?: SYSTEM
    }
}

package com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel

sealed interface TermsEvent {
    data object Accepted : TermsEvent
}

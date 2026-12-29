package com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel

sealed interface TermsAction {
    data object OnAcceptClicked : TermsAction
}

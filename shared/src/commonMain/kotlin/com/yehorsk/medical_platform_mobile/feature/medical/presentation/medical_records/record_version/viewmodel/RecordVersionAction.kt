package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion

sealed interface RecordVersionAction {
    data object OnGoBackClicked : RecordVersionAction
    data object OnRetryClicked : RecordVersionAction
    data class OnShowAnatomyChanged(val value: Boolean) : RecordVersionAction
    data class OnRegionSelected(val region: BodyRegion) : RecordVersionAction
}

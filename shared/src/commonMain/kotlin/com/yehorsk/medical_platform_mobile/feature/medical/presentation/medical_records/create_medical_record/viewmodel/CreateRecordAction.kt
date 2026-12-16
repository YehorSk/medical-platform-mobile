package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import io.github.vinceglb.filekit.PlatformFile

sealed interface CreateRecordAction {

    data class OnTabSelected(val tab: CreateRecordTab): CreateRecordAction

    data class OnBodyPartSelected(val part: BodyHitRegion): CreateRecordAction

    data class OnBodyRegionSelected(val region: BodyRegion): CreateRecordAction

    data class OnMedRecordTypeSelected(val type: MedicalRecordType): CreateRecordAction

    data class OnTitleUpdated(val title: String): CreateRecordAction

    data class OnDiagnosisUpdated(val diagnosis: String): CreateRecordAction

    data class OnDescriptionUpdated(val description: String): CreateRecordAction

    data class OnRecommendationsUpdated(val recommendations: String): CreateRecordAction

    data object OnCreateMedicalRecordClicked: CreateRecordAction

    data object OnGoBackClicked: CreateRecordAction

    data class FilesPicked(val files: List<PlatformFile>) : CreateRecordAction
    data class FileRemoved(val file: PlatformFile) : CreateRecordAction
    data object ClearFiles : CreateRecordAction
}
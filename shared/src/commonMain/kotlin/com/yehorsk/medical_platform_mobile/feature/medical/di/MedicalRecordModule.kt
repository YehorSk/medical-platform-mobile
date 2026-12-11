package com.yehorsk.medical_platform_mobile.feature.medical.di

import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalCardServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalCardService
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel.AttachmentViewerViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel.MedicalFilesViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel.PatientMedicalCardViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val medicalRecordModule = module {
    viewModelOf(::CreateMedicalRecordViewModel)
    viewModelOf(::MedicalCardViewModel)
    viewModelOf(::MedicalRecordsViewModel)
    viewModelOf(::MedicalRecordDetailsViewModel)
    viewModelOf(::AttachmentViewerViewModel)
    viewModelOf(::MedicalFilesViewModel)
    viewModelOf(::PatientMedicalCardViewModel)
    singleOf(::MedicalCardServiceImpl) bind MedicalCardService::class
    singleOf(::MedicalRecordServiceImpl) bind MedicalRecordService::class
}
package com.yehorsk.medical_platform_mobile.feature.medical.di

import com.yehorsk.medical_platform_mobile.feature.medical.data.file.PdfFileSaver
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalCardServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalCardService
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel.ExportDetailsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel.ExportPdfViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel.RecordHistoryViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel.RecordVersionViewModel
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
    viewModelOf(::CorrectMedicalRecordViewModel)
    viewModelOf(::RecordHistoryViewModel)
    viewModelOf(::RecordVersionViewModel)
    viewModelOf(::AttachmentViewerViewModel)
    viewModelOf(::MedicalFilesViewModel)
    viewModelOf(::PatientMedicalCardViewModel)
    viewModelOf(::ExportsViewModel)
    viewModelOf(::ExportDetailsViewModel)
    viewModelOf(::ExportPdfViewModel)
    singleOf(::PdfFileSaver)
    singleOf(::MedicalCardServiceImpl) bind MedicalCardService::class
    singleOf(::MedicalRecordServiceImpl) bind MedicalRecordService::class
}
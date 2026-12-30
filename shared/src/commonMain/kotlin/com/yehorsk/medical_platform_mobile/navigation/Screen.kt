package com.yehorsk.medical_platform_mobile.navigation

import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import kotlinx.serialization.Serializable

sealed interface Screen {

    @Serializable data object Login : Screen

    @Serializable data class LocalAuth(
        val userId: String,
        val userRole: UserRole
    ) : Screen

    @Serializable data object Register : Screen

    @Serializable data class RegisterSuccess(
        val email: String
    ) : Screen
    @Serializable data object ForgotPwd : Screen

    @Serializable data class Terms(val canAccept: Boolean = false) : Screen

    @Serializable data class VerifyEmail(
        val token: String
    ) : Screen

    @Serializable data object Home : Screen
    @Serializable data object Connect : Screen
    @Serializable data object Health : Screen
    @Serializable data object Chat : Screen
    @Serializable data class ChatDetails(val chatId: String) : Screen
    @Serializable data object Settings : Screen
    @Serializable data object Profile : Screen
    @Serializable data object UpdatePwd : Screen

    @Serializable data object MyAppointments: Screen
    
    @Serializable data object MyPatients: Screen

    @Serializable data object FindDoctor: Screen

    @Serializable data object PatientDoctors: Screen

    @Serializable data class BookAppointment(val doctorId: String, val appointmentId: String ?= null): Screen

    @Serializable data object DataAccessGDPR: Screen

    @Serializable data class DataAccessDetails(val logId: String): Screen

    @Serializable data class CreateMedicalRecord(val appointmentId: String): Screen

    @Serializable data object PatientMedicalCard: Screen

    @Serializable data object PatientMedicalRecords: Screen

    @Serializable data object PatientMyFiles: Screen

    @Serializable data object PatientExports: Screen

    @Serializable data class PatientExportDetails(
        val exportId: String
    ): Screen

    @Serializable data class PatientExportPdf(
        val exportId: String
    ): Screen

    @Serializable data class PatientMedicalRecordDetails(
        val recordId: String
    ): Screen

    @Serializable data class PatientMedicalRecordHistory(
        val recordId: String,
        val patientGender: String? = null
    ): Screen

    @Serializable data class PatientMedicalRecordVersion(
        val recordId: String,
        val number: Int,
        val patientGender: String? = null
    ): Screen

    @Serializable data class PatientAttachmentViewer(
        val recordId: String,
        val attachmentId: String,
        val fileName: String,
        val contentType: String
    ): Screen

    @Serializable data class DoctorPatientMedicalCard(
        val patientId: String
    ): Screen

    @Serializable data class DoctorPatientMedicalRecords(
        val patientId: String
    ): Screen

    @Serializable data class DoctorPatientMedicalFiles(
        val patientId: String
    ): Screen

    @Serializable data class DoctorMedicalRecordDetails(
        val recordId: String,
        val patientGender: String? = null
    ): Screen

    @Serializable data class DoctorCorrectMedicalRecord(
        val recordId: String,
        val patientGender: String? = null
    ): Screen

    @Serializable data class DoctorMedicalRecordHistory(
        val recordId: String,
        val patientGender: String? = null
    ): Screen

    @Serializable data class DoctorMedicalRecordVersion(
        val recordId: String,
        val number: Int,
        val patientGender: String? = null
    ): Screen

    @Serializable data class DoctorAttachmentViewer(
        val recordId: String,
        val attachmentId: String,
        val fileName: String,
        val contentType: String
    ): Screen

    @Serializable data class DoctorDetails(
        val doctorId: String
    ): Screen

    @Serializable data class AppointmentDetails(
        val appointmentId: String
    ): Screen

    @Serializable data object MySchedule: Screen

    @Serializable data object AccountActivity: Screen

    @Serializable data class Devices(val newSessionId: String? = null): Screen

    @Serializable data object Language: Screen

    @Serializable data object Notifications: Screen

}
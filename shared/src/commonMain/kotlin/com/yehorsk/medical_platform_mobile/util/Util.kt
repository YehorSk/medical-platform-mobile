package com.yehorsk.medical_platform_mobile.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.yehorsk.medical_platform_mobile.core.domain.model.AccessStatus
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentStatus
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookingStep
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.InsuranceCompany
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.theme.LocalExtendedColors
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.blood_type_a_negative
import medicalplatformmobile.shared.generated.resources.blood_type_a_positive
import medicalplatformmobile.shared.generated.resources.blood_type_ab_negative
import medicalplatformmobile.shared.generated.resources.blood_type_ab_positive
import medicalplatformmobile.shared.generated.resources.blood_type_b_negative
import medicalplatformmobile.shared.generated.resources.blood_type_b_positive
import medicalplatformmobile.shared.generated.resources.blood_type_o_negative
import medicalplatformmobile.shared.generated.resources.blood_type_o_positive
import medicalplatformmobile.shared.generated.resources.confirm
import medicalplatformmobile.shared.generated.resources.d_ago
import medicalplatformmobile.shared.generated.resources.date
import medicalplatformmobile.shared.generated.resources.doctor
import medicalplatformmobile.shared.generated.resources.edit_24px
import medicalplatformmobile.shared.generated.resources.files_24px
import medicalplatformmobile.shared.generated.resources.health_and_safety_24px
import medicalplatformmobile.shared.generated.resources.lab_profile_24px
import medicalplatformmobile.shared.generated.resources.medical_information_24px
import medicalplatformmobile.shared.generated.resources.stethoscope_24px
import medicalplatformmobile.shared.generated.resources.friday_full
import medicalplatformmobile.shared.generated.resources.friday_short
import medicalplatformmobile.shared.generated.resources.gender_female
import medicalplatformmobile.shared.generated.resources.gender_male
import medicalplatformmobile.shared.generated.resources.gender_prefer_not_to_say
import medicalplatformmobile.shared.generated.resources.h_ago
import medicalplatformmobile.shared.generated.resources.insurance_dovera
import medicalplatformmobile.shared.generated.resources.insurance_union
import medicalplatformmobile.shared.generated.resources.insurance_vszp
import medicalplatformmobile.shared.generated.resources.just_now
import medicalplatformmobile.shared.generated.resources.m_ago
import medicalplatformmobile.shared.generated.resources.monday_full
import medicalplatformmobile.shared.generated.resources.monday_short
import medicalplatformmobile.shared.generated.resources.not_available
import medicalplatformmobile.shared.generated.resources.record_type_clinical_note
import medicalplatformmobile.shared.generated.resources.record_type_diagnosis
import medicalplatformmobile.shared.generated.resources.record_type_lab_result
import medicalplatformmobile.shared.generated.resources.record_type_prescription
import medicalplatformmobile.shared.generated.resources.record_type_procedure
import medicalplatformmobile.shared.generated.resources.record_type_vaccination
import medicalplatformmobile.shared.generated.resources.record_type_visit
import medicalplatformmobile.shared.generated.resources.saturday_full
import medicalplatformmobile.shared.generated.resources.saturday_short
import medicalplatformmobile.shared.generated.resources.sunday_full
import medicalplatformmobile.shared.generated.resources.sunday_short
import medicalplatformmobile.shared.generated.resources.thursday_full
import medicalplatformmobile.shared.generated.resources.thursday_short
import medicalplatformmobile.shared.generated.resources.time
import medicalplatformmobile.shared.generated.resources.tuesday_full
import medicalplatformmobile.shared.generated.resources.tuesday_short
import medicalplatformmobile.shared.generated.resources.wednesday_full
import medicalplatformmobile.shared.generated.resources.wednesday_short
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import medicalplatformmobile.shared.generated.resources.appointment_status_cancelled
import medicalplatformmobile.shared.generated.resources.appointment_status_completed
import medicalplatformmobile.shared.generated.resources.appointment_status_confirmed
import medicalplatformmobile.shared.generated.resources.appointment_status_pending
import medicalplatformmobile.shared.generated.resources.appointment_status_rejected
import medicalplatformmobile.shared.generated.resources.appointment_status_unknown
import org.jetbrains.compose.resources.StringResource
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import medicalplatformmobile.shared.generated.resources.language_system
import medicalplatformmobile.shared.generated.resources.language_english
import medicalplatformmobile.shared.generated.resources.language_ukrainian
import medicalplatformmobile.shared.generated.resources.language_russian
import medicalplatformmobile.shared.generated.resources.language_slovak
import medicalplatformmobile.shared.generated.resources.specialization_cardiology
import medicalplatformmobile.shared.generated.resources.specialization_dermatology
import medicalplatformmobile.shared.generated.resources.specialization_neurology
import medicalplatformmobile.shared.generated.resources.specialization_oncology
import medicalplatformmobile.shared.generated.resources.specialization_orthopedics
import medicalplatformmobile.shared.generated.resources.specialization_pediatrics
import medicalplatformmobile.shared.generated.resources.specialization_psychiatry
import medicalplatformmobile.shared.generated.resources.specialization_radiology
import medicalplatformmobile.shared.generated.resources.specialization_surgery
import medicalplatformmobile.shared.generated.resources.specialization_urology

fun specializationDisplayName(name: String): UiText {
    return when (name.trim().lowercase()) {
        "cardiology" -> UiText.Resource(UiRes.string.specialization_cardiology)
        "dermatology" -> UiText.Resource(UiRes.string.specialization_dermatology)
        "neurology" -> UiText.Resource(UiRes.string.specialization_neurology)
        "oncology" -> UiText.Resource(UiRes.string.specialization_oncology)
        "orthopedics" -> UiText.Resource(UiRes.string.specialization_orthopedics)
        "pediatrics" -> UiText.Resource(UiRes.string.specialization_pediatrics)
        "psychiatry" -> UiText.Resource(UiRes.string.specialization_psychiatry)
        "radiology" -> UiText.Resource(UiRes.string.specialization_radiology)
        "surgery" -> UiText.Resource(UiRes.string.specialization_surgery)
        "urology" -> UiText.Resource(UiRes.string.specialization_urology)
        else -> UiText.DynamicString(name)
    }
}

fun BloodType.toDisplayName(): UiText {
    return when (this) {
        BloodType.A_POSITIVE ->
            UiText.Resource(UiRes.string.blood_type_a_positive)

        BloodType.A_NEGATIVE ->
            UiText.Resource(UiRes.string.blood_type_a_negative)

        BloodType.B_POSITIVE ->
            UiText.Resource(UiRes.string.blood_type_b_positive)

        BloodType.B_NEGATIVE ->
            UiText.Resource(UiRes.string.blood_type_b_negative)

        BloodType.AB_POSITIVE ->
            UiText.Resource(UiRes.string.blood_type_ab_positive)

        BloodType.AB_NEGATIVE ->
            UiText.Resource(UiRes.string.blood_type_ab_negative)

        BloodType.O_POSITIVE ->
            UiText.Resource(UiRes.string.blood_type_o_positive)

        BloodType.O_NEGATIVE ->
            UiText.Resource(UiRes.string.blood_type_o_negative)

        BloodType.UNKNOWN ->
            UiText.Resource(UiRes.string.not_available)
    }
}

fun Gender.toDisplayName(): UiText {
    return when (this) {
        Gender.MALE ->
            UiText.Resource(UiRes.string.gender_male)
        Gender.FEMALE ->
            UiText.Resource(UiRes.string.gender_female)
        Gender.UNKNOWN ->
            UiText.Resource(UiRes.string.gender_prefer_not_to_say)
    }
}

fun InsuranceCompany.toDisplayName(): UiText {
    return when (this) {
        InsuranceCompany.VSZP -> {
            UiText.Resource(UiRes.string.insurance_vszp)
        }
        InsuranceCompany.DOVERA -> {
            UiText.Resource(UiRes.string.insurance_dovera)
        }
        InsuranceCompany.UNION -> {
            UiText.Resource(UiRes.string.insurance_union)
        }
    }
}

fun MedicalRecordType.toDisplayName(): UiText {
    return when (this) {
        MedicalRecordType.VISIT ->
            UiText.Resource(UiRes.string.record_type_visit)
        MedicalRecordType.LAB_RESULT ->
            UiText.Resource(UiRes.string.record_type_lab_result)
        MedicalRecordType.PRESCRIPTION ->
            UiText.Resource(UiRes.string.record_type_prescription)
        MedicalRecordType.VACCINATION ->
            UiText.Resource(UiRes.string.record_type_vaccination)
        MedicalRecordType.PROCEDURE ->
            UiText.Resource(UiRes.string.record_type_procedure)
        MedicalRecordType.DIAGNOSIS ->
            UiText.Resource(UiRes.string.record_type_diagnosis)
        MedicalRecordType.CLINICAL_NOTE ->
            UiText.Resource(UiRes.string.record_type_clinical_note)
    }
}

// TODO: swap placeholders for medication, vaccines, healing, diagnosis, clinical_notes icons
fun MedicalRecordType.toIcon(): DrawableResource {
    return when (this) {
        MedicalRecordType.VISIT -> UiRes.drawable.stethoscope_24px
        MedicalRecordType.LAB_RESULT -> UiRes.drawable.lab_profile_24px
        MedicalRecordType.PRESCRIPTION -> UiRes.drawable.medical_information_24px
        MedicalRecordType.VACCINATION -> UiRes.drawable.health_and_safety_24px
        MedicalRecordType.PROCEDURE -> UiRes.drawable.health_and_safety_24px
        MedicalRecordType.DIAGNOSIS -> UiRes.drawable.files_24px
        MedicalRecordType.CLINICAL_NOTE -> UiRes.drawable.edit_24px
    }
}

fun calculateAge(dateOfBirth: String): Int? {
    if (dateOfBirth.isBlank()) return null

    return runCatching {
        val birthDate = java.time.LocalDate.parse(dateOfBirth)
        val today = java.time.LocalDate.now()

        java.time.Period
            .between(birthDate, today)
            .years
            .coerceAtLeast(0)
    }.getOrNull()
}

fun getRole(role: String): UserRole {
    return UserRole.entries.find { it.name.equals(role, ignoreCase = true) } ?: UserRole.PATIENT
}

fun getAccessStatus(status: String): AccessStatus {
    return AccessStatus.entries.find { it.name.equals(status, ignoreCase = true) } ?: AccessStatus.UNKNOWN
}

fun getAppointmentStatus(status: String): AppointmentStatus {
    return AppointmentStatus.entries.find { it.name.equals(status, ignoreCase = true) } ?: AppointmentStatus.UNKNOWN
}

fun getGender(status: String?): Gender {
    return Gender.entries.find { it.name.equals(status, ignoreCase = true) } ?: Gender.UNKNOWN
}

fun getInsuranceProvider(provider: String?): InsuranceCompany? {
    return InsuranceCompany.entries.find { it.name.equals(provider, ignoreCase = true) }
}

fun getBloodType(status: String?): BloodType {
    return BloodType.entries.find { it.name.equals(status, ignoreCase = true) } ?: BloodType.UNKNOWN
}

fun getWeekDay(status: String): WeekDay {
    return WeekDay.entries.find { it.name.equals(status, ignoreCase = true) } ?: WeekDay.UNKNOWN
}

private val apiFormatter = DateTimeFormatter.ISO_LOCAL_TIME
private val uiFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun String.toDisplayTime(): String =
    LocalTime.parse(this, apiFormatter).format(uiFormatter)

@Composable
fun AppointmentStatus.toColor(): Color {
    val colors = LocalExtendedColors.current
    return when (this) {
        AppointmentStatus.PENDING -> colors.statusPending
        AppointmentStatus.CONFIRMED -> colors.statusConfirmed
        AppointmentStatus.REJECTED -> colors.statusRejected
        AppointmentStatus.CANCELLED -> colors.statusCancelled
        AppointmentStatus.COMPLETED -> colors.statusCompleted
        else -> colors.statusCancelled
    }
}

fun AppointmentStatus.label(): StringResource = when (this) {
    AppointmentStatus.PENDING -> UiRes.string.appointment_status_pending
    AppointmentStatus.CONFIRMED -> UiRes.string.appointment_status_confirmed
    AppointmentStatus.REJECTED -> UiRes.string.appointment_status_rejected
    AppointmentStatus.CANCELLED -> UiRes.string.appointment_status_cancelled
    AppointmentStatus.COMPLETED -> UiRes.string.appointment_status_completed
    AppointmentStatus.UNKNOWN -> UiRes.string.appointment_status_unknown
}

fun AppLanguage.label(): StringResource = when (this) {
    AppLanguage.SYSTEM -> UiRes.string.language_system
    AppLanguage.ENGLISH -> UiRes.string.language_english
    AppLanguage.UKRAINIAN -> UiRes.string.language_ukrainian
    AppLanguage.RUSSIAN -> UiRes.string.language_russian
    AppLanguage.SLOVAK -> UiRes.string.language_slovak
}

sealed class TimeAgo {
    data object JustNow : TimeAgo()
    data class Minutes(val value: Long) : TimeAgo()
    data class Hours(val value: Long) : TimeAgo()
    data class Days(val value: Long) : TimeAgo()
    data class Date(val value: String) : TimeAgo()
}

fun formatTimeAgo(createdAt: String): TimeAgo {
    val instant = Instant.parse(createdAt)
    val diff = Clock.System.now().toEpochMilliseconds() - instant.toEpochMilliseconds()

    val minutes = diff / 1000 / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> TimeAgo.JustNow
        minutes < 60 -> TimeAgo.Minutes(minutes)
        hours < 24 -> TimeAgo.Hours(hours)
        days < 7 -> TimeAgo.Days(days)
        else -> {
            val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            TimeAgo.Date("${dt.day}.${dt.month.number.toString().padStart(2, '0')}.${dt.year}")
        }
    }
}

@Composable
fun TimeAgo.toText(): String {
    return when (this) {
        is TimeAgo.JustNow -> stringResource(UiRes.string.just_now)
        is TimeAgo.Minutes -> stringResource(UiRes.string.m_ago, value)
        is TimeAgo.Hours -> stringResource(UiRes.string.h_ago, value)
        is TimeAgo.Days -> stringResource(UiRes.string.d_ago, value)
        is TimeAgo.Date -> value
    }
}

@Composable
fun BookingStep.titleRes(): String = when (this) {
    BookingStep.Doctor -> stringResource(UiRes.string.doctor)
    BookingStep.Date -> stringResource(UiRes.string.date)
    BookingStep.Time -> stringResource(UiRes.string.time)
    BookingStep.Confirm -> stringResource(UiRes.string.confirm)
}

@Composable
fun WeekDay.shortName(): String = when (this) {
    WeekDay.MONDAY -> stringResource(UiRes.string.monday_short)
    WeekDay.TUESDAY -> stringResource(UiRes.string.tuesday_short)
    WeekDay.WEDNESDAY -> stringResource(UiRes.string.wednesday_short)
    WeekDay.THURSDAY -> stringResource(UiRes.string.thursday_short)
    WeekDay.FRIDAY -> stringResource(UiRes.string.friday_short)
    WeekDay.SATURDAY -> stringResource(UiRes.string.saturday_short)
    WeekDay.SUNDAY -> stringResource(UiRes.string.sunday_short)
    WeekDay.UNKNOWN -> "-"
}

@Composable
fun WeekDay.fullName(): String = when (this) {
    WeekDay.MONDAY -> stringResource(UiRes.string.monday_full)
    WeekDay.TUESDAY -> stringResource(UiRes.string.tuesday_full)
    WeekDay.WEDNESDAY -> stringResource(UiRes.string.wednesday_full)
    WeekDay.THURSDAY -> stringResource(UiRes.string.thursday_full)
    WeekDay.FRIDAY -> stringResource(UiRes.string.friday_full)
    WeekDay.SATURDAY -> stringResource(UiRes.string.saturday_full)
    WeekDay.SUNDAY -> stringResource(UiRes.string.sunday_full)
    WeekDay.UNKNOWN -> "-"
}

fun extractDate(datetime: String): String {
    val instant = Instant.parse(datetime)
    val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    return "${dt.day.toString().padStart(2, '0')}.${dt.month.number.toString().padStart(2, '0')}.${dt.year}"
}

fun extractTime(datetime: String): String {
    val instant = Instant.parse(datetime)
    val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    return "${dt.hour.toString().padStart(2, '0')}:${dt.minute.toString().padStart(2, '0')}"
}
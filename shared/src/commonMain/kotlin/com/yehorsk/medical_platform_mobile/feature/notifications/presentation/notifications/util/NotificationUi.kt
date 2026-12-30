package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.NotificationType
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.calendar_month_24px
import medicalplatformmobile.shared.generated.resources.chat_24px
import medicalplatformmobile.shared.generated.resources.devices_24px
import medicalplatformmobile.shared.generated.resources.notification_appointment_cancelled
import medicalplatformmobile.shared.generated.resources.notification_appointment_confirmed
import medicalplatformmobile.shared.generated.resources.notification_appointment_rejected
import medicalplatformmobile.shared.generated.resources.notification_appointment_reminder
import medicalplatformmobile.shared.generated.resources.notification_appointment_requested
import medicalplatformmobile.shared.generated.resources.notification_appointment_rescheduled
import medicalplatformmobile.shared.generated.resources.notification_attachment_scan_failed
import medicalplatformmobile.shared.generated.resources.medical_information_24px
import medicalplatformmobile.shared.generated.resources.notification_medical_record_corrected
import medicalplatformmobile.shared.generated.resources.notification_medical_record_corrected_text
import medicalplatformmobile.shared.generated.resources.notification_medical_record_entered_in_error
import medicalplatformmobile.shared.generated.resources.notification_medical_record_entered_in_error_text
import medicalplatformmobile.shared.generated.resources.notification_new_message
import medicalplatformmobile.shared.generated.resources.notification_new_sign_in
import medicalplatformmobile.shared.generated.resources.notification_new_sign_in_text
import medicalplatformmobile.shared.generated.resources.notifications
import medicalplatformmobile.shared.generated.resources.notifications_24px
import medicalplatformmobile.shared.generated.resources.shield_24px

import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun NotificationType.icon(): Painter = painterResource(
    when (this) {
        NotificationType.NEW_MESSAGE -> UiRes.drawable.chat_24px
        NotificationType.ATTACHMENT_SCAN_FAILED -> UiRes.drawable.shield_24px
        NotificationType.NEW_SIGN_IN -> UiRes.drawable.devices_24px
        NotificationType.MEDICAL_RECORD_CORRECTED,
        NotificationType.MEDICAL_RECORD_ENTERED_IN_ERROR -> UiRes.drawable.medical_information_24px
        NotificationType.UNKNOWN -> UiRes.drawable.notifications_24px
        else -> UiRes.drawable.calendar_month_24px
    }
)

@Composable
fun NotificationType.title(): String = stringResource(
    when (this) {
        NotificationType.NEW_MESSAGE -> UiRes.string.notification_new_message
        NotificationType.APPOINTMENT_REQUESTED -> UiRes.string.notification_appointment_requested
        NotificationType.APPOINTMENT_RESCHEDULED -> UiRes.string.notification_appointment_rescheduled
        NotificationType.APPOINTMENT_CONFIRMED -> UiRes.string.notification_appointment_confirmed
        NotificationType.APPOINTMENT_REJECTED -> UiRes.string.notification_appointment_rejected
        NotificationType.APPOINTMENT_CANCELLED -> UiRes.string.notification_appointment_cancelled
        NotificationType.APPOINTMENT_REMINDER -> UiRes.string.notification_appointment_reminder
        NotificationType.ATTACHMENT_SCAN_FAILED -> UiRes.string.notification_attachment_scan_failed
        NotificationType.NEW_SIGN_IN -> UiRes.string.notification_new_sign_in
        NotificationType.MEDICAL_RECORD_CORRECTED -> UiRes.string.notification_medical_record_corrected
        NotificationType.MEDICAL_RECORD_ENTERED_IN_ERROR -> UiRes.string.notification_medical_record_entered_in_error
        NotificationType.UNKNOWN -> UiRes.string.notifications
    }
)

@Composable
fun NotificationType.text(): String? = when (this) {
    NotificationType.NEW_SIGN_IN -> stringResource(UiRes.string.notification_new_sign_in_text)
    NotificationType.MEDICAL_RECORD_CORRECTED ->
        stringResource(UiRes.string.notification_medical_record_corrected_text)
    NotificationType.MEDICAL_RECORD_ENTERED_IN_ERROR ->
        stringResource(UiRes.string.notification_medical_record_entered_in_error_text)
    else -> null
}

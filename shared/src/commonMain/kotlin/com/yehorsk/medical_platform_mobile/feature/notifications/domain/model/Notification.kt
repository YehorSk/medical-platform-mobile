package com.yehorsk.medical_platform_mobile.feature.notifications.domain.model

import kotlin.time.Instant

data class Notification(
    val id: String,
    val type: NotificationType,
    val referenceId: String,
    val createdAt: Instant,
    val isRead: Boolean
)

enum class NotificationType {
    NEW_MESSAGE,
    APPOINTMENT_REQUESTED, APPOINTMENT_RESCHEDULED, APPOINTMENT_CONFIRMED,
    APPOINTMENT_REJECTED, APPOINTMENT_CANCELLED, APPOINTMENT_REMINDER,
    ATTACHMENT_SCAN_FAILED,
    NEW_SIGN_IN,
    MEDICAL_RECORD_CORRECTED, MEDICAL_RECORD_ENTERED_IN_ERROR,
    UNKNOWN
}

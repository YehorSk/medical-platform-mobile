package com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers

import com.yehorsk.medical_platform_mobile.core.data.mappers.enumOrUnknown
import com.yehorsk.medical_platform_mobile.core.data.mappers.toInstantOrNull
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import com.yehorsk.medical_platform_mobile.feature.notifications.data.dto.NotificationDto
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationEntity
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.NotificationType
import kotlin.time.Instant

fun String.toNotificationType(): NotificationType = enumOrUnknown(this, NotificationType.UNKNOWN)

// Null when createdAt can't be parsed, so one bad item doesn't break the list.
fun NotificationDto.toNotificationOrNull(): Notification? {
    val createdAt = createdAt.toInstantOrNull() ?: return null
    return Notification(
        id = id,
        type = type.toNotificationType(),
        referenceId = referenceId,
        createdAt = createdAt,
        isRead = read
    )
}

fun NotificationEntity.toNotification(): Notification = Notification(
    id = id,
    type = type.toNotificationType(),
    referenceId = referenceId,
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    isRead = isRead
)

fun Notification.toPushTarget(): PushTarget? = when (type) {
    NotificationType.NEW_MESSAGE -> PushTarget.Chat(referenceId)
    NotificationType.APPOINTMENT_REQUESTED,
    NotificationType.APPOINTMENT_RESCHEDULED,
    NotificationType.APPOINTMENT_CONFIRMED,
    NotificationType.APPOINTMENT_REJECTED,
    NotificationType.APPOINTMENT_CANCELLED,
    NotificationType.APPOINTMENT_REMINDER -> PushTarget.Appointment(referenceId)
    NotificationType.ATTACHMENT_SCAN_FAILED -> PushTarget.MedicalRecords
    NotificationType.NEW_SIGN_IN -> PushTarget.Devices(referenceId)
    NotificationType.MEDICAL_RECORD_CORRECTED,
    NotificationType.MEDICAL_RECORD_ENTERED_IN_ERROR -> PushTarget.MedicalRecord(referenceId)
    NotificationType.UNKNOWN -> null
}

fun Notification.toEntity(): NotificationEntity = NotificationEntity(
    id = id,
    type = type.name,
    referenceId = referenceId,
    createdAt = createdAt.toEpochMilliseconds(),
    isRead = isRead
)

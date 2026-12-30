package com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers

import com.yehorsk.medical_platform_mobile.core.domain.push.PushPayload
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.NotificationType
import kotlin.time.Instant

fun Map<String, String?>.toNotificationOrNull(receivedAt: Instant): Notification? {
    val id = this[PushPayload.KEY_NOTIFICATION_ID]?.takeIf(PushPayload::isUuid) ?: return null
    val type = this[PushPayload.KEY_TYPE]?.toNotificationType() ?: return null
    val referenceKey = when (type) {
        NotificationType.NEW_MESSAGE -> PushPayload.KEY_CONVERSATION_ID
        NotificationType.ATTACHMENT_SCAN_FAILED,
        NotificationType.MEDICAL_RECORD_CORRECTED,
        NotificationType.MEDICAL_RECORD_ENTERED_IN_ERROR -> PushPayload.KEY_MEDICAL_RECORD_ID
        NotificationType.NEW_SIGN_IN -> PushPayload.KEY_SESSION_ID
        NotificationType.UNKNOWN -> return null
        else -> PushPayload.KEY_APPOINTMENT_ID
    }
    val referenceId = this[referenceKey]?.takeIf(PushPayload::isUuid) ?: return null
    return Notification(
        id = id,
        type = type,
        referenceId = referenceId,
        createdAt = receivedAt,
        isRead = false
    )
}

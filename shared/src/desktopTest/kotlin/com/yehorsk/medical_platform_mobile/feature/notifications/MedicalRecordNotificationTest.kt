package com.yehorsk.medical_platform_mobile.feature.notifications

import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.push.PushPayload
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import com.yehorsk.medical_platform_mobile.feature.notifications.data.dto.NotificationDto
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toNotificationOrNull
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toPushTarget
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.navigation.toScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class MedicalRecordNotificationTest {

    private val recordId = "c0ddb375-eea0-4b93-9fe3-ea214fb961d4"
    private val types = listOf("MEDICAL_RECORD_CORRECTED", "MEDICAL_RECORD_ENTERED_IN_ERROR")

    private fun push(type: String) = mapOf(
        "type" to type,
        "medicalRecordId" to recordId,
        "notificationId" to "3f0c9a52-7d0e-4b57-9a43-0d6f1c0b8e11"
    )

    @Test
    fun tappedPushOpensTheRecordInTheUsersOwnGraph() = types.forEach { type ->
        val target = PushPayload.toTarget(push(type).filterKeys { it in PushPayload.keys })
        assertEquals(PushTarget.MedicalRecord(recordId), target)
        assertEquals(Screen.PatientMedicalRecordDetails(recordId), target?.toScreen(UserRole.PATIENT))
        assertEquals(Screen.DoctorMedicalRecordDetails(recordId), target?.toScreen(UserRole.DOCTOR))
    }

    @Test
    fun malformedRecordIdOpensNothing() = types.forEach { type ->
        assertNull(PushPayload.toTarget(push(type) + ("medicalRecordId" to "not-a-uuid")))
    }

    @Test
    fun receivedPushAndHistoryItemPointToTheRecord() = types.forEach { type ->
        val received = push(type).toNotificationOrNull(Instant.parse("2026-12-30T10:00:00Z"))
        assertEquals(type, received?.type?.name)
        assertEquals(recordId, received?.referenceId)

        val fromHistory = NotificationDto(
            id = "1", type = type, referenceId = recordId, createdAt = "2026-12-30T10:00:00Z", read = false
        ).toNotificationOrNull()
        assertEquals(PushTarget.MedicalRecord(recordId), fromHistory?.toPushTarget())
    }
}

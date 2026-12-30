package com.yehorsk.medical_platform_mobile.core.domain.push

sealed interface PushTarget {
    data class Chat(val conversationId: String) : PushTarget
    data class Appointment(val appointmentId: String) : PushTarget
    data object MedicalRecords : PushTarget
    data class MedicalRecord(val recordId: String) : PushTarget
    data class Devices(val newSessionId: String) : PushTarget
}

object PushPayload {

    const val KEY_TYPE = "type"
    const val KEY_CONVERSATION_ID = "conversationId"
    const val KEY_APPOINTMENT_ID = "appointmentId"
    const val KEY_MEDICAL_RECORD_ID = "medicalRecordId"
    const val KEY_SESSION_ID = "sessionId"
    const val KEY_NOTIFICATION_ID = "notificationId"

    private const val TYPE_NEW_MESSAGE = "NEW_MESSAGE"
    private const val TYPE_ATTACHMENT_SCAN_FAILED = "ATTACHMENT_SCAN_FAILED"
    private const val TYPE_NEW_SIGN_IN = "NEW_SIGN_IN"
    private const val TYPE_MEDICAL_RECORD_CORRECTED = "MEDICAL_RECORD_CORRECTED"
    private const val TYPE_MEDICAL_RECORD_ENTERED_IN_ERROR = "MEDICAL_RECORD_ENTERED_IN_ERROR"
    private const val APPOINTMENT_TYPE_PREFIX = "APPOINTMENT_"

    private val uuidRegex = Regex(
        "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    )

    val keys = listOf(KEY_TYPE, KEY_CONVERSATION_ID, KEY_APPOINTMENT_ID, KEY_MEDICAL_RECORD_ID, KEY_SESSION_ID)

    /**
     * Maps the FCM `data` block to a navigation target. Returns null for unknown types or
     * malformed ids; the app then just opens normally. Ids are only format-checked here:
     * the screens load data through the authenticated API, which enforces access.
     */
    fun toTarget(data: Map<String, String?>): PushTarget? {
        val type = data[KEY_TYPE] ?: return null
        return when {
            type == TYPE_NEW_MESSAGE ->
                data[KEY_CONVERSATION_ID]?.takeIf(::isUuid)?.let(PushTarget::Chat)
            type == TYPE_ATTACHMENT_SCAN_FAILED -> PushTarget.MedicalRecords
            type == TYPE_MEDICAL_RECORD_CORRECTED || type == TYPE_MEDICAL_RECORD_ENTERED_IN_ERROR ->
                data[KEY_MEDICAL_RECORD_ID]?.takeIf(::isUuid)?.let(PushTarget::MedicalRecord)
            type == TYPE_NEW_SIGN_IN ->
                data[KEY_SESSION_ID]?.takeIf(::isUuid)?.let(PushTarget::Devices)
            type.startsWith(APPOINTMENT_TYPE_PREFIX) ->
                data[KEY_APPOINTMENT_ID]?.takeIf(::isUuid)?.let(PushTarget::Appointment)
            else -> null
        }
    }

    /** Key that groups notifications about the same chat / appointment / record, mirroring the backend's collapse_key. */
    fun groupKey(data: Map<String, String?>): String? {
        data[KEY_CONVERSATION_ID]?.let { return it }
        data[KEY_APPOINTMENT_ID]?.let { return "appointment-$it" }
        data[KEY_MEDICAL_RECORD_ID]?.let { return "medical-record-$it" }
        data[KEY_SESSION_ID]?.let { return "sign-in-$it" }
        return null
    }

    internal fun isUuid(value: String): Boolean = uuidRegex.matches(value)

}

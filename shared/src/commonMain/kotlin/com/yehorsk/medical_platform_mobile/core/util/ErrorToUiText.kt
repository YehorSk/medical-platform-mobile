package com.yehorsk.medical_platform_mobile.core.util

import com.yehorsk.medical_platform_mobile.util.UiText
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.*

fun DataError.toUiText(): UiText {
    if (this is DataError.Remote.ServerMessage) return UiText.DynamicString(message)
    val resource = when(this) {
        DataError.Local.DISK_FULL -> UiRes.string.error_disk_full
        DataError.Local.NOT_FOUND -> UiRes.string.error_not_found
        DataError.Local.UNKNOWN -> UiRes.string.error_unknown
        DataError.Remote.Status.BAD_REQUEST -> UiRes.string.error_bad_request
        DataError.Remote.Status.REQUEST_TIMEOUT -> UiRes.string.error_request_timeout
        DataError.Remote.Status.UNAUTHORIZED -> UiRes.string.error_unauthorized
        DataError.Remote.Status.FORBIDDEN -> UiRes.string.error_forbidden
        DataError.Remote.Status.DOCTOR_NOT_APPROVED -> UiRes.string.error_doctor_not_approved
        DataError.Remote.Status.NOT_FOUND -> UiRes.string.error_not_found
        DataError.Remote.Status.CONFLICT -> UiRes.string.error_conflict
        DataError.Remote.Status.TOO_MANY_REQUESTS -> UiRes.string.error_too_many_requests
        DataError.Remote.Status.NO_INTERNET -> UiRes.string.error_no_internet
        DataError.Remote.Status.PAYLOAD_TOO_LARGE -> UiRes.string.error_payload_too_large
        DataError.Remote.Status.SERVER_ERROR -> UiRes.string.error_server
        DataError.Remote.Status.SERVICE_UNAVAILABLE -> UiRes.string.error_service_unavailable
        DataError.Remote.Status.SERIALIZATION -> UiRes.string.error_serialization
        DataError.Remote.Status.RESET_CODE_EXPIRED -> UiRes.string.error_reset_code_expired
        DataError.Remote.Status.RESET_CODE_TOO_MANY_ATTEMPTS -> UiRes.string.error_reset_too_many_attempts
        DataError.Remote.Status.SCHEDULE_CONFLICTS_WITH_APPOINTMENTS -> UiRes.string.error_schedule_conflicts_with_appointments
        DataError.Remote.Status.MEDICAL_RECORD_VERSION_CONFLICT -> UiRes.string.error_medical_record_version_conflict
        DataError.Remote.Status.MEDICAL_RECORD_ENTERED_IN_ERROR -> UiRes.string.error_medical_record_entered_in_error
        DataError.Remote.Status.MEDICAL_RECORD_NOT_CHANGED -> UiRes.string.error_medical_record_not_changed
        DataError.Remote.Status.UNKNOWN -> UiRes.string.error_unknown
        DataError.Connection.NOT_CONNECTED -> UiRes.string.error_no_internet
        DataError.Connection.MESSAGE_SEND_FAILED -> UiRes.string.error_unable_to_send_message
        is DataError.Remote.ValidationError -> UiRes.string.validation_error
        is DataError.Remote.ServerMessage -> UiRes.string.error_unknown
    }
    return UiText.Resource(resource)
}

fun Throwable.toUiText(): UiText =
    ((this as? DataErrorException)?.error ?: DataError.Remote.Status.UNKNOWN).toUiText()

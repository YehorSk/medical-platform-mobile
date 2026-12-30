package com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import com.yehorsk.medical_platform_mobile.core.domain.model.AuditLogOutcome
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLog
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogAction
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogActor
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogActorRole
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogSubject
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.audit_action_add_files
import medicalplatformmobile.shared.generated.resources.audit_action_create
import medicalplatformmobile.shared.generated.resources.audit_action_delete
import medicalplatformmobile.shared.generated.resources.audit_action_download_pdf
import medicalplatformmobile.shared.generated.resources.audit_action_mark_record_error
import medicalplatformmobile.shared.generated.resources.audit_action_read
import medicalplatformmobile.shared.generated.resources.audit_action_request_pdf
import medicalplatformmobile.shared.generated.resources.audit_action_send_message
import medicalplatformmobile.shared.generated.resources.audit_action_unknown
import medicalplatformmobile.shared.generated.resources.audit_action_update
import medicalplatformmobile.shared.generated.resources.audit_added_files
import medicalplatformmobile.shared.generated.resources.audit_changed_appointment
import medicalplatformmobile.shared.generated.resources.audit_corrected_record
import medicalplatformmobile.shared.generated.resources.audit_created_record
import medicalplatformmobile.shared.generated.resources.audit_deleted_pdf
import medicalplatformmobile.shared.generated.resources.audit_downloaded_pdf
import medicalplatformmobile.shared.generated.resources.audit_generic_activity
import medicalplatformmobile.shared.generated.resources.audit_marked_record_error
import medicalplatformmobile.shared.generated.resources.audit_opened_chat
import medicalplatformmobile.shared.generated.resources.audit_requested_pdf
import medicalplatformmobile.shared.generated.resources.audit_resource_access
import medicalplatformmobile.shared.generated.resources.audit_resource_appointment
import medicalplatformmobile.shared.generated.resources.audit_resource_chat
import medicalplatformmobile.shared.generated.resources.audit_resource_files
import medicalplatformmobile.shared.generated.resources.audit_resource_medical_card
import medicalplatformmobile.shared.generated.resources.audit_resource_medical_record
import medicalplatformmobile.shared.generated.resources.audit_resource_other
import medicalplatformmobile.shared.generated.resources.audit_resource_pdf
import medicalplatformmobile.shared.generated.resources.audit_role_admin
import medicalplatformmobile.shared.generated.resources.audit_role_doctor
import medicalplatformmobile.shared.generated.resources.audit_role_patient
import medicalplatformmobile.shared.generated.resources.audit_sent_message
import medicalplatformmobile.shared.generated.resources.audit_tried_access_pdf
import medicalplatformmobile.shared.generated.resources.audit_tried_add_files
import medicalplatformmobile.shared.generated.resources.audit_tried_change_access
import medicalplatformmobile.shared.generated.resources.audit_tried_change_appointment
import medicalplatformmobile.shared.generated.resources.audit_tried_correct_record
import medicalplatformmobile.shared.generated.resources.audit_tried_create_record
import medicalplatformmobile.shared.generated.resources.audit_tried_generic
import medicalplatformmobile.shared.generated.resources.audit_tried_mark_record_error
import medicalplatformmobile.shared.generated.resources.audit_tried_open_chat
import medicalplatformmobile.shared.generated.resources.audit_tried_send_message
import medicalplatformmobile.shared.generated.resources.audit_tried_view_appointment
import medicalplatformmobile.shared.generated.resources.audit_tried_view_card
import medicalplatformmobile.shared.generated.resources.audit_tried_view_files
import medicalplatformmobile.shared.generated.resources.audit_tried_view_record
import medicalplatformmobile.shared.generated.resources.audit_viewed_appointment
import medicalplatformmobile.shared.generated.resources.audit_viewed_card
import medicalplatformmobile.shared.generated.resources.audit_viewed_files
import medicalplatformmobile.shared.generated.resources.audit_viewed_record
import medicalplatformmobile.shared.generated.resources.calendar_month_24px
import medicalplatformmobile.shared.generated.resources.chat_24px
import medicalplatformmobile.shared.generated.resources.edit_24px
import medicalplatformmobile.shared.generated.resources.files_24px
import medicalplatformmobile.shared.generated.resources.history_24px
import medicalplatformmobile.shared.generated.resources.shield_24px
import medicalplatformmobile.shared.generated.resources.visibility_24px
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Shared by the card access list and its details screen

private val recordChanges = setOf(AuditLogAction.CREATE, AuditLogAction.UPDATE, AuditLogAction.DELETE)

@Composable
fun AuditLog.icon(): Painter = painterResource(
    when {
        outcome.isWarning -> UiRes.drawable.shield_24px
        subject == AuditLogSubject.CONVERSATION -> UiRes.drawable.chat_24px
        subject == AuditLogSubject.APPOINTMENT -> UiRes.drawable.calendar_month_24px
        subject == AuditLogSubject.ATTACHMENT || subject == AuditLogSubject.PDF_EXPORT -> UiRes.drawable.files_24px
        subject == AuditLogSubject.MEDICAL_RECORD && action in recordChanges -> UiRes.drawable.edit_24px
        subject == AuditLogSubject.MEDICAL_CARD || subject == AuditLogSubject.MEDICAL_RECORD ->
            UiRes.drawable.visibility_24px
        else -> UiRes.drawable.history_24px
    }
)

@Composable
fun AuditLog.title(): String = stringResource(
    when {
        outcome.isWarning -> attemptTitle()
        outcome == AuditLogOutcome.SUCCESS -> successTitle()
        else -> UiRes.string.audit_generic_activity
    },
    actor.name
)

private fun AuditLog.successTitle(): StringResource = when (subject) {
    AuditLogSubject.MEDICAL_CARD -> UiRes.string.audit_viewed_card
    AuditLogSubject.MEDICAL_RECORD -> when (action) {
        AuditLogAction.CREATE -> UiRes.string.audit_created_record
        AuditLogAction.UPDATE -> UiRes.string.audit_corrected_record
        AuditLogAction.DELETE -> UiRes.string.audit_marked_record_error
        else -> UiRes.string.audit_viewed_record
    }
    AuditLogSubject.ATTACHMENT ->
        if (action == AuditLogAction.UPDATE) UiRes.string.audit_added_files else UiRes.string.audit_viewed_files
    AuditLogSubject.APPOINTMENT ->
        if (action == AuditLogAction.READ) UiRes.string.audit_viewed_appointment
        else UiRes.string.audit_changed_appointment
    AuditLogSubject.CONVERSATION ->
        if (action == AuditLogAction.CREATE) UiRes.string.audit_sent_message else UiRes.string.audit_opened_chat
    AuditLogSubject.PDF_EXPORT -> when (action) {
        AuditLogAction.EXPORT_REQUESTED -> UiRes.string.audit_requested_pdf
        AuditLogAction.EXPORT_DOWNLOADED -> UiRes.string.audit_downloaded_pdf
        AuditLogAction.DELETE -> UiRes.string.audit_deleted_pdf
        else -> UiRes.string.audit_generic_activity
    }
    AuditLogSubject.DOCTOR_ACCESS, AuditLogSubject.UNKNOWN -> UiRes.string.audit_generic_activity
}

/** Blocked or failed; the badge next to the title says which */
private fun AuditLog.attemptTitle(): StringResource = when (subject) {
    AuditLogSubject.MEDICAL_CARD -> UiRes.string.audit_tried_view_card
    AuditLogSubject.MEDICAL_RECORD -> when (action) {
        AuditLogAction.CREATE -> UiRes.string.audit_tried_create_record
        AuditLogAction.UPDATE -> UiRes.string.audit_tried_correct_record
        AuditLogAction.DELETE -> UiRes.string.audit_tried_mark_record_error
        else -> UiRes.string.audit_tried_view_record
    }
    AuditLogSubject.ATTACHMENT ->
        if (action == AuditLogAction.UPDATE) UiRes.string.audit_tried_add_files
        else UiRes.string.audit_tried_view_files
    AuditLogSubject.APPOINTMENT ->
        if (action == AuditLogAction.READ) UiRes.string.audit_tried_view_appointment
        else UiRes.string.audit_tried_change_appointment
    AuditLogSubject.CONVERSATION ->
        if (action == AuditLogAction.CREATE) UiRes.string.audit_tried_send_message
        else UiRes.string.audit_tried_open_chat
    AuditLogSubject.PDF_EXPORT -> UiRes.string.audit_tried_access_pdf
    AuditLogSubject.DOCTOR_ACCESS -> UiRes.string.audit_tried_change_access
    AuditLogSubject.UNKNOWN -> UiRes.string.audit_tried_generic
}

@Composable
fun AuditLogActor.roleLabel(): String? = when (role) {
    AuditLogActorRole.DOCTOR -> stringResource(UiRes.string.audit_role_doctor)
    AuditLogActorRole.PATIENT -> stringResource(UiRes.string.audit_role_patient)
    AuditLogActorRole.ADMIN -> stringResource(UiRes.string.audit_role_admin)
    AuditLogActorRole.UNKNOWN -> null
}

@Composable
fun AuditLogActor.subtitle(): String = listOfNotNull(name, roleLabel()).joinToString(" · ")

// Neutral wording ("Viewing", not "Viewed"), because it's also shown for blocked attempts
@Composable
fun AuditLog.actionLabel(): String = stringResource(
    when (action) {
        AuditLogAction.READ -> UiRes.string.audit_action_read
        AuditLogAction.CREATE ->
            if (subject == AuditLogSubject.CONVERSATION) UiRes.string.audit_action_send_message
            else UiRes.string.audit_action_create
        AuditLogAction.UPDATE ->
            if (subject == AuditLogSubject.ATTACHMENT) UiRes.string.audit_action_add_files
            else UiRes.string.audit_action_update
        AuditLogAction.DELETE ->
            if (subject == AuditLogSubject.MEDICAL_RECORD) UiRes.string.audit_action_mark_record_error
            else UiRes.string.audit_action_delete
        AuditLogAction.EXPORT_REQUESTED -> UiRes.string.audit_action_request_pdf
        AuditLogAction.EXPORT_DOWNLOADED -> UiRes.string.audit_action_download_pdf
        AuditLogAction.UNKNOWN -> UiRes.string.audit_action_unknown
    }
)

@Composable
fun AuditLog.resourceLabel(): String = stringResource(
    when (subject) {
        AuditLogSubject.MEDICAL_CARD -> UiRes.string.audit_resource_medical_card
        AuditLogSubject.MEDICAL_RECORD -> UiRes.string.audit_resource_medical_record
        AuditLogSubject.ATTACHMENT -> UiRes.string.audit_resource_files
        AuditLogSubject.APPOINTMENT -> UiRes.string.audit_resource_appointment
        AuditLogSubject.CONVERSATION -> UiRes.string.audit_resource_chat
        AuditLogSubject.PDF_EXPORT -> UiRes.string.audit_resource_pdf
        AuditLogSubject.DOCTOR_ACCESS -> UiRes.string.audit_resource_access
        AuditLogSubject.UNKNOWN -> UiRes.string.audit_resource_other
    }
)

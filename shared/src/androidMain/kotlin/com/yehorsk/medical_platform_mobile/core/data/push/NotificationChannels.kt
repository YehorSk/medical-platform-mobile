package com.yehorsk.medical_platform_mobile.core.data.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import com.yehorsk.medical_platform_mobile.shared.R
import com.yehorsk.medical_platform_mobile.core.ui.locale.withAppLocale

// Channel ids must match android.notification.channel_id sent by the backend.
object NotificationChannels {

    const val MESSAGES = "messages"
    const val APPOINTMENTS = "appointments"
    const val MEDICAL_RECORDS = "medical_records"
    const val ACCOUNT_SECURITY = "account_security"

    // Created at app start so they exist before the system shows a background push.
    fun createAll(baseContext: Context) {
        val context = baseContext.withAppLocale()
        val manager = context.getSystemService<NotificationManager>() ?: return
        manager.createNotificationChannels(
            listOf(
                channel(context, MESSAGES, R.string.notification_channel_messages, R.string.notification_channel_messages_description),
                channel(context, APPOINTMENTS, R.string.notification_channel_appointments, R.string.notification_channel_appointments_description),
                channel(context, MEDICAL_RECORDS, R.string.notification_channel_medical_records, R.string.notification_channel_medical_records_description),
                channel(context, ACCOUNT_SECURITY, R.string.notification_channel_account_security, R.string.notification_channel_account_security_description)
            )
        )
    }

    fun forType(type: String?): String = when {
        type == "NEW_MESSAGE" -> MESSAGES
        type == "ATTACHMENT_SCAN_FAILED" ||
                type == "MEDICAL_RECORD_CORRECTED" ||
                type == "MEDICAL_RECORD_ENTERED_IN_ERROR" -> MEDICAL_RECORDS
        type == "NEW_SIGN_IN" -> ACCOUNT_SECURITY
        else -> APPOINTMENTS
    }

    private fun channel(context: Context, id: String, name: Int, description: Int) =
        NotificationChannel(id, context.getString(name), NotificationManager.IMPORTANCE_HIGH).apply {
            this.description = context.getString(description)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PRIVATE
        }

}

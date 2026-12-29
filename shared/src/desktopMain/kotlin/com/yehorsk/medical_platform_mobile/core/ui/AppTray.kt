package com.yehorsk.medical_platform_mobile.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Notification
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.rememberTrayState
import com.yehorsk.medical_platform_mobile.core.data.push.PendingPushNavigation
import com.yehorsk.medical_platform_mobile.core.domain.push.PushPayload
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import com.yehorsk.medical_platform_mobile.core.util.ActiveChatTracker
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.app_name
import medicalplatformmobile.shared.generated.resources.stethoscope_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun ApplicationScope.AppTray(
    onOpenApp: () -> Unit,
    chatConnectionClient: ChatConnectionClient = koinInject(),
    pendingPushNavigation: PendingPushNavigation = koinInject()
) {
    val trayState = rememberTrayState()
    var lastTarget by remember { mutableStateOf<PushTarget?>(null) }

    Tray(
        icon = painterResource(UiRes.drawable.stethoscope_24px),
        state = trayState,
        tooltip = stringResource(UiRes.string.app_name),
        onAction = {
            lastTarget?.let(pendingPushNavigation::set)
            lastTarget = null
            onOpenApp()
        }
    )

    LaunchedEffect(Unit) {
        chatConnectionClient.notifications.collect { notification ->
            val conversationId = notification.data["conversationId"]
            if (conversationId != null && ActiveChatTracker.isChatActive(conversationId)) return@collect
            lastTarget = PushPayload.toTarget(notification.data)
            trayState.sendNotification(
                Notification(notification.title, notification.body, Notification.Type.Info)
            )
        }
    }
}

package com.yehorsk.medical_platform_mobile.core.ui.components.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.discard_changes_description
import medicalplatformmobile.shared.generated.resources.discard_changes_discard
import medicalplatformmobile.shared.generated.resources.discard_changes_keep
import medicalplatformmobile.shared.generated.resources.discard_changes_title
import medicalplatformmobile.shared.generated.resources.leave_while_saving_description
import medicalplatformmobile.shared.generated.resources.leave_while_saving_leave
import medicalplatformmobile.shared.generated.resources.leave_while_saving_stay
import medicalplatformmobile.shared.generated.resources.leave_while_saving_title
import org.jetbrains.compose.resources.stringResource

class LeaveGuard {
    internal var askBeforeLeaving: ((onLeave: () -> Unit) -> Unit)? = null

    fun leave(onLeave: () -> Unit) {
        val ask = askBeforeLeaving
        if (ask != null) ask(onLeave) else onLeave()
    }
}

val LocalLeaveGuard = staticCompositionLocalOf { LeaveGuard() }

@Composable
fun rememberDiscardChangesGuard(
    hasUnsavedChanges: Boolean,
    isSaving: Boolean = false,
    handlesBack: Boolean = true,
    onLeave: () -> Unit
): () -> Unit {
    val guard = LocalLeaveGuard.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isEnabled = hasUnsavedChanges && lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }

    DisposableEffect(guard, isEnabled) {
        val ask: (() -> Unit) -> Unit = { pendingLeave = it }
        if (isEnabled) guard.askBeforeLeaving = ask
        onDispose {
            pendingLeave = null
            if (guard.askBeforeLeaving === ask) guard.askBeforeLeaving = null
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = isEnabled && handlesBack,
        onBackCompleted = { guard.leave(onLeave) }
    )

    pendingLeave?.let { leave ->
        DestructiveConfirmationDialog(
            title = stringResource(
                if (isSaving) UiRes.string.leave_while_saving_title else UiRes.string.discard_changes_title
            ),
            description = stringResource(
                if (isSaving) UiRes.string.leave_while_saving_description else UiRes.string.discard_changes_description
            ),
            confirmButtonText = stringResource(
                if (isSaving) UiRes.string.leave_while_saving_leave else UiRes.string.discard_changes_discard
            ),
            cancelButtonText = stringResource(
                if (isSaving) UiRes.string.leave_while_saving_stay else UiRes.string.discard_changes_keep
            ),
            onConfirmClick = {
                pendingLeave = null
                leave()
            },
            onCancelClick = { pendingLeave = null },
            onDismiss = { pendingLeave = null }
        )
    }

    return { guard.leave(onLeave) }
}

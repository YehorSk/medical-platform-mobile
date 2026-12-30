package com.yehorsk.medical_platform_mobile.core.ui.components.textfields

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager

@Composable
internal fun formKeyboardActions(onImeAction: (() -> Unit)?): KeyboardActions {
    val focusManager = LocalFocusManager.current
    return KeyboardActions(
        onNext = {
            if (onImeAction != null) onImeAction() else focusManager.moveFocus(FocusDirection.Down)
        },
        onDone = {
            focusManager.clearFocus()
            onImeAction?.invoke()
        }
    )
}

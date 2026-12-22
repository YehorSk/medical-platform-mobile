package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.theme.extended
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.terms_dialog_accept
import medicalplatformmobile.shared.generated.resources.terms_dialog_description
import medicalplatformmobile.shared.generated.resources.terms_dialog_later
import medicalplatformmobile.shared.generated.resources.terms_dialog_read
import medicalplatformmobile.shared.generated.resources.terms_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun TermsRequiredDialog(
    isAccepting: Boolean,
    onAcceptClick: () -> Unit,
    onReadTermsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 480.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(UiRes.string.terms_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.extended.textPrimary
            )
            Text(
                text = stringResource(UiRes.string.terms_dialog_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.extended.textSecondary
            )
            TextButton(onClick = onReadTermsClick) {
                Text(
                    text = stringResource(UiRes.string.terms_dialog_read),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DefaultButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(UiRes.string.terms_dialog_later),
                    onClick = onDismiss,
                    enabled = !isAccepting
                )
                DefaultButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(UiRes.string.terms_dialog_accept),
                    onClick = onAcceptClick,
                    loading = isAccepting
                )
            }
        }
    }
}

package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.doctor_data_access
import medicalplatformmobile.shared.generated.resources.doctor_data_access_granted
import medicalplatformmobile.shared.generated.resources.doctor_data_access_not_granted
import medicalplatformmobile.shared.generated.resources.grant_access
import medicalplatformmobile.shared.generated.resources.revoke_access
import medicalplatformmobile.shared.generated.resources.shield_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DataAccessCard(
    modifier: Modifier = Modifier,
    hasAccess: Boolean,
    enabled: Boolean,
    onGrantClicked: () -> Unit,
    onRevokeClicked: () -> Unit
) {
    DefaultContentCard(
        modifier = modifier,
        title = stringResource(UiRes.string.doctor_data_access),
        leadingIcon = painterResource(UiRes.drawable.shield_24px)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(
                    if (hasAccess) UiRes.string.doctor_data_access_granted
                    else UiRes.string.doctor_data_access_not_granted
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (hasAccess) {
                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    onClick = onRevokeClicked,
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (enabled) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        text = stringResource(UiRes.string.revoke_access),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            } else {
                DefaultButton(
                    onClick = onGrantClicked,
                    enabled = enabled,
                    text = stringResource(UiRes.string.grant_access)
                )
            }
        }
    }
}

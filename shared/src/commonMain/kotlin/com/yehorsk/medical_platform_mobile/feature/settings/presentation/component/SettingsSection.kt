package com.yehorsk.medical_platform_mobile.feature.settings.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.account_activity
import medicalplatformmobile.shared.generated.resources.history_24px
import medicalplatformmobile.shared.generated.resources.lock_24px
import medicalplatformmobile.shared.generated.resources.settings_change_password
import medicalplatformmobile.shared.generated.resources.settings_section_security
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

data class SettingsMenuSection(
    val title: StringResource,
    val items: List<SettingsMenuItem>
)

data class SettingsMenuItem(
    val title: StringResource,
    val icon: DrawableResource,
    val action: SettingsAction,
    val isDestructive: Boolean = false
)

@Composable
fun SettingsSection(
    modifier: Modifier = Modifier,
    section: SettingsMenuSection,
    onAction: (SettingsAction) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            modifier = Modifier.padding(start = 4.dp),
            text = stringResource(section.title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            section.items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                }
                SettingsListItem(
                    text = stringResource(item.title),
                    icon = painterResource(item.icon),
                    isDestructive = item.isDestructive,
                    onClick = { onAction(item.action) }
                )
            }
        }
    }
}

@Preview
@Composable
private fun SettingsSectionPreview() {
    AppTheme {
        SettingsSection(
            section = SettingsMenuSection(
                title = UiRes.string.settings_section_security,
                items = listOf(
                    SettingsMenuItem(UiRes.string.settings_change_password, UiRes.drawable.lock_24px, SettingsAction.GoToUpdatePwdScreen),
                    SettingsMenuItem(UiRes.string.account_activity, UiRes.drawable.history_24px, SettingsAction.GoToAccountActivityClicked)
                )
            ),
            onAction = {}
        )
    }
}

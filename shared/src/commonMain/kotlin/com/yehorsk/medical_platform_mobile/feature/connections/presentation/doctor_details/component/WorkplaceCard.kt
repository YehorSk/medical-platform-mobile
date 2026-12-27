package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.Workplace
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.home_24px
import medicalplatformmobile.shared.generated.resources.workplace
import medicalplatformmobile.shared.generated.resources.workplace_room
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun WorkplaceCard(
    modifier: Modifier = Modifier,
    workplace: Workplace
) {
    val address = listOf(workplace.clinic.address, workplace.clinic.city)
        .filter { it.isNotBlank() }
        .joinToString(", ")

    DefaultContentCard(
        modifier = modifier,
        title = stringResource(UiRes.string.workplace),
        leadingIcon = painterResource(UiRes.drawable.home_24px)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = workplace.clinic.name,
                style = MaterialTheme.typography.bodyLarge
            )
            if (address.isNotBlank()) {
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (workplace.roomNumber.isNotBlank()) {
                Text(
                    text = stringResource(UiRes.string.workplace_room, workplace.roomNumber),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

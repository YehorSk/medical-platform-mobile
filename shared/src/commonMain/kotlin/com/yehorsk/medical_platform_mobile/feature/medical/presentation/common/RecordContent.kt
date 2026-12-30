package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.medical_platform_mobile.util.toIcon
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_description
import medicalplatformmobile.shared.generated.resources.record_diagnosis
import medicalplatformmobile.shared.generated.resources.record_not_specified
import medicalplatformmobile.shared.generated.resources.record_recommendations
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecordContent(
    title: String,
    type: MedicalRecordType,
    doctorName: String,
    details: List<String>,
    diagnosis: String,
    description: String,
    recommendations: String
) {
    DefaultContentCard(
        title = title,
        leadingIcon = painterResource(type.toIcon())
    ) {
        DefaultStatusBadge(text = type.toDisplayName().asString())
        Text(
            text = doctorName,
            style = MaterialTheme.typography.bodyLarge
        )
        details.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    TextSection(title = UiRes.string.record_diagnosis, text = diagnosis)
    TextSection(title = UiRes.string.record_description, text = description)
    TextSection(title = UiRes.string.record_recommendations, text = recommendations)
}

@Composable
private fun TextSection(title: StringResource, text: String) {
    DefaultContentCard(title = stringResource(title)) {
        Text(
            text = text.ifBlank { stringResource(UiRes.string.record_not_specified) },
            style = MaterialTheme.typography.bodyMedium,
            color = if (text.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

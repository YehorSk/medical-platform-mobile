package com.yehorsk.medical_platform_mobile.core.ui.components.buttons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.female_24px
import medicalplatformmobile.shared.generated.resources.male_24px
import org.jetbrains.compose.resources.painterResource

private val genderIcons = mapOf(
    Gender.MALE to UiRes.drawable.male_24px,
    Gender.FEMALE to UiRes.drawable.female_24px
)

@Composable
fun DefaultGenderSelector(
    modifier: Modifier = Modifier,
    selected: Gender?,
    error: String = "",
    onGenderSelected: (Gender) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            genderIcons.forEach { (gender, icon) ->
                DefaultAssistChip(
                    modifier = Modifier.weight(1f),
                    height = 40.dp,
                    textStyle = MaterialTheme.typography.labelLarge,
                    label = gender.toDisplayName().asString(),
                    isSelected = selected == gender,
                    onClick = { onGenderSelected(gender) },
                    leadingIcon = {
                        Icon(
                            modifier = Modifier.size(AssistChipDefaults.IconSize),
                            painter = painterResource(icon),
                            contentDescription = null
                        )
                    }
                )
            }
        }
        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview
@Composable
private fun DefaultGenderSelectorPreview() {
    AppTheme {
        Surface {
            DefaultGenderSelector(
                modifier = Modifier.padding(16.dp),
                selected = Gender.FEMALE,
                error = "Error",
                onGenderSelected = {}
            )
        }
    }
}

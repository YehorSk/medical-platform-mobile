package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.DaySchedule
import com.yehorsk.medical_platform_mobile.util.shortName
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.day_off
import medicalplatformmobile.shared.generated.resources.schedule_break_range
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScheduleRow(
    daySchedule: DaySchedule
) {
    val contentColor = if (daySchedule.isWorkingDay) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.outline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = daySchedule.weekday.shortName(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (daySchedule.isWorkingDay) "${daySchedule.startTime} - ${daySchedule.endTime}"
                else stringResource(UiRes.string.day_off),
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor
            )
            if (daySchedule.isWorkingDay && daySchedule.lunchStart != null && daySchedule.lunchEnd != null) {
                Text(
                    text = stringResource(UiRes.string.schedule_break_range, daySchedule.lunchStart, daySchedule.lunchEnd),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

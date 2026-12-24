package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultStepperField
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTimePicker
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DayScheduleError
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DayScheduleUiState
import com.yehorsk.medical_platform_mobile.util.fullName
import java.time.LocalTime
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.day_off
import medicalplatformmobile.shared.generated.resources.schedule_24px
import medicalplatformmobile.shared.generated.resources.schedule_close_day
import medicalplatformmobile.shared.generated.resources.schedule_copy_to_days
import medicalplatformmobile.shared.generated.resources.schedule_edit_day
import medicalplatformmobile.shared.generated.resources.schedule_end_time
import medicalplatformmobile.shared.generated.resources.schedule_error_end_time
import medicalplatformmobile.shared.generated.resources.schedule_error_lunch_end
import medicalplatformmobile.shared.generated.resources.schedule_error_lunch_outside
import medicalplatformmobile.shared.generated.resources.schedule_hours
import medicalplatformmobile.shared.generated.resources.schedule_lunch_break
import medicalplatformmobile.shared.generated.resources.schedule_lunch_end
import medicalplatformmobile.shared.generated.resources.schedule_lunch_start
import medicalplatformmobile.shared.generated.resources.schedule_lunch_summary
import medicalplatformmobile.shared.generated.resources.schedule_minutes_unit
import medicalplatformmobile.shared.generated.resources.schedule_start_time
import medicalplatformmobile.shared.generated.resources.schedule_time_between_visits
import medicalplatformmobile.shared.generated.resources.schedule_visit_length
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DayScheduleRow(
    day: DayScheduleUiState,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onChange: (DayScheduleUiState) -> Unit,
    onCopyToDays: (Set<WeekDay>) -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        DayScheduleHeader(
            day = day,
            isExpanded = isExpanded,
            onClick = onClick,
            onWorkingDayChange = { onChange(day.copy(isWorkingDay = it)) },
        )
        AnimatedVisibility(visible = isExpanded && day.isWorkingDay) {
            DayScheduleEditor(
                day = day,
                onChange = onChange,
                onCopyToDays = onCopyToDays,
            )
        }
    }
}

@Composable
private fun DayScheduleHeader(
    day: DayScheduleUiState,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onWorkingDayChange: (Boolean) -> Unit,
) {
    val clickLabel = stringResource(
        if (isExpanded) UiRes.string.schedule_close_day else UiRes.string.schedule_edit_day
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = day.isWorkingDay,
                onClickLabel = clickLabel,
                onClick = onClick,
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = day.weekDay.fullName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (day.isWorkingDay) {
                Text(
                    text = stringResource(
                        UiRes.string.schedule_hours,
                        day.startTime.toString(),
                        day.endTime.toString(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (day.hasBreak) {
                    Text(
                        text = stringResource(
                            UiRes.string.schedule_lunch_summary,
                            day.lunchStart.toString(),
                            day.lunchEnd.toString(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = stringResource(UiRes.string.day_off),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            day.error?.let { error ->
                Text(
                    text = error.message(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        if (day.isWorkingDay) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = day.isWorkingDay,
            onCheckedChange = onWorkingDayChange,
        )
    }
}

@Composable
private fun DayScheduleEditor(
    day: DayScheduleUiState,
    onChange: (DayScheduleUiState) -> Unit,
    onCopyToDays: (Set<WeekDay>) -> Unit,
) {
    var showCopyDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TimeRangeRow(
            startLabel = stringResource(UiRes.string.schedule_start_time),
            endLabel = stringResource(UiRes.string.schedule_end_time),
            start = day.startTime ?: LocalTime.of(9, 0),
            end = day.endTime ?: LocalTime.of(17, 0),
            onStartChange = { onChange(day.copy(startTime = it)) },
            onEndChange = { onChange(day.copy(endTime = it)) },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(UiRes.string.schedule_lunch_break),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = day.hasBreak,
                onCheckedChange = { checked ->
                    onChange(
                        day.copy(
                            hasBreak = checked,
                            lunchStart = if (checked) LocalTime.of(13, 0) else null,
                            lunchEnd = if (checked) LocalTime.of(13, 30) else null,
                        )
                    )
                },
            )
        }
        if (day.hasBreak) {
            TimeRangeRow(
                startLabel = stringResource(UiRes.string.schedule_lunch_start),
                endLabel = stringResource(UiRes.string.schedule_lunch_end),
                start = day.lunchStart ?: LocalTime.of(13, 0),
                end = day.lunchEnd ?: LocalTime.of(13, 30),
                onStartChange = { onChange(day.copy(lunchStart = it)) },
                onEndChange = { onChange(day.copy(lunchEnd = it)) },
            )
        }
        DefaultStepperField(
            label = stringResource(UiRes.string.schedule_visit_length),
            value = day.slotDurationMinutes,
            unit = stringResource(UiRes.string.schedule_minutes_unit),
            onValueChange = { onChange(day.copy(slotDurationMinutes = it)) },
        )
        DefaultStepperField(
            label = stringResource(UiRes.string.schedule_time_between_visits),
            value = day.breakBetweenMinutes,
            unit = stringResource(UiRes.string.schedule_minutes_unit),
            minValue = 0,
            onValueChange = { onChange(day.copy(breakBetweenMinutes = it)) },
        )
        TextButton(
            onClick = { showCopyDialog = true },
            enabled = day.error == null,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(stringResource(UiRes.string.schedule_copy_to_days))
        }
    }

    if (showCopyDialog) {
        CopyScheduleDialog(
            source = day.weekDay,
            onConfirm = { targets ->
                onCopyToDays(targets)
                showCopyDialog = false
            },
            onDismiss = { showCopyDialog = false },
        )
    }
}

@Composable
private fun TimeRangeRow(
    startLabel: String,
    endLabel: String,
    start: LocalTime,
    end: LocalTime,
    onStartChange: (LocalTime) -> Unit,
    onEndChange: (LocalTime) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DefaultTimePicker(
            modifier = Modifier.weight(1f),
            trailingIcon = painterResource(UiRes.drawable.schedule_24px),
            trailingIconDescr = startLabel,
            value = start,
            header = startLabel,
            onValueChange = onStartChange,
        )
        DefaultTimePicker(
            modifier = Modifier.weight(1f),
            trailingIcon = painterResource(UiRes.drawable.schedule_24px),
            trailingIconDescr = endLabel,
            value = end,
            header = endLabel,
            onValueChange = onEndChange,
        )
    }
}

@Composable
private fun DayScheduleError.message(): String = stringResource(
    when (this) {
        DayScheduleError.END_NOT_AFTER_START -> UiRes.string.schedule_error_end_time
        DayScheduleError.LUNCH_END_NOT_AFTER_START -> UiRes.string.schedule_error_lunch_end
        DayScheduleError.LUNCH_OUTSIDE_WORKING_HOURS -> UiRes.string.schedule_error_lunch_outside
    }
)

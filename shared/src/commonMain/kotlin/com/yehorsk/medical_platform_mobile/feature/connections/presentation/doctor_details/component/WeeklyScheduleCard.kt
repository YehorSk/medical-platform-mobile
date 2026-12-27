package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.DaySchedule
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.calendar_today_24px
import medicalplatformmobile.shared.generated.resources.weekly_schedule
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun WeeklyScheduleCard(
    modifier: Modifier = Modifier,
    daySchedule: List<DaySchedule>
) {
    DefaultContentCard(
        modifier = modifier,
        title = stringResource(UiRes.string.weekly_schedule),
        leadingIcon = painterResource(UiRes.drawable.calendar_today_24px)
    ) {
        Column {
            daySchedule.forEachIndexed { index, day ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                }
                ScheduleRow(day)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeeklyScheduleCardPreview() {

    AppTheme {
        WeeklyScheduleCard(
            modifier = Modifier.padding(16.dp),
            daySchedule = listOf(
                DaySchedule(
                    WeekDay.MONDAY,
                    "09:00",
                    "17:00",
                    "13:00",
                    "14:00",
                    true,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.TUESDAY,
                    "09:00",
                    "17:00",
                    "13:00",
                    "14:00",
                    true,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.WEDNESDAY,
                    "10:00",
                    "18:00",
                    "13:00",
                    "14:00",
                    true,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.THURSDAY,
                    "09:00",
                    "17:00",
                    null,
                    null,
                    true,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.FRIDAY,
                    "09:00",
                    "15:00",
                    null,
                    null,
                    true,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.SATURDAY,
                    "",
                    "",
                    null,
                    null,
                    false,
                    30,
                    10
                ),
                DaySchedule(
                    WeekDay.SUNDAY,
                    "",
                    "",
                    null,
                    null,
                    false,
                    30,
                    10
                )
            )
        )
    }
}

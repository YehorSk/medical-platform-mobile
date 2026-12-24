package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.WEEKDAYS
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.WEEKEND
import com.yehorsk.medical_platform_mobile.util.fullName
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.schedule_copy_btn
import medicalplatformmobile.shared.generated.resources.schedule_copy_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun CopyScheduleDialog(
    source: WeekDay,
    onConfirm: (Set<WeekDay>) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember { mutableStateOf(WEEKDAYS - source) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(UiRes.string.schedule_copy_title, source.fullName())) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                (WEEKDAYS + WEEKEND - source).forEach { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = day in selected,
                                role = Role.Checkbox,
                                onValueChange = { checked ->
                                    selected = if (checked) selected + day else selected - day
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = day in selected,
                            onCheckedChange = { checked ->
                                selected = if (checked) selected + day else selected - day
                            },
                        )
                        Text(day.fullName())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected) },
                enabled = selected.isNotEmpty(),
            ) {
                Text(stringResource(UiRes.string.schedule_copy_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(UiRes.string.cancel_btn))
            }
        },
    )
}

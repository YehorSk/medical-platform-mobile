package com.yehorsk.medical_platform_mobile.core.ui.components.textfields

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.theme.AppTheme
import kotlinx.datetime.LocalDate
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.calendar_month_24px
import medicalplatformmobile.shared.generated.resources.clear_date
import medicalplatformmobile.shared.generated.resources.close_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Optional date: shows a clear button once a date is picked
@Composable
fun DefaultClearableDatePicker(
    modifier: Modifier = Modifier,
    value: LocalDate?,
    placeholder: String,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    onValueChange: (LocalDate?) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top
    ) {
        DefaultDatePicker(
            modifier = Modifier.weight(1f),
            value = value,
            placeholder = placeholder,
            trailingIcon = painterResource(UiRes.drawable.calendar_month_24px),
            minDate = minDate,
            maxDate = maxDate,
            onValueChange = onValueChange
        )
        if (value != null) {
            IconButton(onClick = { onValueChange(null) }) {
                Icon(
                    painter = painterResource(UiRes.drawable.close_24px),
                    contentDescription = stringResource(UiRes.string.clear_date)
                )
            }
        }
    }
}

@Preview
@Composable
private fun DefaultClearableDatePickerPreview() {
    AppTheme {
        DefaultClearableDatePicker(
            value = LocalDate(2026, 12, 1),
            placeholder = "From",
            onValueChange = {}
        )
    }
}

package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.util.UiText
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.no_appointments
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppointmentsBlock(
    title: String,
    appointments: List<Appointment>,
    isLoading: Boolean,
    error: UiText?,
    role: UserRole,
    onSeeAllClick: () -> Unit,
    onAppointmentClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    emptyText: String = stringResource(UiRes.string.no_appointments),
    showDate: Boolean = true
) {
    ContentBlock(
        modifier = modifier,
        title = title,
        seeAllButtonClicked = onSeeAllClick,
        content = {
            when {
                appointments.isNotEmpty() -> {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        appointments.forEach { appointment ->
                            DashAppointmentItem(
                                appointment = appointment,
                                role = role,
                                showDate = showDate,
                                onClick = { onAppointmentClick(appointment.id) }
                            )
                        }
                    }
                }
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
                else -> {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        text = error?.asString() ?: emptyText,
                        fontSize = 14.sp
                    )
                }
            }
        }
    )
}

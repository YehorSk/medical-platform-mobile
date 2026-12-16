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
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardState
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.no_appointments
import medicalplatformmobile.shared.generated.resources.upcoming_appointments
import org.jetbrains.compose.resources.stringResource

@Composable
fun UpcomingAppointmentsBlock(
    state: DashboardState,
    role: UserRole,
    onSeeAllClick: () -> Unit,
    onAppointmentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ContentBlock(
        modifier = modifier,
        title = stringResource(UiRes.string.upcoming_appointments),
        seeAllButtonClicked = onSeeAllClick,
        content = {
            when {
                state.upcomingAppointments.isNotEmpty() -> {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.upcomingAppointments.forEach { appointment ->
                            DashAppointmentItem(
                                appointment = appointment,
                                role = role,
                                onClick = { onAppointmentClick(appointment.id) }
                            )
                        }
                    }
                }
                // First load only; a refresh keeps showing the previous list
                state.isLoadingAppointments -> {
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
                        text = stringResource(UiRes.string.no_appointments),
                        fontSize = 14.sp
                    )
                }
            }
        }
    )
}

package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentDoctor
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentStatus
import com.yehorsk.medical_platform_mobile.util.formatShortDateTime
import com.yehorsk.medical_platform_mobile.util.specializationDisplayName
import com.yehorsk.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.time.Clock

@Composable
fun DashAppointmentItem(
    modifier: Modifier = Modifier,
    appointment: Appointment,
    role: UserRole,
    showDate: Boolean = true,
    onClick: () -> Unit
){
    val isDoctor = role == UserRole.DOCTOR
    val time = appointment.time.hhMm()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isDoctor) appointment.patient?.fullName.orEmpty() else appointment.doctor?.fullName.orEmpty(),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!isDoctor) {
                Text(
                    text = appointment.doctor?.let { specializationDisplayName(it.specialization).asString() }.orEmpty(),
                    fontSize = 14.sp,
                    color = Color(0xFF717182),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (showDate) "${formatShortDateTime(appointment.date.toString())}, $time" else time,
                fontSize = 14.sp,
                color = Color(0xFF717182),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusBox(
            status = appointment.status
        )
    }
}

private fun LocalTime.hhMm(): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

@Preview(showBackground = true)
@Composable
private fun DashAppointmentItemPreview() {
    AppTheme {
        DashAppointmentItem(
            appointment = Appointment(
                id = "1",
                doctor = AppointmentDoctor(
                    id = "1",
                    firstName = "John",
                    lastName = "Doe",
                    title = "MUDr.",
                    specialization = "Cardiology"
                ),
                status = AppointmentStatus.CONFIRMED,
                note = "Regular checkup",
                date = LocalDate(2026, 12, 3),
                time = LocalTime(10, 30),
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now()
            ),
            role = UserRole.PATIENT,
            onClick = {}
        )
    }
}

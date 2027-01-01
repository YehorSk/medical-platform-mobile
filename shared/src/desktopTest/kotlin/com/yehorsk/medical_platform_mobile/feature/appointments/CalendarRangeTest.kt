package com.yehorsk.medical_platform_mobile.feature.appointments

import com.yehorsk.medical_platform_mobile.core.data.network.service.ScheduleServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.data.AppointmentServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.calendar.weekDaysOf
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListViewModel
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.CalendarMode
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.connectivity
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds

class CalendarRangeTest {

    private val timeZone = TimeZone.currentSystemDefault()
    private val day = LocalDate(2027, 3, 10)
    private val ranges = CopyOnWriteArrayList<Pair<String, String>>()
    private var status = 200

    private fun range(from: LocalDate, to: LocalDate) =
        from.atStartOfDayIn(timeZone).toString() to
            (to.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone) - 1.milliseconds).toString()

    private fun week(date: LocalDate) =
        weekDaysOf(date, firstDayOfWeekFromLocale()).let { range(it.first(), it.last()) }

    private fun onCalendar(block: suspend AppointmentsListViewModel.() -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val client = fakeClient(InMemorySession(authDto("user", "access", "refresh"))) { request ->
                if (request.path == "/appointments/search") {
                    val body = Json.parseToJsonElement(request.bodyText).jsonObject
                    ranges += body.getValue("from").jsonPrimitive.content to body.getValue("to").jsonPrimitive.content
                    FakeResponse(status, """{"content":[],"page":0,"size":2000,"hasNext":false}""")
                } else {
                    FakeResponse(503)
                }
            }
            val viewModel = AppointmentsListViewModel(
                SilentLogger,
                connectivity(),
                AppointmentServiceImpl(client),
                ScheduleServiceImpl(client)
            )
            viewModel.onAction(AppointmentsListAction.OnSelectedDateChanged(day))
            viewModel.onAction(AppointmentsListAction.OnCalendarVisibilityChanged(true))
            viewModel.awaitLoaded()
            viewModel.block()
        }
    }

    private suspend fun AppointmentsListViewModel.awaitLoaded() = withTimeout(5_000) {
        uiState.first { !it.isLoading && !it.isRefreshing }
    }

    private suspend fun AppointmentsListViewModel.select(date: LocalDate) {
        onAction(AppointmentsListAction.OnSelectedDateChanged(date))
        awaitLoaded()
    }

    @Test
    fun onlyTheVisibleDaysAreRequested() = onCalendar {
        assertEquals(listOf(week(day)), ranges.toList())
        select(day.plus(1, DateTimeUnit.WEEK))
        assertEquals(week(day.plus(1, DateTimeUnit.WEEK)), ranges.last())
        onAction(AppointmentsListAction.OnCalendarModeChanged(CalendarMode.MONTH))
        awaitLoaded()
        assertEquals(range(LocalDate(2027, 3, 1), LocalDate(2027, 3, 31)), ranges.last())
        assertEquals(3, ranges.size)
    }

    @Test
    fun openingADayOfTheLoadedWeekNeedsNoRequest() = onCalendar {
        onAction(AppointmentsListAction.OnDayClicked(day))
        awaitLoaded()
        assertEquals(1, ranges.size)
    }

    @Test
    fun movingQuicklyRequestsOnlyTheLastWeek() = onCalendar {
        (1..6).forEach { onAction(AppointmentsListAction.OnSelectedDateChanged(day.plus(it, DateTimeUnit.WEEK))) }
        awaitLoaded()
        assertEquals(listOf(week(day), week(day.plus(6, DateTimeUnit.WEEK))), ranges.toList())
    }

    @Test
    fun goingStraightBackShowsTheFirstWeekAgain() = onCalendar {
        onAction(AppointmentsListAction.OnSelectedDateChanged(day.plus(1, DateTimeUnit.WEEK)))
        onAction(AppointmentsListAction.OnSelectedDateChanged(day))
        awaitLoaded()
        delay(500)
        assertEquals(week(day), ranges.last())
    }

    @Test
    fun aFailedWeekIsRequestedAgain() = onCalendar {
        status = 500
        select(day.plus(1, DateTimeUnit.WEEK))
        assertNotNull(uiState.value.calendarError)
        status = 200
        onAction(AppointmentsListAction.OnRefreshClicked)
        awaitLoaded()
        assertNull(uiState.value.calendarError)
        assertEquals(ranges[1], ranges[2])
    }

    @Test
    fun returningToTheCalendarReloadsTheSameDays() = onCalendar {
        onResume()
        onResume()
        awaitLoaded()
        assertEquals(listOf(week(day), week(day)), ranges.toList())
    }
}

package com.yehorsk.medical_platform_mobile.feature.appointments

import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.AppScene
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.withAppScene
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock

class PagedAppointmentsTest {

    private val searches = CopyOnWriteArrayList<Request>()
    private val cancelled = CopyOnWriteArrayList<String>()
    private val failOlderPages = AtomicBoolean(false)
    private val failAll = AtomicBoolean(false)
    private val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

    private val listSearches get() = searches.filter { it.url.queryParameter("size") == "20" }

    private fun appointment(index: Int, date: LocalDate = LocalDate(2027, 3, 1).minus(index, DateTimeUnit.DAY)): String {
        val id = "a$index"
        val status = if (id in cancelled) "CANCELLED" else "CONFIRMED"
        return """{"id":"$id",
            "doctor":{"id":"d","firstName":"Anna","lastName":"Doctor$index.","title":"","specialization":"GP"},
            "patient":{"id":"p","firstName":"Jana","lastName":"Patient$index.","title":"","dateOfBirth":"","gender":null,"bloodType":null},
            "status":"$status","note":"","date":"$date","time":"10:00:00",
            "createdAt":"2026-12-20T10:00:00Z","updatedAt":"2026-12-20T10:00:00Z"}"""
    }

    private fun respond(request: Request): FakeResponse {
        val path = request.path
        return when {
            path == "/appointments/search" -> search(request)
            path.startsWith("/appointments/a") -> {
                val id = path.removePrefix("/appointments/").substringBefore('/')
                if (request.method != "GET") cancelled += id
                FakeResponse(200, """{"data":${appointment(id.drop(1).toInt())},"message":""}""")
            }
            else -> FakeResponse(503)
        }
    }

    private fun search(request: Request): FakeResponse {
        val page = request.url.queryParameter("page")!!.toInt()
        val size = request.url.queryParameter("size")!!.toInt()
        if (size !in listOf(20, 2000)) return FakeResponse(503)
        searches += request
        if (failAll.get() || (failOlderPages.get() && page > 0)) return FakeResponse(500)
        if (size == 2000) {
            return FakeResponse(200, """{"content":[${appointment(0, today)}],"page":0,"size":2000,"hasNext":false}""")
        }
        val items = (0 until 45).drop(page * size).take(size).joinToString { appointment(it) }
        return FakeResponse(200, """{"content":[$items],"page":$page,"size":$size,"hasNext":${page < 2}}""")
    }

    private suspend fun AppScene.openList() {
        navController.navigate(Screen.MyAppointments)
        settleUntil("the first appointment") { shows("Doctor0.") }
    }

    private fun requestedPages() = listSearches.map { it.url.queryParameter("page") }

    private suspend fun AppScene.scrollToTheOldest() {
        scrollTo(19)
        settleUntil("the second page") { shows("Doctor20.") }
        scrollTo(39)
        settleUntil("the third page") { shows("Doctor40.") }
        scrollTo(44)
        settleUntil("the oldest appointment") { shows("Doctor44.") }
    }

    private suspend fun AppScene.openAppointmentOnTheSecondPage() {
        openList()
        scrollToTheOldest()
        scrollTo(25)
        settleUntil("appointment 27") { shows("Doctor27.") }
        click("Doctor27.")
        settleUntil("the details") { shows("Reschedule") }
    }

    @Test
    fun listLoadsTwentyAtATimeNewestFirst() = withAppScene(Graph.Patient, respond = ::respond) {
        openList()
        assertFalse("2" in requestedPages())
        scrollToTheOldest()
        assertEquals(listOf("0", "1", "2"), requestedPages())
        assertEquals(setOf("dateTime,desc"), listSearches.map { it.url.queryParameter("sort") }.toSet())
    }

    @Test
    fun olderAppointmentsCanBeRetriedAfterAnError() = withAppScene(Graph.Patient, respond = ::respond) {
        failOlderPages.set(true)
        openList()
        scrollTo(19)
        settleUntil("the error") { shows("Try again") }
        scrollTo(20)
        assertTrue(shows("Doctor19."))
        failOlderPages.set(false)
        click("Try again")
        settleUntil("the second page") { shows("Doctor20.") }
    }

    @Test
    fun returningWithoutAChangeKeepsThePlaceInTheList() = withAppScene(Graph.Patient, respond = ::respond) {
        openAppointmentOnTheSecondPage()
        val before = listSearches.size
        navController.popBackStack()
        settleUntil("the same place in the list") { shows("Doctor27.") && !shows("Reschedule") }
        settle()
        assertTrue(shows("Doctor27."))
        assertEquals(before, listSearches.size)
    }

    @Test
    fun cancellingAnAppointmentReloadsTheListFromTheTop() = withAppScene(Graph.Patient, respond = ::respond) {
        openAppointmentOnTheSecondPage()
        val before = listSearches.size
        click("Cancel")
        settleUntil("the question") { shows("Cancel appointment?") }
        click("Cancel appointment")
        settleUntil("the cancelled status") { cancelled.isNotEmpty() && !shows("Reschedule") }
        navController.popBackStack()
        settleUntil("the top of the reloaded list") { listSearches.size > before && shows("Doctor0.") }
        assertEquals("0", listSearches[before].url.queryParameter("page"))
        assertEquals(listOf("a27"), cancelled.toList())
    }

    @Test
    fun refreshButtonReloadsTheListOnAPhone() = withAppScene(Graph.Patient, respond = ::respond) {
        openList()
        click("Refresh")
        settleUntil("the first page again") { requestedPages().count { it == "0" } == 2 }
    }

    @Test
    fun calendarKeepsAnErrorVisibleUntilTheWeekLoads() =
        withAppScene(Graph.Doctor, width = 1400, height = 1000, respond = ::respond) {
            navController.navigate(Screen.MyAppointments)
            settleUntil("this week's appointment") { shows("Patient0.") }
            assertTrue(listSearches.isEmpty())
            failAll.set(true)
            click("Next")
            settleUntil("the error") { shows("server-side error") }
            assertFalse(shows("Patient0."))
            failAll.set(false)
            click("Refresh")
            settleUntil("the week without the error") { !shows("server-side error") }
            assertContains(searches.last().bodyText, "\"from\"")
        }
}

package com.yehorsk.medical_platform_mobile.feature.connections

import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.AppScene
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.withAppScene
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PagedAccessLogTest {

    private val pages = CopyOnWriteArrayList<String>()
    private var status = 200

    private fun respond(request: Request): FakeResponse {
        val item: (Int) -> String = when (request.path) {
            "/audit-logs/me" -> { index ->
                """{"id":"log$index.","action":"READ","subject":"MEDICAL_CARD","outcome":"SUCCESS","createdAt":"2026-12-20T10:00:00Z","actor":{"id":"u","doctorId":"d","name":"Doctor$index.","role":"DOCTOR"}}"""
            }
            "/audit-logs/me/auth" -> { index ->
                """{"id":"event$index","type":"LOGIN","outcome":"SUCCESS","ipAddress":"10.0.0.$index.","createdAt":"2026-12-20T10:00:00Z"}"""
            }
            else -> return FakeResponse(503)
        }
        val page = request.url.queryParameter("page")!!.toInt()
        val size = request.url.queryParameter("size")!!.toInt()
        pages += "$page/$size"
        if (status != 200) return FakeResponse(status)
        val items = (0 until 45).drop(page * size).take(size).joinToString { item(it) }
        return FakeResponse(200, """{"data":{"content":[$items],"page":$page,"size":$size,"hasNext":${page < 2}},"message":""}""")
    }

    private suspend fun AppScene.scrollToTheOldest(oldest: String) {
        assertFalse("2/20" in pages)
        scrollTo(19)
        settleUntil("the second page") { "1/20" in pages }
        settle()
        scrollTo(39)
        settleUntil("the third page") { "2/20" in pages }
        settle()
        scrollTo(44)
        settleUntil("the oldest entry") { shows(oldest) }
        assertEquals(listOf("0/20", "1/20", "2/20"), pages.toList())
    }

    @Test
    fun accessLogLoadsOlderEntriesAndOpensThem() = withAppScene(Graph.Patient, respond = ::respond) {
        navController.navigate(Screen.DataAccessGDPR)
        settleUntil("the newest entry") { shows("Doctor0.") }
        scrollToTheOldest("Doctor44.")
        click("Doctor44.")
        settleUntil("the details of the oldest entry") { shows("log44.") }
        assertFalse(shows("no longer available"))
        navController.popBackStack()
        settleUntil("the same place in the list") { shows("Doctor44.") && !shows("log44.") }
        assertEquals(3, pages.size)
    }

    @Test
    fun accountActivityLoadsOlderEntries() = withAppScene(Graph.Patient, respond = ::respond) {
        navController.navigate(Screen.AccountActivity)
        settleUntil("the newest entry") { shows("10.0.0.0.") }
        scrollToTheOldest("10.0.0.44.")
    }

    @Test
    fun missingMedicalCardIsExplained() = withAppScene(Graph.Patient, respond = ::respond) {
        status = 404
        navController.navigate(Screen.DataAccessGDPR)
        settleUntil("the explanation") { shows("You don't have a medical card yet") }
        assertFalse(shows("Try again"))
    }

    @Test
    fun accessLogCanBeRetriedAfterAnError() = withAppScene(Graph.Patient, respond = ::respond) {
        status = 500
        navController.navigate(Screen.DataAccessGDPR)
        settleUntil("the error") { shows("Try again") }
        status = 200
        click("Try again")
        settleUntil("the newest entry") { shows("Doctor0.") }
        assertEquals(listOf("0/20", "0/20"), pages.take(2))
    }
}

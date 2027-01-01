package com.yehorsk.medical_platform_mobile.feature.chat

import androidx.navigation.NavDestination.Companion.hasRoute
import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.AppScene
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.userJson
import com.yehorsk.medical_platform_mobile.testing.withAppScene
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DoctorDetailsFromChatTest {

    private val doctorRequests = CopyOnWriteArrayList<String?>()
    private var patientUserId = "user"
    private var doctorUserId = "doctor-user"
    private var doctorIdJson = "\"doctor-1\""

    private fun participant(id: String, name: String) =
        """{"userId":"$id","firstName":"$name","lastName":"Nova","email":"$name@test.com"}"""

    private fun conversation() =
        """{"id":"c","patient":${participant(patientUserId, "Jana")},"doctor":${participant(doctorUserId, "Anna")},"doctorId":$doctorIdJson,"lastMessage":${message()}}"""

    private fun message() =
        """{"id":"m","conversationId":"c","sender":${participant(doctorUserId, "Anna")},"content":"See you tomorrow","createdAt":"2026-12-20T10:00:00Z"}"""

    private fun respond(request: Request): FakeResponse = when (request.path) {
        "/conversations" -> FakeResponse(200, """{"data":[${conversation()}],"message":""}""")
        "/conversations/c" -> FakeResponse(200, """{"data":${conversation()},"message":""}""")
        "/conversations/c/messages" -> FakeResponse(200, """{"data":[${message()}],"message":""}""")
        "/doctors/get-doctor" -> {
            doctorRequests += request.url.queryParameter("doctorId")
            FakeResponse(
                200,
                """{"data":{"doctor":{"id":"doctor-1","licenseNumber":"L1","createdAt":"2026-12-01T10:00:00Z","description":"Heart specialist","user":${userJson("doctor-user")},"specialization":{"id":"s","name":"CARDIOLOGY"}},"access":{"id":"a","status":"APPROVED","initiatedBy":"PATIENT","createdAt":"2026-12-01T10:00:00Z","updatedAt":"2026-12-01T10:00:00Z"},"conversationId":"c"},"message":""}"""
            )
        }
        else -> FakeResponse(503)
    }

    private suspend fun AppScene.openChat() {
        navController.navigate(Screen.ChatDetails("c"))
        waitForChat()
    }

    private suspend fun AppScene.waitForChat() {
        settle()
        settleUntil("the chat") { "Message" in texts() && shows("See you tomorrow") }
    }

    private suspend fun AppScene.openDoctor() {
        click("Anna Nova")
        settleUntil("the dialog") { shows("Anna@test.com") }
        click("Doctor details")
        settleUntil("the doctor page") { shows("Heart specialist") }
    }

    private val AppScene.isOnDoctorPage: Boolean
        get() = navController.currentDestination?.hasRoute<Screen.DoctorDetails>() == true

    @Test
    fun patientOpensTheDoctorAndReturnsToTheSameChat() = withAppScene(Graph.Patient, respond = ::respond) {
        openChat()
        val chat = navController.currentBackStackEntry?.id
        type("unsent text")
        openDoctor()
        assertTrue(isOnDoctorPage)
        assertEquals(listOf<String?>("doctor-1"), doctorRequests.toList())

        navController.popBackStack()
        settle()
        settleUntil("the chat again") { shows("See you tomorrow") && shows("unsent text") }
        assertEquals(chat, navController.currentBackStackEntry?.id)
        assertFalse(shows("Doctor details"))
    }

    @Test
    fun openChatOnTheDoctorPageReturnsInsteadOfOpeningAnotherChat() = withAppScene(Graph.Patient, respond = ::respond) {
        openChat()
        val chat = navController.currentBackStackEntry?.id
        type("unsent text")
        openDoctor()
        click("Open Chat")
        settle()
        settleUntil("the chat again") { shows("See you tomorrow") && shows("unsent text") }
        assertEquals(chat, navController.currentBackStackEntry?.id)
    }

    @Test
    fun chatTabKeepsTheOpenChat() = withAppScene(Graph.Patient, respond = ::respond) {
        navController.navigate(Screen.Chat)
        settle()
        settleUntil("the chat list") { shows("Anna Nova") }
        click("Anna Nova")
        waitForChat()
        type("unsent text")
        openDoctor()
        click("Open Chat")
        settle()
        settleUntil("the chat again") { shows("unsent text") }
        assertTrue(navController.currentDestination?.hasRoute<Screen.Chat>() == true)
    }

    @Test
    fun openChatStillOpensTheChatFromOtherScreens() = withAppScene(Graph.Patient, respond = ::respond) {
        navController.navigate(Screen.DoctorDetails("doctor-1"))
        settleUntil("the doctor page") { shows("Heart specialist") }
        click("Open Chat")
        waitForChat()
        assertTrue(navController.currentDestination?.hasRoute<Screen.ChatDetails>() == true)
    }

    @Test
    fun doctorDoesNotGetTheButton() {
        patientUserId = "patient-user"
        doctorUserId = "user"
        withAppScene(Graph.Doctor, respond = ::respond) {
            openChat()
            click("Jana Nova")
            settleUntil("the dialog") { shows("Jana@test.com") }
            assertFalse(shows("Doctor details"))
        }
    }

    @Test
    fun buttonIsHiddenWhenTheServerSendsNoDoctorId() {
        doctorIdJson = "null"
        withAppScene(Graph.Patient, respond = ::respond) {
            openChat()
            click("Anna Nova")
            settleUntil("the dialog") { shows("Anna@test.com") }
            assertFalse(shows("Doctor details"))
        }
    }
}

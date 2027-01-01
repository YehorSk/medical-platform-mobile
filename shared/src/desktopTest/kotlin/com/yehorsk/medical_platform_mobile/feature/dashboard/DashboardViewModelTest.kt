package com.yehorsk.medical_platform_mobile.feature.dashboard

import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.appointments.data.AppointmentServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.chat.data.ConversationServiceImpl
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Message
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardState
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

class DashboardViewModelTest {

    private val timeZone = TimeZone.currentSystemDefault()
    private val today = Clock.System.now().toLocalDateTime(timeZone).date
    private val tomorrow = today.plus(1, DateTimeUnit.DAY)

    private val filters = CopyOnWriteArrayList<JsonObject>()
    private val sortOrders = CopyOnWriteArrayList<String?>()
    private val recordRequests = CopyOnWriteArrayList<Request>()
    private var requestsResponse = page(appointment("request", "PENDING", tomorrow), total = 7)
    private var todayResponse = page(appointment("today", "CONFIRMED", today))
    private var upcomingResponse = page(appointment("upcoming", "CONFIRMED", tomorrow))
    private var recordsResponse = page(record("record"))
    private var conversations = ""

    private fun page(item: String, total: Int = 1) =
        FakeResponse(200, """{"content":[$item],"page":0,"size":3,"hasNext":false,"totalElements":$total}""")

    private fun appointment(id: String, status: String, date: LocalDate) =
        """{"id":"$id","patient":{"id":"p","firstName":"Jana","lastName":"N","title":"","dateOfBirth":"","gender":null,"bloodType":null},"status":"$status","note":"","date":"$date","time":"10:00:00","createdAt":"2026-12-20T10:00:00Z","updatedAt":"2026-12-20T10:00:00Z"}"""

    private fun record(id: String) =
        """{"id":"$id","title":"Blood test","type":"LAB_RESULT","doctorId":"d","doctorName":"Anna N","createdAt":"2026-12-20T10:00:00Z"}"""

    private fun conversation(id: String, lastMessage: String) =
        """{"id":"$id","patient":${participant("p")},"doctor":${participant("d")},"lastMessage":$lastMessage}"""

    private fun participant(id: String) =
        """{"userId":"$id","firstName":"$id","lastName":"N","email":"$id@test.com"}"""

    private val JsonObject.statuses: List<String>
        get() = getValue("statuses").jsonArray.map { it.jsonPrimitive.content }
    private val JsonObject.upcoming: Boolean
        get() = get("upcoming")?.jsonPrimitive?.boolean ?: false

    private fun JsonObject.text(key: String) = get(key)?.jsonPrimitive?.contentOrNull

    private fun viewModel(): DashboardViewModel {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        val client = fakeClient(session) { request ->
            when (request.path) {
                "/appointments/search" -> {
                    val filter = Json.parseToJsonElement(request.bodyText).jsonObject
                    filters += filter
                    sortOrders += request.url.queryParameter("sort")
                    when {
                        "PENDING" in filter.statuses -> requestsResponse
                        filter.text("to") != null -> todayResponse
                        else -> upcomingResponse
                    }
                }
                "/medical-records/search" -> {
                    recordRequests += request
                    recordsResponse
                }
                "/conversations" -> FakeResponse(200, """{"data":[$conversations],"message":""}""")
                else -> FakeResponse(200, """{"data":${userJson("user")},"message":""}""")
            }
        }
        return DashboardViewModel(
            sessionStorage = session,
            conversationService = ConversationServiceImpl(client),
            appointmentService = AppointmentServiceImpl(client),
            medicalRecordService = MedicalRecordServiceImpl(client),
            connectionClient = object : ChatConnectionClient by unused() {
                override val chatMessages = emptyFlow<Message>()
            },
            notificationRepository = object : NotificationRepository by unused() {
                override fun observeUnreadCount() = flowOf(0)
                override suspend fun refresh() = Result.Success(Unit)
            },
            authService = AuthServiceImpl(client, unused(), unused()),
            logger = SilentLogger
        )
    }

    private suspend fun DashboardViewModel.await(condition: (DashboardState) -> Boolean) =
        withTimeout(5_000) { uiState.first(condition) }

    private fun <T> onMain(block: suspend CoroutineScope.() -> T): T =
        runBlocking { withContext(Dispatchers.Main) { block() } }

    @Test
    fun doctorSeesRequestsTodayAndLaterAppointmentsSeparately() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        val state = viewModel.await { it.todayAppointments.isNotEmpty() }

        assertEquals("request", state.appointmentRequests.single().id)
        assertEquals(7, state.appointmentRequestsCount)
        assertEquals("today", state.todayAppointments.single().id)
        assertEquals("upcoming", state.upcomingAppointments.single().id)
        assertNull(state.appointmentsError)
        assertEquals(3, filters.size)
        assertEquals(setOf<String?>("dateTime,asc"), sortOrders.toSet())

        val requests = filters.single { "PENDING" in it.statuses }
        assertEquals(listOf("PENDING"), requests.statuses)
        assertTrue(requests.upcoming)

        val startOfToday = today.atStartOfDayIn(timeZone)
        val startOfTomorrow = tomorrow.atStartOfDayIn(timeZone)
        val todays = filters.single { it.text("to") != null }
        assertEquals(listOf("CONFIRMED"), todays.statuses)
        assertEquals(startOfToday.toString(), todays.text("from"))
        assertEquals((startOfTomorrow - 1.milliseconds).toString(), todays.text("to"))
        assertEquals(false, todays.upcoming)

        val later = filters.single { it.text("from") == startOfTomorrow.toString() }
        assertEquals(listOf("CONFIRMED"), later.statuses)
        assertNull(later.text("to"))
    }

    @Test
    fun patientStillLoadsOneListWithPendingAndConfirmed() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.PATIENT)
        val state = viewModel.await { it.upcomingAppointments.isNotEmpty() }

        assertEquals(setOf("PENDING", "CONFIRMED"), filters.single().statuses.toSet())
        assertTrue(filters.single().upcoming)
        assertEquals("dateTime,asc", sortOrders.single())
        assertTrue(state.appointmentRequests.isEmpty())
        assertTrue(state.todayAppointments.isEmpty())
    }

    @Test
    fun failedFirstLoadShowsAnErrorInsteadOfAnEmptyDay() = onMain {
        todayResponse = FakeResponse(500)
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        val state = viewModel.await { it.appointmentsError != null }

        assertTrue(state.todayAppointments.isEmpty())
        assertTrue(state.upcomingAppointments.isEmpty())
        assertEquals(false, state.isLoadingAppointments)
    }

    @Test
    fun failedRefreshKeepsTheListsUntilTheNextSuccess() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        viewModel.await { it.todayAppointments.isNotEmpty() && !it.isLoadingAppointments }

        requestsResponse = FakeResponse(500)
        viewModel.onResume(UserRole.DOCTOR)
        val failed = viewModel.await { it.appointmentsError != null }
        assertEquals("today", failed.todayAppointments.single().id)
        assertEquals("request", failed.appointmentRequests.single().id)

        requestsResponse = page(appointment("request", "PENDING", tomorrow))
        viewModel.onResume(UserRole.DOCTOR)
        assertNull(viewModel.await { it.appointmentRequestsCount == 1 }.appointmentsError)
    }

    @Test
    fun yesterdaysListIsNotShownAsToday() = onMain {
        todayResponse = page(appointment("old", "CONFIRMED", today.minus(1, DateTimeUnit.DAY)))
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        viewModel.await { it.todayAppointments.isNotEmpty() && !it.isLoadingAppointments }

        todayResponse = FakeResponse(500)
        viewModel.onResume(UserRole.DOCTOR)
        assertTrue(viewModel.await { it.appointmentsError != null }.todayAppointments.isEmpty())
    }

    @Test
    fun patientSeesTheNewestRecords() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.PATIENT)
        val state = viewModel.await { it.latestRecords.isNotEmpty() }

        assertEquals("record", state.latestRecords.single().id)
        assertNull(state.recordsError)
        assertEquals(false, state.isLoadingRecords)

        val request = recordRequests.single()
        assertEquals("0", request.url.queryParameter("page"))
        assertEquals("3", request.url.queryParameter("size"))
        val filter = Json.parseToJsonElement(request.bodyText).jsonObject
        assertEquals("DESC", filter.text("sortDirection"))
        assertEquals("false", filter.text("includeEnteredInError"))
        assertNull(filter.text("patientId"))
    }

    @Test
    fun doctorNeverRequestsRecords() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        val state = viewModel.await { it.todayAppointments.isNotEmpty() }

        assertEquals(false, state.isLoadingRecords)
        assertTrue(state.latestRecords.isEmpty())
        assertNull(state.recordsError)
        assertTrue(recordRequests.isEmpty())
    }

    @Test
    fun failedRecordsLoadShowsAnErrorAndKeepsAppointments() = onMain {
        recordsResponse = FakeResponse(500)
        val viewModel = viewModel()
        viewModel.onResume(UserRole.PATIENT)
        val state = viewModel.await { it.recordsError != null && it.upcomingAppointments.isNotEmpty() }

        assertTrue(state.latestRecords.isEmpty())
        assertEquals(false, state.isLoadingRecords)
        assertNull(state.appointmentsError)
    }

    @Test
    fun failedRecordsRefreshKeepsTheListUntilTheNextSuccess() = onMain {
        val viewModel = viewModel()
        viewModel.onResume(UserRole.PATIENT)
        viewModel.await { it.latestRecords.isNotEmpty() && !it.isLoadingRecords }

        recordsResponse = FakeResponse(500)
        viewModel.onResume(UserRole.PATIENT)
        assertEquals("record", viewModel.await { it.recordsError != null }.latestRecords.single().id)

        recordsResponse = page(record("newer"))
        viewModel.onResume(UserRole.PATIENT)
        assertNull(viewModel.await { it.latestRecords.single().id == "newer" }.recordsError)
    }

    @Test
    fun chatsWithoutMessagesAreHidden() = onMain {
        val message =
            """{"id":"m","conversationId":"active","sender":${participant("p")},"content":"Hi","createdAt":"2026-12-20T10:00:00Z"}"""
        conversations = listOf(conversation("empty", "null"), conversation("active", message)).joinToString(",")
        val viewModel = viewModel()
        viewModel.onResume(UserRole.DOCTOR)
        assertEquals("active", viewModel.await { it.recentConversations.isNotEmpty() }.recentConversations.single().id)
    }
}

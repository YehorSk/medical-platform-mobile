package com.yehorsk.medical_platform_mobile.feature.chat

import com.yehorsk.medical_platform_mobile.core.data.network.ConnectionState
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.chat.data.ConversationServiceImpl
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.ConversationBlockReason
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Message
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.Participant
import com.yehorsk.medical_platform_mobile.feature.chat.domain.model.PendingMessage
import com.yehorsk.medical_platform_mobile.feature.chat.domain.service.ChatConnectionClient
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_detail.viewmodel.ChatDetailAction
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_detail.viewmodel.ChatDetailState
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_detail.viewmodel.ChatDetailViewModel
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_list.model.MessageUi
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.AppScene
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.withAppScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class OlderChatMessagesTest {

    private val start = Instant.parse("2026-12-20T10:00:00Z")
    private val requests = CopyOnWriteArrayList<String?>()
    private var history = messages(120)
    private var failOlder = false
    private var ignoreBefore = false
    private var olderGate = CountDownLatch(0)

    private val incoming = MutableSharedFlow<Message>()
    private val connection = MutableStateFlow(ConnectionState.CONNECTED)

    @AfterTest
    fun openGate() = olderGate.countDown()

    private fun messages(count: Int, from: Int = 0, step: Duration = 1.hours, chatId: String = CHAT) =
        (from until from + count).map { number ->
            Message(
                id = "$chatId-id-${number.toString().padStart(3, '0')}",
                conversationId = chatId,
                sender = Participant("d", "Anna", "Nova", "d@test.com", null),
                content = "$chatId-${number.toString().padStart(3, '0')}",
                createdAt = start + step * number
            )
        }

    private fun respond(request: Request): FakeResponse {
        val chatId = request.path.removePrefix("/conversations/").substringBefore("/")
        if (request.path == "/conversations/$chatId") {
            return FakeResponse(
                200,
                """{"data":{"id":"$chatId","patient":${participant("user")},"doctor":${participant("d")}},"message":""}"""
            )
        }
        if (request.path != "/conversations/$chatId/messages") return FakeResponse(503)

        val before = request.url.queryParameter("before")
        val size = request.url.queryParameter("pageSize")!!.toInt()
        assertEquals(50, size)
        if (chatId == CHAT) requests += before
        if (before != null) {
            olderGate.await(10, TimeUnit.SECONDS)
            if (failOlder) return FakeResponse(500)
        }
        val sorted = (if (chatId == CHAT) history else messages(3, chatId = chatId))
            .sortedWith(compareBy({ it.createdAt }, { it.id }))
        val page = if (before == null || ignoreBefore) sorted else sorted.takeWhile { it.id != before }
        val items = page.takeLast(size).joinToString {
            """{"id":"${it.id}","conversationId":"$chatId","sender":${participant("d")},"content":"${it.content}","createdAt":"${it.createdAt}"}"""
        }
        return FakeResponse(200, """{"data":[$items],"message":""}""")
    }

    private fun participant(id: String) =
        """{"userId":"$id","firstName":"Anna","lastName":"Nova","email":"$id@test.com"}"""

    private fun viewModel(): ChatDetailViewModel {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        return ChatDetailViewModel(
            conversationService = ConversationServiceImpl(fakeClient(session, respond = ::respond)),
            sessionStorage = session,
            connectionClient = object : ChatConnectionClient by unused() {
                override val chatMessages = incoming
                override val connectionState = connection
                override val pendingMessages = MutableStateFlow(emptyList<PendingMessage>())
                override val blockedConversations = MutableStateFlow(emptyMap<String, ConversationBlockReason>())
                override fun clearConversationBlock(conversationId: String) = Unit
            },
            notificationRepository = object : NotificationRepository by unused() {
                override suspend fun refreshNewest() = Result.Success(Unit)
                override suspend fun markConversationAsRead(conversationId: String) = Result.Success(Unit)
            },
            logger = SilentLogger
        )
    }

    private fun withChat(block: suspend CoroutineScope.(ChatDetailViewModel) -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            val collecting = launch { viewModel.state.collect {} }
            viewModel.switchChat(CHAT)
            viewModel.await { it.messages.isNotEmpty() && !it.isLoading }
            block(viewModel)
            collecting.cancel()
        }
    }

    private suspend fun ChatDetailViewModel.await(condition: (ChatDetailState) -> Boolean) =
        withTimeout(5_000) { state.first(condition) }

    private val ChatDetailState.shown: List<String>
        get() = messages.filterIsInstance<MessageUi.OtherUserMessage>().map { it.content }.reversed()

    private suspend fun ChatDetailViewModel.loadOlder(expectedCount: Int) {
        onAction(ChatDetailAction.OnLoadOlder)
        await { it.shown.size == expectedCount }
    }

    private suspend fun reconnect() {
        connection.value = ConnectionState.DISCONNECTED
        delay(50)
        connection.value = ConnectionState.CONNECTED
    }

    @Test
    fun olderPagesAreAddedUntilTheFirstMessage() = withChat { viewModel ->
        assertEquals(history.takeLast(50).map { it.content }, viewModel.state.value.shown)
        viewModel.loadOlder(100)
        assertTrue(viewModel.await { it.shown.size == 100 }.hasOlder)
        viewModel.loadOlder(120)
        assertEquals(history.map { it.content }, viewModel.await { !it.hasOlder }.shown)
        viewModel.onAction(ChatDetailAction.OnLoadOlder)
        delay(100)
        assertEquals(listOf(null, "$CHAT-id-070", "$CHAT-id-020"), requests.toList())
    }

    @Test
    fun messagesSentAtTheSameMomentAreNotLostBetweenPages() {
        history = messages(120, step = Duration.ZERO).shuffled()
        withChat { viewModel ->
            viewModel.loadOlder(100)
            viewModel.loadOlder(120)
            assertEquals(history.map { it.content }.sorted(), viewModel.state.value.shown)
        }
    }

    @Test
    fun newMessagesAndReconnectingKeepOlderMessages() = withChat { viewModel ->
        viewModel.loadOlder(100)
        history = messages(125)
        incoming.emit(history[120])
        viewModel.await { it.shown.size == 101 }
        reconnect()
        viewModel.await { it.shown.size == 105 }
        assertEquals(history.drop(20).map { it.content }, viewModel.state.value.shown)
        viewModel.loadOlder(125)
        assertEquals(history.map { it.content }, viewModel.await { !it.hasOlder }.shown)
    }

    @Test
    fun missingMoreThanOnePageLeavesNoHoleInTheHistory() = withChat { viewModel ->
        viewModel.loadOlder(100)
        history = messages(200)
        reconnect()
        val newest = viewModel.await { history.last().content in it.shown }
        assertEquals(history.takeLast(50).map { it.content }, newest.shown)
        assertTrue(viewModel.await { it.hasOlder }.hasOlder)
        viewModel.loadOlder(100)
        assertEquals(history.takeLast(100).map { it.content }, viewModel.state.value.shown)
    }

    @Test
    fun olderMessagesOfTheLeftChatAreNotShownInTheNextOne() = withChat { viewModel ->
        olderGate = CountDownLatch(1)
        viewModel.onAction(ChatDetailAction.OnLoadOlder)
        withTimeout(5_000) { while (requests.size < 2) delay(10) }
        viewModel.switchChat("next")
        viewModel.await { it.chatId == "next" && it.shown.size == 3 }
        olderGate.countDown()
        delay(200)
        assertEquals(listOf("next-000", "next-001", "next-002"), viewModel.state.value.shown)
        assertFalse(viewModel.state.value.hasOlder)
    }

    @Test
    fun aServerThatDoesNotKnowOlderPagesIsAskedOnlyOnce() {
        ignoreBefore = true
        withChat { viewModel ->
            viewModel.onAction(ChatDetailAction.OnLoadOlder)
            viewModel.await { !it.hasOlder }
            assertEquals(50, viewModel.state.value.shown.size)
        }
    }

    private suspend fun AppScene.openChat() {
        navController.navigate(Screen.ChatDetails(CHAT))
        settleUntil("the newest message") { shows(history.last().content) }
        settle()
    }

    private suspend fun AppScene.scrollToTop(loaded: Int, hasOlder: Boolean = true) {
        val days = history.takeLast(loaded)
            .map { it.createdAt.toLocalDateTime(TimeZone.currentSystemDefault()).date }
            .distinct().size
        scrollTo(loaded + days - if (hasOlder) 0 else 1)
    }

    @Test
    fun scrollingUpLoadsOlderMessagesWithoutMovingTheChat() = withAppScene(Graph.Patient, respond = ::respond) {
        openChat()
        assertEquals(listOf<String?>(null), requests.toList())

        olderGate = CountDownLatch(1)
        scrollToTop(loaded = 50)
        settleUntil("the request for older messages") { requests.size == 2 }
        settle()
        assertTrue(shows("$CHAT-070"))
        assertFalse(shows("$CHAT-069"))
        val before = topOf("$CHAT-071")
        olderGate.countDown()
        settleUntil("older messages above") { shows("$CHAT-069") }
        settle()
        assertEquals(before, topOf("$CHAT-071"))
        assertEquals(2, requests.size)

        scrollToTop(loaded = 100)
        settleUntil("the last page") { requests.size == 3 && shows("$CHAT-019") }
        settle()
        scrollToTop(loaded = 120, hasOlder = false)
        assertTrue(shows("$CHAT-000"))
        assertEquals(3, requests.size)
    }

    @Test
    fun olderMessagesCanBeRetriedAfterAnError() = withAppScene(Graph.Patient, respond = ::respond) {
        failOlder = true
        openChat()
        scrollToTop(loaded = 50)
        settleUntil("the error") { shows("Try again") }
        settle()
        assertTrue(topOf("Oops, a server-side error happened") > topOf("Connecting…") + 20)
        assertTrue(shows("$CHAT-070"))
        assertEquals(2, requests.size)
        failOlder = false
        click("Try again")
        settleUntil("older messages above") { shows("$CHAT-069") }
        assertFalse(shows("Try again"))
        assertEquals(listOf(null, "$CHAT-id-070", "$CHAT-id-070"), requests.toList())
    }

    @Test
    fun aShortChatIsLoadedOnce() {
        history = messages(4)
        withAppScene(Graph.Patient, respond = ::respond) {
            openChat()
            assertTrue(shows("$CHAT-000"))
            settle()
            assertEquals(listOf<String?>(null), requests.toList())
        }
    }

    private companion object {
        const val CHAT = "chat"
    }
}

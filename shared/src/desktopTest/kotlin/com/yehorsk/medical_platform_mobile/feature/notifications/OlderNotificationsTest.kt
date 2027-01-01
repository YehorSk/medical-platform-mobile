package com.yehorsk.medical_platform_mobile.feature.notifications

import androidx.room.Room
import com.yehorsk.medical_platform_mobile.core.data.database.AppDatabase
import com.yehorsk.medical_platform_mobile.core.data.database.getRoomDatabase
import com.yehorsk.medical_platform_mobile.feature.notifications.data.NotificationServiceImpl
import com.yehorsk.medical_platform_mobile.feature.notifications.data.OfflineFirstNotificationRepository
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationEntity
import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.AppScene
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.withAppScene
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class OlderNotificationsTest {

    private val newest = Instant.parse("2026-12-20T10:00:00Z")
    private val pages = CopyOnWriteArrayList<Int>()
    private var failOlderPages = false
    private var serverIds = (0 until 120).map { "n$it" }
    private var readIds = emptySet<String>()

    private fun createdAt(id: String) = newest - id.drop(1).toInt().minutes

    private fun respond(request: Request): FakeResponse {
        if (request.path != "/notifications") return FakeResponse(503)
        val page = request.url.queryParameter("page")!!.toInt()
        val size = request.url.queryParameter("size")!!.toInt()
        assertEquals(50, size)
        pages += page
        if (failOlderPages && page > 0) return FakeResponse(500)
        val items = serverIds.drop(page * size).take(size).joinToString { id ->
            """{"id":"$id","type":"NEW_MESSAGE","referenceId":"c","createdAt":"${createdAt(id)}","read":${id in readIds}}"""
        }
        val hasNext = serverIds.size > (page + 1) * size
        return FakeResponse(200, """{"data":{"content":[$items],"page":$page,"size":$size,"hasNext":$hasNext},"message":""}""")
    }

    private fun withDatabase(block: suspend (OfflineFirstNotificationRepository, NotificationDao) -> Unit) = runBlocking {
        val database = getRoomDatabase(Room.inMemoryDatabaseBuilder<AppDatabase>())
        try {
            val dao = database.notificationDao()
            val client = fakeClient(InMemorySession(authDto("user", "access", "refresh")), respond = ::respond)
            block(OfflineFirstNotificationRepository(dao, NotificationServiceImpl(client)), dao)
        } finally {
            database.close()
        }
    }

    private suspend fun NotificationDao.ids() = observeAll().first().map { it.id }

    @Test
    fun olderPagesAreAddedUntilTheLastOne() = withDatabase { repository, dao ->
        assertTrue(repository.loadPage(0).dataOrFail())
        assertEquals(serverIds.take(50), dao.ids())
        assertTrue(repository.loadPage(1).dataOrFail())
        assertFalse(repository.loadPage(2).dataOrFail())
        assertEquals(serverIds, dao.ids())
    }

    @Test
    fun aNewMessageRefreshKeepsOlderNotifications() = withDatabase { repository, dao ->
        repository.loadPage(0).dataOrFail()
        repository.loadPage(1).dataOrFail()
        serverIds = serverIds - "n3"
        readIds = setOf("n5")
        repository.refreshNewest().dataOrFail()
        assertEquals((0 until 100).map { "n$it" } - "n3", dao.ids())
        assertTrue(dao.observeAll().first().single { it.id == "n5" }.isRead)
    }

    @Test
    fun aRefreshWithNothingOlderRemovesWhatTheServerDeleted() = withDatabase { repository, dao ->
        dao.upsertAll(listOf(NotificationEntity("old", "NEW_MESSAGE", "c", 1, isRead = false)))
        serverIds = listOf("n0", "n1")
        repository.refreshNewest().dataOrFail()
        assertEquals(listOf("n0", "n1"), dao.ids())
        serverIds = emptyList()
        repository.refreshNewest().dataOrFail()
        assertEquals(emptyList(), dao.ids())
    }

    @Test
    fun homeScreenRefreshDropsOlderNotificationsFromTheBadge() = withDatabase { repository, dao ->
        repository.loadPage(0).dataOrFail()
        repository.loadPage(1).dataOrFail()
        readIds = serverIds.toSet()
        repository.refresh().dataOrFail()
        assertEquals(0, dao.observeUnreadCount().first())
        assertEquals(50, dao.ids().size)
    }

    private fun AppScene.savedCount() = notificationDao.rows.value.size

    private suspend fun AppScene.openNotifications() {
        settleUntil("the home screen refresh") { savedCount() == 50 }
        pages.clear()
        navController.navigate(Screen.Notifications)
        settleUntil("the newest notifications") { pages.isNotEmpty() && savedCount() == 50 }
        settle()
    }

    @Test
    fun scrollingDownLoadsOlderNotifications() = withAppScene(Graph.Patient, respond = ::respond) {
        openNotifications()
        assertEquals(listOf(0), pages.toList())
        scrollTo(50)
        settleUntil("the second page") { savedCount() == 100 }
        settle()
        scrollTo(100)
        settleUntil("all notifications") { savedCount() == 120 }
        settle()
        scrollTo(119)
        assertEquals(listOf(0, 1, 2), pages.toList())
        assertFalse(shows("Try again"))
    }

    @Test
    fun olderNotificationsCanBeRetriedAfterAnError() = withAppScene(Graph.Patient, respond = ::respond) {
        failOlderPages = true
        openNotifications()
        scrollTo(50)
        settleUntil("the error") { shows("Try again") }
        assertEquals(50, savedCount())
        assertEquals(listOf(0, 1), pages.toList())
        failOlderPages = false
        click("Try again")
        settleUntil("the second page") { savedCount() == 100 }
        assertEquals(1, pages[2])
    }
}

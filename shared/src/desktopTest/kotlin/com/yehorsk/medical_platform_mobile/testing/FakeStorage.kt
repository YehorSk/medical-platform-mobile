package com.yehorsk.medical_platform_mobile.testing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.yehorsk.medical_platform_mobile.core.data.database.LocalDatabaseCleaner
import com.yehorsk.medical_platform_mobile.core.data.datastore.PinDataStore
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.domain.repository.PinStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryPreferences : DataStore<Preferences> {
    private val mutex = Mutex()
    override val data = MutableStateFlow(emptyPreferences())
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        mutex.withLock { transform(data.value).also { data.value = it } }
}

class InMemoryNotificationDao : NotificationDao {
    val rows = MutableStateFlow<List<NotificationEntity>>(emptyList())
    override suspend fun upsertAll(notifications: List<NotificationEntity>) {
        val ids = notifications.map { it.id }
        rows.update { current -> current.filterNot { it.id in ids } + notifications }
    }
    override fun observeAll(): Flow<List<NotificationEntity>> =
        rows.map { all -> all.sortedByDescending { it.createdAt } }
    override fun observeUnreadCount(): Flow<Int> = rows.map { all -> all.count { !it.isRead } }
    override fun observeUnreadCountByType(type: String): Flow<Int> =
        rows.map { all -> all.count { !it.isRead && it.type == type } }
    override suspend fun getUnreadIds(type: String, referenceId: String): List<String> =
        rows.value.filter { !it.isRead && it.type == type && it.referenceId == referenceId }.map { it.id }
    override suspend fun markAsRead(id: String): Int {
        rows.update { all -> all.map { if (it.id == id) it.copy(isRead = true) else it } }
        return rows.value.count { it.id == id }
    }
    override suspend fun markAllAsRead() = rows.update { all -> all.map { it.copy(isRead = true) } }
    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
    override suspend fun deleteNewerThan(createdAt: Long) =
        rows.update { all -> all.filterNot { it.createdAt > createdAt } }
}

fun sessionManager(
    session: SessionStorage,
    pinStorage: PinStorage = PinDataStore(InMemoryPreferences(), SilentLogger),
    notificationDao: NotificationDao = InMemoryNotificationDao(),
    events: AuthEventManager = AuthEventManager()
) = SessionManager(session, pinStorage, LocalDatabaseCleaner(notificationDao, SilentLogger), events)

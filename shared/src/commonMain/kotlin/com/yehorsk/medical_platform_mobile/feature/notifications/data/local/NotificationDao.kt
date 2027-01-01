package com.yehorsk.medical_platform_mobile.feature.notifications.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Upsert
    suspend fun upsertAll(notifications: List<NotificationEntity>)

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0 AND type = :type")
    fun observeUnreadCountByType(type: String): Flow<Int>

    @Query("SELECT id FROM notifications WHERE isRead = 0 AND type = :type AND referenceId = :referenceId")
    suspend fun getUnreadIds(type: String, referenceId: String): List<String>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String): Int

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications")
    suspend fun deleteAll()

    @Query("DELETE FROM notifications WHERE createdAt > :createdAt")
    suspend fun deleteNewerThan(createdAt: Long)

    @Transaction
    suspend fun replaceNewest(notifications: List<NotificationEntity>) {
        notifications.minOfOrNull { it.createdAt }?.let { deleteNewerThan(it) }
        upsertAll(notifications)
    }

    @Transaction
    suspend fun replaceAll(notifications: List<NotificationEntity>) {
        deleteAll()
        upsertAll(notifications)
    }
}

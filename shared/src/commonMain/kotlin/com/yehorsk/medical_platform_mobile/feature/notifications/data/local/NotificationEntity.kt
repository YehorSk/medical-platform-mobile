package com.yehorsk.medical_platform_mobile.feature.notifications.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val referenceId: String,
    val createdAt: Long,
    val isRead: Boolean
)

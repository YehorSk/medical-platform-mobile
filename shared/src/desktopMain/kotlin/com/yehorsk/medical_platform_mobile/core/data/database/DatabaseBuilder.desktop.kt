package com.yehorsk.medical_platform_mobile.core.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import com.yehorsk.medical_platform_mobile.core.util.appDataDirectory
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val directory = appDataDirectory
    if (!directory.exists()) {
        directory.mkdirs()
    }
    return Room.databaseBuilder<AppDatabase>(
        name = File(directory, DATABASE_FILE_NAME).absolutePath
    )
}

package com.practicum.vkeducation.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.practicum.vkeducation.data.dao.AppDetailsDao
import com.practicum.vkeducation.data.entity.AppDetailsEntity

@Database(entities = [AppDetailsEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}

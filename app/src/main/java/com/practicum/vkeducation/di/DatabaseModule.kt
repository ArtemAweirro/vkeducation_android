package com.practicum.vkeducation.di

import android.content.Context
import androidx.room.Room
import com.practicum.vkeducation.data.dao.AppDetailsDao
import com.practicum.vkeducation.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "vkeducation.db"
            ).fallbackToDestructiveMigration(false).build()
    }

    @Provides
    @Singleton
    fun provideAppDetailsDao(
        database: AppDatabase
    ): AppDetailsDao {
        return database.appDetailsDao()
    }
}

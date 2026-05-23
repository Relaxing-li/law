package com.example.lawguard.di

import android.content.Context
import androidx.room.Room
import com.example.lawguard.data.local.db.LawGuardDatabase
import com.example.lawguard.data.local.db.dao.SearchHistoryDao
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
    fun provideDatabase(@ApplicationContext context: Context): LawGuardDatabase {
        return Room.databaseBuilder(
            context,
            LawGuardDatabase::class.java,
            "lawguard_database"
        )
            .addMigrations(LawGuardDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: LawGuardDatabase): SearchHistoryDao {
        return database.searchHistoryDao()
    }
}

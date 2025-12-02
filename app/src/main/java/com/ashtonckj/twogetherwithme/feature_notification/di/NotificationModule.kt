package com.ashtonckj.twogetherwithme.feature_notification.di

import android.content.Context
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_notification.data.local.NotificationDao
import com.ashtonckj.twogetherwithme.feature_notification.data.local.NotificationDatabase
import com.ashtonckj.twogetherwithme.feature_notification.data.repository.NotificationRepositoryImpl
import com.ashtonckj.twogetherwithme.feature_notification.domain.repository.NotificationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationBindModule {

    @Binds
    abstract fun bindNotificationRepository(
        impl: NotificationRepositoryImpl
    ): NotificationRepository
}

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule {

    @Provides
    @Singleton
    fun provideNotificationDatabase(@ApplicationContext context: Context): NotificationDatabase {
        return NotificationDatabase.getDatabase(context)
    }

    @Provides
    fun provideNotificationDao(database: NotificationDatabase): NotificationDao {
        return database.notificationDao()
    }
}
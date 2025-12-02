package com.ashtonckj.twogetherwithme.feature_appointment.di

import android.content.Context
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentDao
import com.ashtonckj.twogetherwithme.feature_appointment.data.local.AppointmentDatabase
import com.ashtonckj.twogetherwithme.feature_appointment.data.repository.AppointmentRepositoryImpl
import com.ashtonckj.twogetherwithme.feature_appointment.domain.repository.AppointmentRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppointmentBindModule {

    @Binds
    abstract fun bindAppointmentRepository(
        impl: AppointmentRepositoryImpl
    ): AppointmentRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppointmentModule {

    @Provides
    @Singleton
    fun provideAppointmentDatabase(@ApplicationContext context: Context): AppointmentDatabase {
        return AppointmentDatabase.getDatabase(context)
    }

    @Provides
    fun provideAppointmentDao(database: AppointmentDatabase): AppointmentDao {
        return database.appointmentDao()
    }
}
package com.ashtonckj.twogetherwithme.feature_profile.di

import android.content.Context
import com.ashtonckj.twogetherwithme.core.utils.SessionManager
import com.ashtonckj.twogetherwithme.feature_profile.data.local.ProfileDao
import com.ashtonckj.twogetherwithme.feature_profile.data.local.ProfileDatabase
import com.ashtonckj.twogetherwithme.feature_profile.data.repository.ProfileRepositoryImpl
import com.ashtonckj.twogetherwithme.feature_profile.domain.repository.ProfileRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    @Provides
    @Singleton
    fun provideProfileDatabase(
        @ApplicationContext context: Context
    ): ProfileDatabase {
        return ProfileDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideProfileDao(
        database: ProfileDatabase
    ): ProfileDao {
        return database.profileDao()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        profileDao: ProfileDao,
        firestore: FirebaseFirestore,
        sessionManager: SessionManager,
        @ApplicationContext context: Context
    ): ProfileRepository {
        return ProfileRepositoryImpl(profileDao, firestore, sessionManager, context)
    }
}
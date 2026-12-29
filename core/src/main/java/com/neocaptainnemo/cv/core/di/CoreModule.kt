package com.neocaptainnemo.cv.core.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.database.FirebaseDatabase
import com.neocaptainnemo.cv.core.analytics.AnalyticsService
import com.neocaptainnemo.cv.core.analytics.AnalyticsServiceImpl
import com.neocaptainnemo.cv.core.data.CvRepository
import com.neocaptainnemo.cv.core.data.CvRepositoryImpl
import com.neocaptainnemo.cv.core.locale.LocaleService
import com.neocaptainnemo.cv.core.locale.LocaleServiceImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {

    @Binds
    @Singleton
    internal abstract fun bindAnalyticsService(
        analyticsServiceImpl: AnalyticsServiceImpl
    ): AnalyticsService

    @Binds
    @Singleton
    internal abstract fun bindCvRepository(cvRepositoryImpl: CvRepositoryImpl): CvRepository

    @Binds
    @Singleton
    internal abstract fun bindLocaleService(localeServiceImpl: LocaleServiceImpl): LocaleService

    companion object {

        @Provides
        @Singleton
        fun provideFirebaseDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance().apply {
            runCatching { setPersistenceEnabled(true) }
        }

        @Provides
        @Singleton
        fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics =
            FirebaseAnalytics.getInstance(context)
    }
}

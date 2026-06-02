package com.example.showtrack.di

import android.content.Context
import android.content.SharedPreferences
import com.example.core.analytics.AnalyticsService
import com.example.showtrack.analytics.AppMetricaAnalyticsService
import com.example.showtrack.remoteconfig.FirebaseRemoteConfigService
import com.example.showtrack.remoteconfig.RemoteConfigService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideAnalyticsService(): AnalyticsService = AppMetricaAnalyticsService()

    // Пункт 5: Remote Config через фасад
    @Provides @Singleton
    fun provideRemoteConfigService(): RemoteConfigService = FirebaseRemoteConfigService()

    // SharedPreferences для хранения FCM-токена (пункт 2)
    @Provides @Singleton
    fun provideSharedPreferences(@ApplicationContext ctx: Context): SharedPreferences =
        ctx.getSharedPreferences("showtrack_prefs", Context.MODE_PRIVATE)
}

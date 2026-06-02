package com.example.presentation.di

import android.content.Context
import com.example.core.auth.AuthService
import com.example.core.security.TokenRepository
import com.example.domain.repository.IMovieRepository
import com.example.domain.usecase.*
import com.example.presentation.login.AuthServiceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides @Singleton
    fun provideGetPopularMoviesUseCase(r: IMovieRepository) = GetPopularMoviesUseCase(r)

    @Provides @Singleton
    fun provideSearchMoviesUseCase(r: IMovieRepository) = SearchMoviesUseCase(r)

    @Provides @Singleton
    fun provideGetMovieDetailUseCase(r: IMovieRepository) = GetMovieDetailUseCase(r)

    @Provides @Singleton
    fun provideToggleFavoriteUseCase(r: IMovieRepository) = ToggleFavoriteUseCase(r)

    @Provides @Singleton
    fun provideGetFavoritesUseCase(r: IMovieRepository) = GetFavoritesUseCase(r)
}

@Module
@InstallIn(SingletonComponent::class)
object ServicesModule {

    // AnalyticsService намеренно НЕ объявлен здесь.
    // Реальная реализация (AppMetricaAnalyticsService) предоставляется
    // в :app/di/AppModule.kt через @Provides.
    // Это позволяет :presentation не зависеть от конкретного SDK аналитики.

    @Provides @Singleton
    fun provideTokenRepository(@ApplicationContext ctx: Context): TokenRepository =
        TokenRepository(ctx)

    @Provides @Singleton
    fun provideAuthService(
        @ApplicationContext ctx: Context,
        tokenRepository: TokenRepository
    ): AuthService = AuthServiceImpl(ctx, tokenRepository)
}

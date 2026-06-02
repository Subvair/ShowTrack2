package com.example.showtrack.analytics

import com.example.core.analytics.FakeAnalyticsService
import com.example.domain.model.Movie
import com.example.domain.model.Result
import com.example.domain.usecase.GetPopularMoviesUseCase
import com.example.domain.usecase.SearchMoviesUseCase
import com.example.presentation.movielist.viewmodel.MovieListViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    // Пункт 1: используем FakeAnalyticsService вместо AppMetricaAnalyticsService
    // Это позволяет тестировать ViewModel без реального SDK
    private lateinit var fakeAnalytics: FakeAnalyticsService
    private lateinit var getPopularMovies: GetPopularMoviesUseCase
    private lateinit var searchMovies: SearchMoviesUseCase
    private lateinit var viewModel: MovieListViewModel

    private val testMovies = listOf(
        Movie(1, "Breaking Bad", "A chemistry teacher...", null, 9.5, "2008"),
        Movie(2, "Game of Thrones", "Nine noble families...", null, 8.0, "2011")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAnalytics = FakeAnalyticsService()
        getPopularMovies = mockk()
        searchMovies = mockk()

        coEvery { getPopularMovies() } returns Result.Success(testMovies)
        coEvery { getPopularMovies(any()) } returns Result.Success(testMovies)

        viewModel = MovieListViewModel(getPopularMovies, searchMovies, fakeAnalytics)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Пункт 1: Тест 1 — при открытии экрана логируется screen_viewed с нужными параметрами
     */
    @Test
    fun `onScreenViewed tracks screen_viewed event with correct screen_name`() {
        // When
        viewModel.onScreenViewed()

        // Then
        val events = fakeAnalytics.recordedEvents
        assertTrue("Должно быть хотя бы одно событие", events.isNotEmpty())

        val screenViewedEvent = events.find { it.first == "screen_viewed" }
        assertNotNull("Событие screen_viewed должно быть записано", screenViewedEvent)
        assertEquals("movie_list", screenViewedEvent!!.second["screen_name"])
    }

    /**
     * Пункт 1: Тест 2 — при ошибке загрузки trackError вызывается
     */
    @Test
    fun `load popular shows tracks error when network fails`() = runTest {
        // Given: сеть недоступна
        coEvery { getPopularMovies() } returns Result.Error("Network error", null)
        coEvery { getPopularMovies(any()) } returns Result.Error("Network error", null)

        val analytics = FakeAnalyticsService()
        val vm = MovieListViewModel(getPopularMovies, searchMovies, analytics)

        advanceUntilIdle()

        // Then: ошибка залогирована
        val errors = analytics.recordedErrors
        assertTrue("Должна быть записана ошибка", errors.isNotEmpty())
        assertTrue(errors.any { it.first.contains("Load popular shows failed", ignoreCase = true) })
    }

    /**
     * Пункт 1: Тест 3 — поиск логирует событие search_performed с query и results count
     */
    @Test
    fun `search logs search_performed event with query and results count`() = runTest {
        // Given
        val query = "breaking bad"
        coEvery { searchMovies(query) } returns Result.Success(testMovies)

        // When
        viewModel.onSearchQueryChanged(query)
        advanceTimeBy(500) // ждём debounce 400ms
        advanceUntilIdle()

        // Then
        val searchEvent = fakeAnalytics.recordedEvents.find { it.first == "search_performed" }
        assertNotNull("Событие search_performed должно быть записано", searchEvent)
        assertEquals(query, searchEvent!!.second["query"])
        assertEquals(testMovies.size, searchEvent.second["results"])
    }
}

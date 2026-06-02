package com.example.presentation.movielist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.analytics.AnalyticsService
import com.example.domain.model.Movie
import com.example.domain.model.Result
import com.example.domain.usecase.GetPopularMoviesUseCase
import com.example.domain.usecase.SearchMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MovieListUiState(
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false
)

/**
 * Пункт 1: ViewModel использует AnalyticsService для отслеживания событий.
 * Зависит только от интерфейса — не от AppMetrica напрямую.
 */
@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val getPopularMovies: GetPopularMoviesUseCase,
    private val searchMovies: SearchMoviesUseCase,
    private val analytics: AnalyticsService   // фасад аналитики
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieListUiState())
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        loadPopular()
        observeSearch()
    }

    /**
     * Пункт 1: Логируем открытие экрана с параметром screen_name
     */
    fun onScreenViewed() {
        analytics.trackEvent(
            name = "screen_viewed",
            params = mapOf("screen_name" to "movie_list")
        )
    }

    private fun loadPopular() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getPopularMovies()) {
                is Result.Success -> _uiState.update { it.copy(movies = result.data, isLoading = false) }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.message, isLoading = false) }
                    analytics.trackError("Load popular shows failed", result.cause)
                }
                else -> {}
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery.debounce(400).distinctUntilChanged().collectLatest { query ->
                if (query.isBlank()) {
                    loadPopular()
                } else {
                    _uiState.update { it.copy(isLoading = true) }
                    when (val result = searchMovies(query)) {
                        is Result.Success -> {
                            _uiState.update { it.copy(movies = result.data, isLoading = false) }
                            analytics.trackEvent("search_performed", mapOf("query" to query, "results" to result.data.size))
                        }
                        is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                        else -> {}
                    }
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        _searchQuery.value = query
    }

    fun onSearchToggle() {
        val active = !_uiState.value.isSearchActive
        _uiState.update { it.copy(isSearchActive = active, searchQuery = "") }
        if (!active) { _searchQuery.value = ""; loadPopular() }
    }

    fun retry() = loadPopular()
}

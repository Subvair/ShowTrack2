package com.example.presentation.moviedetail.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.analytics.AnalyticsService
import com.example.domain.model.Movie
import com.example.domain.model.MovieDetail
import com.example.domain.model.Result
import com.example.domain.usecase.GetMovieDetailUseCase
import com.example.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MovieDetailUiState(
    val movie: MovieDetail? = null,
    val isLoading: Boolean = false,
    val isFavorite: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val getMovieDetail: GetMovieDetailUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val analytics: AnalyticsService
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        if (_uiState.value.movie?.id == id) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getMovieDetail(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(movie = result.data, isLoading = false) }
                    analytics.trackEvent("screen_viewed", mapOf("screen_name" to "movie_detail", "show_id" to id))
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> {}
            }
        }
    }

    fun onToggleFavorite() {
        val detail = _uiState.value.movie ?: return
        viewModelScope.launch {
            val movie = Movie(detail.id, detail.title, detail.overview, detail.posterPath, detail.rating, detail.releaseDate)
            when (val result = toggleFavorite(movie)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isFavorite = result.data) }
                    analytics.trackEvent("favorite_toggled", mapOf("show_id" to detail.id, "is_favorite" to result.data))
                }
                else -> {}
            }
        }
    }
}

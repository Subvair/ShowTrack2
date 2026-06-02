package com.example.domain.usecase

import com.example.domain.model.Movie
import com.example.domain.model.MovieDetail
import com.example.domain.model.Result
import com.example.domain.repository.IMovieRepository

class GetPopularMoviesUseCase(private val r: IMovieRepository) {
    suspend operator fun invoke(page: Int = 1): Result<List<Movie>> = r.getPopularMovies(page)
}

class SearchMoviesUseCase(private val r: IMovieRepository) {
    suspend operator fun invoke(query: String): Result<List<Movie>> {
        if (query.isBlank()) return Result.Error("Empty query")
        return r.searchMovies(query.trim())
    }
}

class GetMovieDetailUseCase(private val r: IMovieRepository) {
    suspend operator fun invoke(id: Int): Result<MovieDetail> {
        if (id <= 0) return Result.Error("Invalid ID")
        return r.getMovieDetail(id)
    }
}

class ToggleFavoriteUseCase(private val r: IMovieRepository) {
    suspend operator fun invoke(movie: Movie): Result<Boolean> = r.toggleFavorite(movie)
}

class GetFavoritesUseCase(private val r: IMovieRepository) {
    suspend operator fun invoke(): Result<List<Movie>> = r.getFavorites()
}

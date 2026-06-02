package com.example.domain.repository

import com.example.domain.model.Movie
import com.example.domain.model.MovieDetail
import com.example.domain.model.Result

interface IMovieRepository {
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>
    suspend fun getMovieDetail(id: Int): Result<MovieDetail>
    suspend fun getFavorites(): Result<List<Movie>>
    suspend fun toggleFavorite(movie: Movie): Result<Boolean>
    suspend fun isFavorite(movieId: Int): Boolean
}

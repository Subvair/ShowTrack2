package com.example.data.repository

import com.example.data.remote.api.ShowApiService
import com.example.data.remote.mapper.toMovie
import com.example.data.remote.mapper.toMovieDetail
import com.example.domain.model.Movie
import com.example.domain.model.MovieDetail
import com.example.domain.model.Result
import com.example.domain.repository.IMovieRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShowRepositoryImpl @Inject constructor(
    private val api: ShowApiService
) : IMovieRepository {

    private val favorites = mutableMapOf<Int, Movie>()

    override suspend fun getPopularMovies(page: Int) = safeCall {
        api.getShows(page - 1).map { it.toMovie() }
    }

    override suspend fun searchMovies(query: String, page: Int) = safeCall {
        api.searchShows(query).map { it.show.toMovie() }
    }

    override suspend fun getMovieDetail(id: Int) = safeCall {
        api.getShowById(id).toMovieDetail()
    }

    override suspend fun getFavorites(): Result<List<Movie>> =
        Result.Success(favorites.values.toList())

    override suspend fun toggleFavorite(movie: Movie): Result<Boolean> = try {
        if (favorites.containsKey(movie.id)) { favorites.remove(movie.id); Result.Success(false) }
        else { favorites[movie.id] = movie; Result.Success(true) }
    } catch (e: Exception) { Result.Error(e.message ?: "Error", e) }

    override suspend fun isFavorite(movieId: Int) = favorites.containsKey(movieId)

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.Success(block())
    } catch (e: Exception) { Result.Error(e.message ?: "Network error", e) }
}

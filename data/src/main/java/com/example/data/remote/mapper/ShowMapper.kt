package com.example.data.remote.mapper

import com.example.data.remote.dto.ShowDto
import com.example.domain.model.Movie
import com.example.domain.model.MovieDetail

fun ShowDto.toMovie() = Movie(
    id = id, title = name,
    overview = summary?.replace(Regex("<[^>]*>"), "") ?: "",
    posterPath = image?.medium, rating = rating?.average ?: 0.0,
    releaseDate = premiered ?: ""
)

fun ShowDto.toMovieDetail() = MovieDetail(
    id = id, title = name,
    overview = summary?.replace(Regex("<[^>]*>"), "") ?: "",
    posterPath = image?.medium, backdropPath = image?.original,
    rating = rating?.average ?: 0.0, releaseDate = premiered ?: "",
    runtime = runtime, genres = genres, tagline = network?.name,
    status = status
)

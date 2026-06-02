package com.example.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val rating: Double,
    val releaseDate: String,
    val voteCount: Int = 0
)

package com.example.data.remote.api

import com.example.data.remote.dto.SearchResultDto
import com.example.data.remote.dto.ShowDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ShowApiService {
    @GET("shows")
    suspend fun getShows(@Query("page") page: Int = 0): List<ShowDto>

    @GET("search/shows")
    suspend fun searchShows(@Query("q") query: String): List<SearchResultDto>

    @GET("shows/{id}")
    suspend fun getShowById(@Path("id") id: Int): ShowDto
}

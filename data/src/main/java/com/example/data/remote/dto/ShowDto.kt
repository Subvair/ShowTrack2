package com.example.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ShowDto(
    @SerializedName("id")        val id: Int,
    @SerializedName("name")      val name: String = "",
    @SerializedName("summary")   val summary: String? = null,
    @SerializedName("image")     val image: ShowImageDto? = null,
    @SerializedName("rating")    val rating: ShowRatingDto? = null,
    @SerializedName("genres")    val genres: List<String> = emptyList(),
    @SerializedName("premiered") val premiered: String? = null,
    @SerializedName("status")    val status: String = "",
    @SerializedName("runtime")   val runtime: Int? = null,
    @SerializedName("network")   val network: ShowNetworkDto? = null
)

data class ShowImageDto(
    @SerializedName("medium")   val medium: String? = null,
    @SerializedName("original") val original: String? = null
)

data class ShowRatingDto(@SerializedName("average") val average: Double? = null)
data class ShowNetworkDto(@SerializedName("name") val name: String? = null)

data class SearchResultDto(
    @SerializedName("score") val score: Double = 0.0,
    @SerializedName("show")  val show: ShowDto
)

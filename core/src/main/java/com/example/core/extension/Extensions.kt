package com.example.core.extension

fun String?.orUnknown(): String = if (isNullOrBlank()) "Неизвестно" else this!!
fun Double?.toRatingString(): String = if (this == null) "—" else String.format("%.1f", this)
fun String?.removeHtml(): String = this?.replace(Regex("<[^>]*>"), "") ?: ""
// TVMaze возвращает полные https:// URL — функция для совместимости с UI
fun String?.toImageUrl(): String? = this?.ifBlank { null }

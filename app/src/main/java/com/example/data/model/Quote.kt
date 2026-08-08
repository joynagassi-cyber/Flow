package com.example.data.model

data class Quote(
    val id: Int,
    val quote: String,
    val author: String,
    val category: String,
    val type: String, // "bible" or "historical"
    val context: String,
    val reflection: String,
    val isFavorite: Boolean = false,
    val savedCount: Int = (100..1500).random(),
    val sharedCount: Int = (50..600).random()
)

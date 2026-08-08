package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: Int,
    val quote: String,
    val author: String,
    val category: String,
    val type: String,
    val context: String,
    val reflection: String,
    val isFavorite: Boolean = false,
    val savedCount: Int = 120,
    val sharedCount: Int = 45
)

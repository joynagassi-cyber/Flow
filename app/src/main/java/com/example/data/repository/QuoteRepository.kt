package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.QuoteEntity
import com.example.data.model.Quote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray

class QuoteRepository(private val context: Context) {
    private val quoteDao = AppDatabase.getDatabase(context).quoteDao()

    suspend fun initializeDatabaseIfEmpty() {
        withContext(Dispatchers.IO) {
            val count = quoteDao.getQuoteCount()
            if (count == 0) {
                val jsonString = context.assets.open("quotes.json").bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)
                val entityList = mutableListOf<QuoteEntity>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    entityList.add(
                        QuoteEntity(
                            id = obj.getInt("id"),
                            quote = obj.getString("quote"),
                            author = obj.getString("author"),
                            category = obj.getString("category"),
                            type = obj.optString("type", "historical"),
                            context = obj.optString("context", "Contexte de réflexion"),
                            reflection = obj.optString("reflection", "Pensée du jour"),
                            isFavorite = false,
                            savedCount = (100..1500).random(),
                            sharedCount = (40..500).random()
                        )
                    )
                }
                quoteDao.insertQuotes(entityList)
            }
        }
    }

    fun getAllQuotes(): Flow<List<Quote>> = quoteDao.getAllQuotes().map { list -> list.map { it.toDomain() } }

    fun getFavoriteQuotes(): Flow<List<Quote>> = quoteDao.getFavoriteQuotes().map { list -> list.map { it.toDomain() } }

    fun searchQuotes(query: String): Flow<List<Quote>> = quoteDao.searchQuotes(query).map { list -> list.map { it.toDomain() } }

    fun getQuotesByCategory(category: String): Flow<List<Quote>> = quoteDao.getQuotesByCategory(category).map { list -> list.map { it.toDomain() } }

    suspend fun toggleFavorite(id: Int, currentFavorite: Boolean) {
        quoteDao.updateFavorite(id, !currentFavorite)
    }

    suspend fun getQuoteById(id: Int): Quote? {
        return quoteDao.getQuoteById(id)?.toDomain()
    }

    private fun QuoteEntity.toDomain() = Quote(
        id = id,
        quote = quote,
        author = author,
        category = category,
        type = type,
        context = context,
        reflection = reflection,
        isFavorite = isFavorite,
        savedCount = savedCount,
        sharedCount = sharedCount
    )
}

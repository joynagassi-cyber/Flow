package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Quote
import com.example.data.repository.QuoteRepository
import com.example.notification.DailyQuoteNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuoteRepository(application)
    private val prefs = application.getSharedPreferences("flow_prefs", Context.MODE_PRIVATE)
    private val notificationManager = DailyQuoteNotificationManager(application)

    // Dark Mode state
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("key_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Daily Notification state
    private val _isNotificationEnabled = MutableStateFlow(prefs.getBoolean("key_notif_enabled", true))
    val isNotificationEnabled: StateFlow<Boolean> = _isNotificationEnabled.asStateFlow()

    private val _notificationHour = MutableStateFlow(prefs.getInt("key_notif_hour", 8))
    val notificationHour: StateFlow<Int> = _notificationHour.asStateFlow()

    private val _notificationMinute = MutableStateFlow(prefs.getInt("key_notif_minute", 0))
    val notificationMinute: StateFlow<Int> = _notificationMinute.asStateFlow()

    // Search and filter state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Tout")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Selected Quote for Modal Detail
    private val _selectedQuoteForDetail = MutableStateFlow<Quote?>(null)
    val selectedQuoteForDetail: StateFlow<Quote?> = _selectedQuoteForDetail.asStateFlow()

    // Quotes flow from Room
    val allQuotes: StateFlow<List<Quote>> = repository.getAllQuotes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteQuotes: StateFlow<List<Quote>> = repository.getFavoriteQuotes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Daily quote index or selected index
    private val _currentDailyQuoteIndex = MutableStateFlow(0)
    val currentDailyQuoteIndex: StateFlow<Int> = _currentDailyQuoteIndex.asStateFlow()

    val filteredQuotes: StateFlow<List<Quote>> = combine(allQuotes, searchQuery, selectedCategory) { list, query, category ->
        list.filter { quote ->
            val matchesQuery = query.isBlank() ||
                    quote.quote.contains(query, ignoreCase = true) ||
                    quote.author.contains(query, ignoreCase = true) ||
                    quote.category.contains(query, ignoreCase = true)

            val matchesCategory = when (category) {
                "Tout" -> true
                "Versets Bibliques" -> quote.category == "Versets Bibliques"
                "Grandes Figures" -> quote.category == "Grandes Figures"
                "Sagesse" -> quote.category == "Sagesse" || quote.category == "Versets Bibliques"
                "Philosophie" -> quote.category == "Grandes Figures" || quote.category == "Philosophie"
                else -> quote.category.equals(category, ignoreCase = true)
            }

            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs.edit().putBoolean("key_dark_mode", enabled).apply()
    }

    fun toggleNotification(enabled: Boolean) {
        _isNotificationEnabled.value = enabled
        prefs.edit().putBoolean("key_notif_enabled", enabled).apply()
        if (enabled) {
            triggerNotificationTest("Inspiration Quotidienne Activée ✨", "Vous recevrez votre citation chaque matin à ${String.format("%02d:%02d", _notificationHour.value, _notificationMinute.value)}.")
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        _notificationHour.value = hour
        _notificationMinute.value = minute
        prefs.edit().putInt("key_notif_hour", hour).putInt("key_notif_minute", minute).apply()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(quote: Quote) {
        viewModelScope.launch {
            repository.toggleFavorite(quote.id, quote.isFavorite)
        }
    }

    fun nextDailyQuote() {
        val list = allQuotes.value
        if (list.isNotEmpty()) {
            _currentDailyQuoteIndex.value = (_currentDailyQuoteIndex.value + 1) % list.size
        }
    }

    fun showQuoteDetail(quote: Quote) {
        _selectedQuoteForDetail.value = quote
    }

    fun closeQuoteDetail() {
        _selectedQuoteForDetail.value = null
    }

    fun shareQuote(context: Context, quote: Quote) {
        val shareText = "\"${quote.quote}\"\n\n— ${quote.author}\n(${quote.category})\n\nExtrait de l'application Flow"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Citation de ${quote.author}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Partager la citation"))
    }

    fun triggerNotificationTest(title: String? = null, content: String? = null) {
        viewModelScope.launch {
            notificationManager.sendQuoteNotification(title, content)
        }
    }
}

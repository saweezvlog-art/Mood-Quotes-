package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeneratedQuote
import com.example.data.local.AppDatabase
import com.example.data.model.MoodLog
import com.example.data.repository.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = MoodRepository(db.moodDao())

    val allLogs: StateFlow<List<MoodLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteLogs: StateFlow<List<MoodLog>> = repository.favoriteLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentQuote = MutableStateFlow<MoodLog?>(null)
    val currentQuote: StateFlow<MoodLog?> = _currentQuote.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedMood = MutableStateFlow<String?>(null)
    val selectedMood: StateFlow<String?> = _selectedMood.asStateFlow()

    init {
        loadTodayLogIfExists()
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun loadTodayLogIfExists() {
        viewModelScope.launch {
            _isLoading.value = true
            val todayDate = getTodayDateString()
            val existingLog = repository.getLogByDate(todayDate)
            if (existingLog != null) {
                _currentQuote.value = existingLog
                _selectedMood.value = existingLog.mood
            } else {
                _currentQuote.value = null
                _selectedMood.value = null
            }
            _isLoading.value = false
        }
    }

    fun selectMoodAndGenerate(mood: String, forceRefresh: Boolean = false) {
        _selectedMood.value = mood
        viewModelScope.launch {
            _isLoading.value = true
            val todayDate = getTodayDateString()
            
            // Check if we already have today's log and NOT forcing refresh
            val existingLog = repository.getLogByDate(todayDate)
            if (existingLog != null && !forceRefresh) {
                _currentQuote.value = existingLog
                _isLoading.value = false
                return@launch
            }

            // Fetch custom quote from Gemini
            val generated = repository.fetchQuoteForMood(mood)
            val newLog = MoodLog(
                id = existingLog?.id ?: 0, // overwrite if exists and forced
                dateString = todayDate,
                mood = mood,
                quoteText = generated.quote,
                author = generated.author,
                reflection = generated.reflection,
                exercise = generated.exercise,
                isFavorite = existingLog?.isFavorite ?: false
            )
            val id = repository.insertLog(newLog)
            
            // Re-fetch to get complete object with DB id
            val savedLog = if (existingLog != null) {
                newLog.copy(id = existingLog.id)
            } else {
                newLog.copy(id = id.toInt())
            }
            _currentQuote.value = savedLog
            _isLoading.value = false
        }
    }

    fun toggleFavorite(log: MoodLog) {
        viewModelScope.launch {
            val updatedLog = log.copy(isFavorite = !log.isFavorite)
            repository.updateLog(updatedLog)
            
            // Sync with current displayed quote if it's the same one
            if (_currentQuote.value?.id == log.id) {
                _currentQuote.value = updatedLog
            }
        }
    }

    fun deleteLog(log: MoodLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
            if (_currentQuote.value?.id == log.id) {
                _currentQuote.value = null
                _selectedMood.value = null
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllLogs()
            _currentQuote.value = null
            _selectedMood.value = null
        }
    }
}

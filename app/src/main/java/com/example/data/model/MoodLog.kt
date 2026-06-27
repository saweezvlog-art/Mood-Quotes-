package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // e.g., "2026-06-27"
    val mood: String,       // e.g., "Grateful", "Anxious", "Tired", "Sad", "Excited", "Peaceful"
    val quoteText: String,
    val author: String,
    val reflection: String,  // Personalized advice / brief reflection
    val exercise: String,    // Small physical or mental practice (e.g., breathing)
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

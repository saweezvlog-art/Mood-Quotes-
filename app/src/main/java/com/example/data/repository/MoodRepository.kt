package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.api.GeneratedQuote
import com.example.data.local.MoodDao
import com.example.data.model.MoodLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MoodRepository(private val moodDao: MoodDao) {

    val allLogs: Flow<List<MoodLog>> = moodDao.getAllLogs()
    val favoriteLogs: Flow<List<MoodLog>> = moodDao.getFavoriteLogs()

    suspend fun getLogByDate(dateString: String): MoodLog? = withContext(Dispatchers.IO) {
        moodDao.getLogByDate(dateString)
    }

    suspend fun insertLog(log: MoodLog): Long = withContext(Dispatchers.IO) {
        moodDao.insertLog(log)
    }

    suspend fun updateLog(log: MoodLog) = withContext(Dispatchers.IO) {
        moodDao.updateLog(log)
    }

    suspend fun deleteLog(log: MoodLog) = withContext(Dispatchers.IO) {
        moodDao.deleteLog(log)
    }

    suspend fun clearAllLogs() = withContext(Dispatchers.IO) {
        moodDao.clearAllLogs()
    }

    suspend fun fetchQuoteForMood(mood: String): GeneratedQuote = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // If the key is empty or the placeholder default, use fallback immediately to avoid rate limit / unauth crashes
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            return@withContext FallbackQuotes.getFallbackQuote(mood)
        }

        val prompt = """
            You are an expert mental wellness guide and mindfulness coach. 
            Generate a personalized daily motivational quote, reflection, and physical/mental exercise for someone who is feeling "$mood".
            
            You MUST output a valid JSON object matching this exact schema:
            {
              "quote": "A powerful, beautifully worded, deep motivational quote related to feeling $mood.",
              "author": "The author of the quote (or 'Unknown' if anonymous/original)",
              "reflection": "A 2-3 sentence personalized comforting advice and deep reflection about why feeling $mood is natural and how to gently hold this feeling.",
              "exercise": "A practical, simple physical or mental exercise (like a specific breathing pattern, physical stretch, sensory technique, or journal prompt) to practice right now."
            }
            
            Ensure your response is raw JSON only. Do not wrap it in markdown block tags like ```json or similar, just return the raw JSON text.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.8f
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = "You are a calming, professional, wise therapist and mindfulness coach. Always generate helpful and inspiring content."))
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!rawText.isNullOrBlank()) {
                val cleanedText = cleanJsonResponse(rawText)
                val parsed = RetrofitClient.quoteAdapter.fromJson(cleanedText)
                if (parsed != null) {
                    return@withContext parsed
                }
            }
            FallbackQuotes.getFallbackQuote(mood)
        } catch (e: Exception) {
            e.printStackTrace()
            FallbackQuotes.getFallbackQuote(mood)
        }
    }

    private fun cleanJsonResponse(rawText: String): String {
        return rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()
    }
}

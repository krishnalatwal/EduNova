package com.edunova.data

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * AI tutor with two honest modes:
 *
 * 1. Offline tutor (default, no key, no network): keyword-matched answers
 *    grounded in the seeded lesson pack. It says so plainly.
 * 2. Online tutor (optional): if the user pastes their own Groq API key in
 *    Settings, questions go to Groq with the lesson catalogue as context.
 *    No key is embedded in the app, ever.
 *
 * The 2025 version asked Gemini to invent lesson JSON including "real YouTube
 * URLs" — a hallucination machine. That feature is deliberately gone:
 * generated content is never presented as verified links/facts.
 */
class TutorService(private val keyStore: SecureKeyStore) {

    fun hasOnlineKey(): Boolean = keyStore.hasApiKey()

    suspend fun ask(question: String, lessons: List<LessonEntity>, grade: Int): String {
        val apiKey = keyStore.apiKey()
        if (apiKey.isNullOrBlank()) return offlineAnswer(question, lessons)
        return try {
            onlineAnswer(apiKey, question, lessons, grade)
        } catch (e: Exception) {
            offlineAnswer(question, lessons) +
                "\n\n(Online tutor unreachable — answered offline instead.)"
        }
    }

    /** Keyword-grounded answer from the local lesson pack. */
    fun offlineAnswer(question: String, lessons: List<LessonEntity>): String {
        val q = question.lowercase()
        val match = lessons.maxByOrNull { lesson ->
            var score = 0
            val haystack = (lesson.title + " " + lesson.subject + " " + lesson.summary).lowercase()
            q.split(Regex("[^a-z0-9]+")).filter { it.length > 3 }.forEach { word ->
                if (haystack.contains(word)) score++
            }
            score
        }
        val bestScore = match?.let { lesson ->
            val haystack = (lesson.title + " " + lesson.subject + " " + lesson.summary).lowercase()
            q.split(Regex("[^a-z0-9]+")).filter { it.length > 3 }.count { haystack.contains(it) }
        } ?: 0

        if (match == null || bestScore == 0) {
            return "I'm the offline tutor — I answer from your downloaded lessons. " +
                "Try asking about fractions, photosynthesis, integers, heat, tenses, " +
                "the Mughals, equations, force, squares or light. " +
                "For open-ended questions, add your own free Groq API key in Settings."
        }
        val firstParagraph = match.content.split("\n\n").firstOrNull()?.trim().orEmpty()
        return "From your lesson \"${match.title}\" (Class ${match.grade} ${match.subject}):\n\n" +
            "$firstParagraph\n\nOpen the lesson for the full explanation, then try its quiz!"
    }

    private suspend fun onlineAnswer(
        apiKey: String,
        question: String,
        lessons: List<LessonEntity>,
        grade: Int
    ): String = withContext(Dispatchers.IO) {
        val catalogue = lessons.joinToString("\n") {
            "- Class ${it.grade} ${it.subject}: ${it.title} — ${it.summary}"
        }
        val system = "You are EduNova's friendly tutor for a Class $grade student in India. " +
            "Explain simply, in short paragraphs, with one everyday example. " +
            "If the question matches a lesson below, teach from it and name the lesson. " +
            "Never invent URLs or links.\nLessons:\n$catalogue"

        val body = JSONObject().apply {
            put("model", MODEL)
            put("max_tokens", 600)
            put("reasoning_effort", "low")
            put(
                "messages",
                JSONArray()
                    .put(JSONObject().put("role", "system").put("content", system))
                    .put(JSONObject().put("role", "user").put("content", question))
            )
        }

        val connection = (URL("https://api.groq.com/openai/v1/chat/completions")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
        }
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }
        if (code !in 200..299) throw IllegalStateException("Groq HTTP $code")
        val content = JSONObject(text)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .optString("content")
            .trim()
        if (content.isBlank()) throw IllegalStateException("Empty tutor reply")
        content
    }

    companion object {
        // Verified on Krishna's Groq key during Safar's AI assistant build.
        private const val MODEL = "openai/gpt-oss-20b"
    }
}

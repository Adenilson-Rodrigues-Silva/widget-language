package com.englshwidget.workers

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.Serializable

object DictionaryClient {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun fetchWord(word: String): WordResponse? {
        return try {
            val response = client.get("https://api.dictionaryapi.dev/api/v2/entries/en/$word")
            if (response.status.value == 200) {
                val results = response.body<List<WordResponse>>()
                results.firstOrNull()
            } else null
        } catch (e: Exception) {
            null
        }
    }
}

@Serializable
data class WordResponse(
    val word: String,
    val phonetics: List<Phonetic>,
    val meanings: List<Meaning>
)

@Serializable
data class Phonetic(val text: String? = null)

@Serializable
data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>
)

@Serializable
data class Definition(
    val definition: String,
    val example: String? = null
)

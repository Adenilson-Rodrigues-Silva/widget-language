package com.englshwidget.data

import android.util.Log
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class DictionaryResponse(
    val word: String,
    val phonetic: String? = null,
    val meanings: List<Meaning>
)

@Serializable
data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>
)

@Serializable
data class Definition(
    val definition: String
)

class VocabularyRepository {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun fetchWordDetails(lang: String, word: String): DictionaryResponse? {
        return try {
            val url = "https://api.dictionaryapi.dev/api/v2/entries/$lang/$word"
            val response: List<DictionaryResponse> = client.get(url).body()
            response.firstOrNull()
        } catch (e: Exception) {
            Log.e("VocabularyApp", "Erro na rede/API: ${e.message}")
            null
        }
    }
}

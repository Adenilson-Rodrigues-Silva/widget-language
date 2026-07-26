package com.englshwidget.workers

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.englshwidget.data.PreferencesManager
import com.englshwidget.data.dataStore
import com.englshwidget.widget.VocabularyWidget
import com.englshwidget.widget.VocabularyWidgetReceiver
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

class WordUpdateWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.dataStore.data.first()
        val lang = inputData.getString("lang") ?: prefs[PreferencesManager.LANGUAGE_KEY] ?: "en"

        return try {
            if (lang == "en") {
                // Tenta buscar da API
                val localWords = Json { ignoreUnknownKeys = true }.decodeFromString<List<WordEntry>>(
                    applicationContext.assets.open("english.json").bufferedReader().use { it.readText() }
                )
                val targetWord = localWords.random().palavra
                val apiData = DictionaryClient.fetchWord(targetWord)

                if (apiData != null) {
                    val meaning = apiData.meanings.firstOrNull()
                    // Pega até duas definições com seus respectivos exemplos
                    val defs = meaning?.definitions?.take(2)
                    
                    val formattedContent = defs?.joinToString("\n\n") { def ->
                        "DEFINITION: ${def.definition}${if (!def.example.isNullOrBlank()) "\nEXAMPLE: ${def.example.trim().removeSuffix(".") + "."}" else ""}"
                    } ?: "Sem definição"
                    
                    applicationContext.dataStore.edit { p ->
                        p[WORD_KEY] = apiData.word + "*" // Indicador de API
                        p[PHONETIC_KEY] = apiData.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text ?: ""
                        p[POS_KEY] = meaning?.partOfSpeech ?: ""
                        p[DEFINITION_KEY] = formattedContent
                    }
                } else {
                    // Fallback para local
                    performLocalUpdate("english.json")
                }
            } else {
                performLocalUpdate("italian.json")
            }

            // Força atualização
            val manager = androidx.glance.appwidget.GlanceAppWidgetManager(applicationContext)
            val glanceIds = manager.getGlanceIds(VocabularyWidget::class.java)
            glanceIds.forEach { id -> VocabularyWidget().update(applicationContext, id) }
            
            Result.success()
        } catch (e: Exception) {
            Log.e("VocabularyApp", "Erro: ${e.message}")
            Result.failure()
        }
    }

    private suspend fun performLocalUpdate(fileName: String) {
        val jsonString = applicationContext.assets.open(fileName).bufferedReader().use { it.readText() }
        val words = Json { ignoreUnknownKeys = true }.decodeFromString<List<WordEntry>>(jsonString)
        val wordEntry = words.random()
        val significadoFinal = wordEntry.significadoPT ?: wordEntry.significadoEN ?: "Sem definição"

        applicationContext.dataStore.edit { prefs ->
            prefs[WORD_KEY] = wordEntry.palavra
            prefs[PHONETIC_KEY] = wordEntry.pronuncia
            prefs[POS_KEY] = wordEntry.classe_gramatical
            prefs[DEFINITION_KEY] = "$significadoFinal\nEx: ${wordEntry.exemplo}"
        }
    }

    companion object {
        val WORD_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_word")
        val PHONETIC_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_phonetic")
        val POS_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_pos")
        val DEFINITION_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_definition")
    }
}

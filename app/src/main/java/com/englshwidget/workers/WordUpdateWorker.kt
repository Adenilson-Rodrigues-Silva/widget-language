package com.englshwidget.workers

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.glance.appwidget.updateAll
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
        // Recebe o idioma do inputData ou lê do DataStore
        val lang = inputData.getString("lang") ?: applicationContext.dataStore.data.first()[PreferencesManager.LANGUAGE_KEY] ?: "en"
        val fileName = if (lang == "it") "italian.json" else "english.json"

        return try {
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

            // Força a atualização de todos os widgets ativos individualmente
            val manager = androidx.glance.appwidget.GlanceAppWidgetManager(applicationContext)
            val glanceIds = manager.getGlanceIds(VocabularyWidget::class.java)
            glanceIds.forEach { id ->
                VocabularyWidget().update(applicationContext, id)
            }
            
            // Força o sistema de widgets a redesenhar
            val ids = AppWidgetManager.getInstance(applicationContext)
                .getAppWidgetIds(ComponentName(applicationContext, VocabularyWidgetReceiver::class.java))
            
            val intent = Intent(applicationContext, VocabularyWidgetReceiver::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            applicationContext.sendBroadcast(intent)
            
            Result.success()
        } catch (e: Exception) {
            Log.e("VocabularyApp", "Erro: ${e.message}")
            Result.failure()
        }
    }

    companion object {
        val WORD_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_word")
        val PHONETIC_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_phonetic")
        val POS_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_pos")
        val DEFINITION_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_definition")
    }
}

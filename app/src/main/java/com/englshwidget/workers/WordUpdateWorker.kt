package com.englshwidget.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.datastore.preferences.core.edit
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.englshwidget.R
import com.englshwidget.data.PreferencesManager
import com.englshwidget.data.dataStore
import com.englshwidget.widget.VocabularyWidget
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
                val localWords = Json { ignoreUnknownKeys = true }.decodeFromString<List<WordEntry>>(
                    applicationContext.assets.open("english.json").bufferedReader().use { it.readText() }
                )
                val targetWord = localWords.random().palavra
                val apiData = DictionaryClient.fetchWord(targetWord)

                if (apiData != null) {
                    val meaning = apiData.meanings.firstOrNull()
                    val def = meaning?.definitions?.find { !it.example.isNullOrBlank() }
                        ?: meaning?.definitions?.firstOrNull()
                    
                    val formattedContent = "DEFINITION: ${def?.definition ?: ""}${if (!def?.example.isNullOrBlank()) "\nEXAMPLE: ${def?.example?.trim()?.removeSuffix(".") + "."}" else ""}"
                    
                    applicationContext.dataStore.edit { p ->
                        p[WORD_KEY] = apiData.word + "*"
                        p[PHONETIC_KEY] = apiData.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text ?: ""
                        p[POS_KEY] = meaning?.partOfSpeech ?: ""
                        p[DEFINITION_KEY] = formattedContent
                    }
                    sendUpdateNotification(apiData.word, formattedContent)
                } else {
                    performLocalUpdate("english.json")
                }
            } else {
                performLocalUpdate("italian.json")
            }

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
        val wordEntry = words.filter { !it.palavra.isBlank() }.random()
        val significadoFinal = wordEntry.significadoPT ?: wordEntry.significadoEN ?: "Sem definição"
        val content = "$significadoFinal\nEx: ${wordEntry.exemplo ?: "Sem exemplo."}"

        applicationContext.dataStore.edit { prefs ->
            prefs[WORD_KEY] = wordEntry.palavra
            prefs[PHONETIC_KEY] = wordEntry.pronuncia ?: ""
            prefs[POS_KEY] = wordEntry.classe_gramatical ?: ""
            prefs[DEFINITION_KEY] = content
        }
        sendUpdateNotification(wordEntry.palavra, content)
    }

    private fun sendUpdateNotification(word: String, content: String) {
        val channelId = "word_update_channel"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val channel = NotificationChannel(channelId, "Atualizações de Palavras", NotificationManager.IMPORTANCE_DEFAULT)
        notificationManager.createNotificationChannel(channel)

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Nova palavra: $word 📚")
            .setContentText("O widget atualizou! Dê uma olhadinha no seu vocabulário! 🚀✨")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
        
        notificationManager.notify(1001, builder.build())
    }

    companion object {
        val WORD_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_word")
        val PHONETIC_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_phonetic")
        val POS_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_pos")
        val DEFINITION_KEY = androidx.datastore.preferences.core.stringPreferencesKey("current_definition")
    }
}

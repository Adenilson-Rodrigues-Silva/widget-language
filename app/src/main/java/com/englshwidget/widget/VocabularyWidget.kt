package com.englshwidget.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.englshwidget.R
import com.englshwidget.data.dataStore
import com.englshwidget.workers.WordUpdateWorker
import kotlinx.coroutines.flow.first

class VocabularyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = try { context.dataStore.data.first() } catch (e: Exception) { null }
        
        val word = prefs?.get(WordUpdateWorker.WORD_KEY) ?: "Configure no app"
        val phonetic = prefs?.get(WordUpdateWorker.PHONETIC_KEY) ?: ""
        val pos = prefs?.get(WordUpdateWorker.POS_KEY) ?: ""
        val def = prefs?.get(WordUpdateWorker.DEFINITION_KEY) ?: "Abra o app"

        provideContent {
            Box(modifier = GlanceModifier.fillMaxSize()) {
                Image(
                    provider = ImageProvider(R.drawable.background_postit),
                    contentDescription = null,
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )

                Column(
                    modifier = GlanceModifier.fillMaxSize().padding(16.dp)
                ) {
                    Text(text = word, style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold))
                    Text(text = phonetic, style = TextStyle(fontSize = 14.sp))
                    Text(text = "($pos)", style = TextStyle(fontSize = 12.sp))
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    
                    // Renderiza as definições e exemplos com os rótulos corretos
                    val definitionBlocks = def.split("\n\n")
                    definitionBlocks.forEach { block ->
                        Text(
                            text = block,
                            style = TextStyle(fontSize = 13.sp)
                        )
                        Spacer(modifier = GlanceModifier.height(4.dp))
                    }
                    
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    
                    Text(
                        text = "developed by A.R.S",
                        style = TextStyle(fontSize = 8.sp)
                    )
                }
            }
        }
    }
}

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
        
        val word = prefs?.get(WordUpdateWorker.WORD_KEY) ?: "Toque para abrir"
        val phonetic = prefs?.get(WordUpdateWorker.PHONETIC_KEY) ?: ""
        val pos = prefs?.get(WordUpdateWorker.POS_KEY) ?: ""
        val def = prefs?.get(WordUpdateWorker.DEFINITION_KEY) ?: "Abra o app para configurar"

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
                    Text(text = word, style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold))
                    Text(text = phonetic, style = TextStyle(fontSize = 16.sp))
                    Text(text = "($pos)", style = TextStyle(fontSize = 14.sp))
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    
                    // Lógica para separar Significado de Exemplo e aplicar negrito
                    val lines = def.split("\n")
                    Text(
                        text = lines.getOrNull(0) ?: def,
                        style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    )
                    if (lines.size > 1) {
                        Text(
                            text = lines[1],
                            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal)
                        )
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

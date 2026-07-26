package com.englshwidget.workers

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import androidx.glance.appwidget.updateAll
import com.englshwidget.widget.VocabularyWidget

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val workRequest = OneTimeWorkRequestBuilder<WordUpdateWorker>().build()
        WorkManager.getInstance(context).enqueue(workRequest)
        
        // Força a atualização do Widget imediatamente
        VocabularyWidget().updateAll(context)
    }
}

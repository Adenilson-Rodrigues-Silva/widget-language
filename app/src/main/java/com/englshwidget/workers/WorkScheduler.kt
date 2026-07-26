package com.englshwidget.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {
    private const val WORK_NAME = "UpdateVocabularyWork"

    fun scheduleWork(context: Context, frequency: String) {
        val workManager = WorkManager.getInstance(context)
        
        // Mapeamento corrigido:
        // 1=1h, 2=2h, 3=4h, 4=6h, 5=8h, 6=12h, 7=24h
        val intervalHours = when (frequency) {
            "1" -> 1L
            "2" -> 2L
            "3" -> 4L
            "4" -> 6L
            "5" -> 8L
            "6" -> 12L
            "7" -> 24L
            else -> 24L
        }

        val workRequest = PeriodicWorkRequestBuilder<WordUpdateWorker>(intervalHours, TimeUnit.HOURS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }
}

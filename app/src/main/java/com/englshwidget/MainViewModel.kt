package com.englshwidget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.englshwidget.data.PreferencesManager
import com.englshwidget.workers.WorkScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    application: Application,
    private val preferencesManager: PreferencesManager
) : AndroidViewModel(application) {

    val frequency = preferencesManager.frequencyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "1"
    )

    val language = preferencesManager.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "en"
    )

    fun updateFrequency(newFrequency: String) {
        viewModelScope.launch {
            preferencesManager.saveFrequency(newFrequency)
            WorkScheduler.scheduleWork(getApplication(), newFrequency)
        }
    }

    fun updateLanguage(newLanguage: String) {
        viewModelScope.launch {
            preferencesManager.saveLanguage(newLanguage)
        }
    }
}

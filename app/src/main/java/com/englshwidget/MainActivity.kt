package com.englshwidget

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.englshwidget.data.PreferencesManager
import com.englshwidget.ui.theme.EnglshWidgetTheme
import com.englshwidget.workers.WordUpdateWorker

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        triggerUpdate(this, "en")

        setContent {
            EnglshWidgetTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ConfigurationScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun triggerUpdate(context: android.content.Context, lang: String) {
    val data = Data.Builder().putString("lang", lang).build()
    val workRequest = OneTimeWorkRequestBuilder<WordUpdateWorker>().setInputData(data).build()
    WorkManager.getInstance(context).enqueue(workRequest)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity
    val application = context.applicationContext as android.app.Application
    
    // Launcher para pedir permissão de notificação no Android 13+
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(context, "Notificações desativadas", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    
    val viewModel: MainViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return MainViewModel(application, PreferencesManager(application)) as T
        }
    })
    
    val frequency by viewModel.frequency.collectAsState()
    val language by viewModel.language.collectAsState()
    
    var selectedFreq by remember(frequency) { mutableStateOf(frequency) }
    var selectedLang by remember(language) { mutableStateOf(language) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Frequência de Atualização", style = MaterialTheme.typography.titleMedium)
        val freqOptions = listOf(
            "1" to "1h", "2" to "2h", "3" to "4h", 
            "4" to "6h", "5" to "8h", "6" to "12h", "7" to "24h"
        )
        
        freqOptions.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RadioButton(selected = selectedFreq == value, onClick = { selectedFreq = value })
                Text(label)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Idioma do Dicionário", style = MaterialTheme.typography.titleMedium)
        Row {
            FilterChip(selected = selectedLang == "en", onClick = { selectedLang = "en" }, label = { Text("Inglês") })
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(selected = selectedLang == "it", onClick = { selectedLang = "it" }, label = { Text("Italiano") })
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { 
            viewModel.updateFrequency(selectedFreq)
            viewModel.updateLanguage(selectedLang)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                triggerUpdate(context, selectedLang)
                Toast.makeText(context, "Atualizando...", Toast.LENGTH_SHORT).show()
                activity?.finish()
            }, 500)
        }) {
            Text("Salvar Configurações")
        }
    }
}

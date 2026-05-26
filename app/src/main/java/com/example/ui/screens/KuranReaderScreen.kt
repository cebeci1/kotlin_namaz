package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.KuranSure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuranReaderScreen(
    sure: KuranSure,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(sure.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            sure.ayahs.forEach { ayah ->
                Text(text = "Ayet ${ayah.number}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(text = ayah.arabic, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(text = "Okunuşu", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(text = ayah.latinRead, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(text = "Meâl", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(text = ayah.translation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

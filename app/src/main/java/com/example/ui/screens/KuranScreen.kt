package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.KuranSure

@Composable
fun KuranScreen(
    sures: List<KuranSure>,
    onDownloadSure: (KuranSure) -> Unit,
    onSureClicked: (KuranSure) -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf<KuranSure?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(sures) { sure ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = sure.isDownloaded) { onSureClicked(sure) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = sure.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = "${sure.sizeMb} MB - ${if (sure.isDownloaded) "İndirildi" else "İndirilmeli"}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(
                            onClick = { if (!sure.isDownloaded) showConfirmDialog = sure },
                            enabled = !sure.isDownloaded
                        ) {
                            Icon(
                                imageVector = if (sure.isDownloaded) Icons.Default.Check else Icons.Default.Download,
                                contentDescription = if (sure.isDownloaded) "İndirildi" else "İndir"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = null },
            title = { Text("İndirme Onayı") },
            text = { Text("${showConfirmDialog?.name} suresi ${showConfirmDialog?.sizeMb} MB olup okumanız için telefonunuza indirilecektir. Onaylıyor musunuz?") },
            confirmButton = {
                TextButton(onClick = {
                    onDownloadSure(showConfirmDialog!!)
                    showConfirmDialog = null
                }) {
                    Text("Evet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = null }) {
                    Text("Hayır")
                }
            }
        )
    }
}

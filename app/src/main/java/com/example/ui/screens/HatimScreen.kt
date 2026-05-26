package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HatimGroup
import com.example.data.model.HatimJuzAllocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HatimScreen(
    groups: List<HatimGroup>,
    allocations: List<HatimJuzAllocation>,
    activeGroupId: String?,
    cloudSync: Boolean,
    supabaseUrl: String,
    onActiveGroupChanged: (String?) -> Unit,
    onToggleCloudSync: (Boolean) -> Unit,
    onSupabaseUrlChanged: (String) -> Unit,
    onCreateGroup: (name: String, desc: String, date: String) -> Unit,
    onClaimJuz: (groupId: String, index: Int, user: String, name: String) -> Unit,
    onReleaseJuz: (groupId: String, index: Int) -> Unit,
    onUpdateJuzProgress: (groupId: String, index: Int, progress: Int, user: String, name: String) -> Unit
) {
    var isNewGroupDialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (activeGroupId == null) "Hatim Kardeşliği" else "Hatim Detayı", 
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1E293B)
                    ) 
                },
                navigationIcon = {
                    if (activeGroupId != null) {
                        IconButton(onClick = { onActiveGroupChanged(null) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Geri Dön", tint = Color(0xFF1E293B))
                        }
                    } else {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.MenuBook, contentDescription = "Book", tint = Color(0xFF0F6841))
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { isNewGroupDialogOpen = true },
                        modifier = Modifier.testTag("create_group_action")
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "Grup Kur", tint = Color(0xFF0F6841))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // SYNC PREFERENCES CARD WITH POLISHED SLATE OUTLINE
            SyncStatusHeader(
                cloudSync = cloudSync,
                supabaseUrl = supabaseUrl,
                onToggleCloudSync = onToggleCloudSync,
                onSupabaseUrlChanged = onSupabaseUrlChanged
            )

            Spacer(Modifier.height(4.dp))

            if (activeGroupId == null) {
                // RENDER GROUP SELECTION LIST
                GroupSelectionList(
                    groups = groups,
                    onSelect = onActiveGroupChanged
                )
            } else {
                // RENDER ACTIVE GROUP JUZ INTERACTIVE GRID
                val activeGroup = groups.find { it.groupId == activeGroupId }
                if (activeGroup != null) {
                    GroupJuzDashboard(
                        group = activeGroup,
                        allocations = allocations,
                        onClaim = { id, idx -> onClaimJuz(id, idx, "cebeci_user", "Zafer Cebeci") },
                        onRelease = onReleaseJuz,
                        onUpdateProgress = { id, idx, prog -> onUpdateJuzProgress(id, idx, prog, "cebeci_user", "Zafer Cebeci") }
                    )
                }
            }
        }

        // Custom Cohort Creator Dialog
        if (isNewGroupDialogOpen) {
            CreateGroupDialog(
                onDismiss = { isNewGroupDialogOpen = false },
                onCreate = { name, desc, targetDate ->
                    onCreateGroup(name, desc, targetDate)
                    isNewGroupDialogOpen = false
                }
            )
        }
    }
}

@Composable
fun SyncStatusHeader(
    cloudSync: Boolean,
    supabaseUrl: String,
    onToggleCloudSync: (Boolean) -> Unit,
    onSupabaseUrlChanged: (String) -> Unit
) {
    var isConfigOpen by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (cloudSync) Color(0xFFE6F4EA) else Color(0xFFF1F5F9)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (cloudSync) Icons.Default.CloudQueue else Icons.Default.Save,
                            contentDescription = "Sync",
                            tint = if (cloudSync) Color(0xFF0F6841) else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (cloudSync) "Bulut Senkronizasyonu Aktif" else "Çevrimdışı / Yerel Isar Veritabanı",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = if (cloudSync) "Supabase ile senkronize ediliyor." else "Veriler cihazınızda barınır.",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                
                Switch(
                    checked = cloudSync,
                    onCheckedChange = onToggleCloudSync,
                    modifier = Modifier.testTag("sync_switch")
                )
            }

            if (cloudSync) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sunucu: $supabaseUrl",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF0F6841),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    TextButton(
                        onClick = { isConfigOpen = true },
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Yapılandır", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F6841))
                    }
                }
            }
        }
    }

    if (isConfigOpen) {
        var tempUrl by remember { mutableStateOf(supabaseUrl) }
        AlertDialog(
            onDismissRequest = { isConfigOpen = false },
            title = { Text("Bulut Bağlantı URL'i", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempUrl,
                    onValueChange = { tempUrl = it },
                    label = { Text("Supabase / REST Endpoint") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSupabaseUrlChanged(tempUrl)
                    isConfigOpen = false
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { isConfigOpen = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
fun GroupSelectionList(
    groups: List<HatimGroup>,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Aktif Hatim Kampanyaları 🌙",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(groups) { gp ->
                Card(
                     modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(gp.groupId) }
                        .testTag("group_card_${gp.groupId}")
                        .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = gp.groupName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F6841)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE6F4EA))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "Cüz: %${gp.progressPercent}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F6841)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        
                        Text(
                            text = gp.description,
                            fontSize = 13.sp,
                            color = Color(0xFF64748B),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = gp.progressPercent / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color(0xFF10B981),
                            trackColor = Color(0xFFF1F5F9)
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hedef Tarih: ${gp.targetDateIso}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Grup: ${gp.activeMemberCount} Hafız",
                                fontSize = 11.sp,
                                color = Color(0xFF0F6841),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupJuzDashboard(
    group: HatimGroup,
    allocations: List<HatimJuzAllocation>,
    onClaim: (groupId: String, index: Int) -> Unit,
    onRelease: (groupId: String, index: Int) -> Unit,
    onUpdateProgress: (groupId: String, idx: Int, progress: Int) -> Unit
) {
    var selectedAllocationForEdit by remember { mutableStateOf<HatimJuzAllocation?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // Broad group detail HUD styled with emerald-forest gradient
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F6841), // emerald-700
                                Color(0xFF07482B)  // dark forest green
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = group.groupName,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = group.description,
                        color = Color(0xFFE6F4EA).copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Genel İlerleme: %${group.progressPercent}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            "Hedef: ${group.targetDateIso}",
                            color = Color(0xFFDFB45E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = group.progressPercent / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Color(0xFF10B981),
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        
        Text(
            text = "30 Cüz Takip Çizergesi 📖",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(allocations) { alloc ->
                val isMyJuz = alloc.claimedByUserId == "cebeci_user"
                val isUnclaimed = alloc.claimedByUserId == null
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable { selectedAllocationForEdit = alloc }
                        .testTag("juz_card_${alloc.juzIndex}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            alloc.isCompleted -> MaterialTheme.colorScheme.primaryContainer
                            isMyJuz -> MaterialTheme.colorScheme.secondaryContainer
                            isUnclaimed -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        }
                    ),
                    border = if (isMyJuz) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${alloc.juzIndex}. CÜZ",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            text = when {
                                alloc.isCompleted -> "Tamamlandı"
                                isMyJuz -> "Ben Okuyorum (%${alloc.progress})"
                                isUnclaimed -> "BOŞTA"
                                else -> alloc.claimedByUserName ?: "Dolu"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                alloc.isCompleted -> MaterialTheme.colorScheme.onPrimaryContainer
                                isMyJuz -> MaterialTheme.colorScheme.onSecondaryContainer
                                isUnclaimed -> MaterialTheme.colorScheme.primary
                                else -> Color.DarkGray
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!isUnclaimed) {
                            LinearProgressIndicator(
                                progress = alloc.progress / 100f,
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("AL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail and Claim Overlay sheet Dialog
    selectedAllocationForEdit?.let { currentAlloc ->
        val isMine = currentAlloc.claimedByUserId == "cebeci_user"
        val isFree = currentAlloc.claimedByUserId == null
        
        AlertDialog(
            onDismissRequest = { selectedAllocationForEdit = null },
            title = {
                Text(
                    text = "${currentAlloc.juzIndex}. Cüz Yönetimi",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isMine) {
                        Text("Mevcut Okuma İlerlemeniz: %${currentAlloc.progress}", fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(25, 50, 75, 100).forEach { p ->
                                Button(
                                    onClick = {
                                        onUpdateProgress(currentAlloc.groupId, currentAlloc.juzIndex, p)
                                        selectedAllocationForEdit = null
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (currentAlloc.progress == p) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("%$p", fontSize = 12.sp)
                                }
                            }
                        }
                    } else if (isFree) {
                        Text("Bu cüz şu anda boşta. Kendi adınıza okumak üzere almak ister misiniz?")
                    } else {
                        Text("Bu cüz ${currentAlloc.claimedByUserName} isimli kardeşimiz tarafından alınmış.")
                        Text("Okuma İlerlemesi: %${currentAlloc.progress}")
                    }
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (isMine) {
                        TextButton(
                            onClick = {
                                onRelease(currentAlloc.groupId, currentAlloc.juzIndex)
                                selectedAllocationForEdit = null
                            },
                        ) {
                            Text("Bırak / Vazgeç", color = Color.Red)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (isFree) {
                                onClaim(currentAlloc.groupId, currentAlloc.juzIndex)
                            }
                            selectedAllocationForEdit = null
                        },
                        enabled = isMine || isFree
                    ) {
                        Text(if (isMine) "Kapat" else "Uzerime Al")
                    }
                }
            }
        )
    }
}

@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, desc: String, targetDate: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("25-06-2026") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Hatim Grubu Kur 🕌", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Grup Adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Kısa Açıklama") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("Hedef Bitiş Tarihi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, desc, targetDate) },
                enabled = name.isNotBlank() && desc.isNotBlank()
            ) {
                Text("Grup Oluştur")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

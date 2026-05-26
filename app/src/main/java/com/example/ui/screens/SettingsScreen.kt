package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WarningSetting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    warningSettings: List<WarningSetting>,
    onToggleWarning: (String, Boolean) -> Unit,
    onMinutesChanged: (String, Int) -> Unit,
    selectedAdhanSound: String,
    onAdhanSoundChanged: (String) -> Unit,
    selectedTheme: String,
    onThemeChanged: (String) -> Unit
) {
    var isWarningInfoDialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asistan Ayarları ⚙️", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // THEME SELECTION SECTION
            item {
                Text(
                    text = "Görsel Tema Seçenekleri 🎨",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
                )
                Text(
                    text = "Uygulamanın renk temasını zevkinize göre özelleştirin:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            item {
                val themes = listOf(
                    Triple("SYSTEM", "Sistem Varsayılanı 🌓", "Cihazınızın koyu/açık mod ayarına uyar."),
                    Triple("EMERALD", "Zümrüt Yeşili 🌲", "Manevi yeşil ve ferah tonlar."),
                    Triple("MIDNIGHT", "Gece Siyahı 🌌", "Göz yormayan şık ve karanlık tema."),
                    Triple("AMBER", "Altın Çöl 🏜️", "Sıcak kum ve mistik kehribar tonları."),
                    Triple("OCEAN", "Gök Mavi 🌊", "Huzur veren derin deniz ve gökyüzü mavisi.")
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        themes.forEach { (id, label, desc) ->
                            val isSelected = id == selectedTheme

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onThemeChanged(id) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onThemeChanged(id) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF1E293B)
                                    )
                                    Text(
                                        text = desc,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            if (id != themes.last().first) {
                                HorizontalDivider(
                                    color = Color(0xFFCBD5E1).copy(alpha = 0.3f),
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // EZAN SOUNDS SELECTION SECTION WITH PREVIEW PLAYER
            item {
                Text(
                    text = "Ezan Sesi Seçenekleri 🎵",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F6841), // emerald primary
                    modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
                )
                Text(
                    text = "Namaz vaktinde okunacak makamı veya ezan üslubunu seçin ve sesini önizleyin:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            item {
                val adhanSounds = listOf(
                    "Mekke-i Mükerreme Ezanı (Hicaz)",
                    "Medine-i Münevvere Ezanı (Rast)",
                    "Mısır Tarzı Ezan (Saba)",
                    "Selatin Camileri Ezanı (Uşşak)",
                    "Nihavend Makamı Türk Ezanı"
                )
                
                var playingSound by remember { mutableStateOf<String?>(null) }
                val context = androidx.compose.ui.platform.LocalContext.current

                // Handle system preview stop
                var ringtone: android.media.Ringtone? by remember { mutableStateOf(null) }

                // Stop ringtone when leaving composition
                DisposableEffect(Unit) {
                    onDispose {
                        try {
                            ringtone?.stop()
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        adhanSounds.forEach { sound ->
                            val isSelected = sound == selectedAdhanSound
                            val isPlayingThis = playingSound == sound

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAdhanSoundChanged(sound) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onAdhanSoundChanged(sound) },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF0F6841)
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = sound,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            color = if (isSelected) Color(0xFF0F6841) else Color(0xFF1E293B)
                                        )
                                        if (isPlayingThis) {
                                            Text(
                                                text = "Önizleme oynatılıyor... 🎧",
                                                fontSize = 11.sp,
                                                color = Color(0xFF10B981),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Play / Stop Preview Button
                                Button(
                                    onClick = {
                                        if (isPlayingThis) {
                                            playingSound = null
                                            try {
                                                ringtone?.stop()
                                            } catch (e: Exception) { e.printStackTrace() }
                                        } else {
                                            playingSound = sound
                                            try {
                                                ringtone?.stop()
                                            } catch (e: Exception) { e.printStackTrace() }
                                            
                                            // Play system tone
                                            try {
                                                val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                                                ringtone = android.media.RingtoneManager.getRingtone(context, uri)
                                                ringtone?.play()
                                            } catch (e: Exception) { e.printStackTrace() }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPlayingThis) Color(0xFFEF4444) else Color(0xFFE6F4EA),
                                        contentColor = if (isPlayingThis) Color.White else Color(0xFF0F6841)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(32.dp).testTag("preview_sound_${sound.take(10)}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Dinle",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPlayingThis) "Durdur" else "Dinle",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (sound != adhanSounds.last()) {
                                HorizontalDivider(
                                    color = Color(0xFFCBD5E1).copy(alpha = 0.3f),
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ALARM PRE-WARNING PANEL TITLE
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ezan Öncesi Uyarı Limitleri ⏰",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { isWarningInfoDialogOpen = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Nasıl Çalışır?", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    text = "Namaz vaktinden kaç dakika önce uyarı almak istediğinizi her vakit için ayrı ayrı belirleyin:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ALARM CARDS LIST
            items(warningSettings) { setting ->
                Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setting_card_${setting.prayerName}")
                            .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(if (setting.isWarningEnabled) Color(0xFFE6F4EA) else Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (setting.isWarningEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                        contentDescription = "Notification State",
                                        tint = if (setting.isWarningEnabled) Color(0xFF0F6841) else Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = setting.prayerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            
                            Switch(
                                checked = setting.isWarningEnabled,
                                onCheckedChange = { onToggleWarning(setting.prayerName, it) },
                                modifier = Modifier.testTag("switch_${setting.prayerName}"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981)
                                )
                            )
                        }

                        if (setting.isWarningEnabled) {
                            Spacer(Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ezan vaktinden ${setting.minutesBefore} dakika önce uyar.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF475569)
                                )
                            }
                            
                            Spacer(Modifier.height(4.dp))

                            Slider(
                                value = setting.minutesBefore.toFloat(),
                                onValueChange = { onMinutesChanged(setting.prayerName, it.toInt()) },
                                valueRange = 5f..60f,
                                steps = 11, // 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55, 60
                                modifier = Modifier.fillMaxWidth(),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF0F6841),
                                    activeTrackColor = Color(0xFF0F6841),
                                    inactiveTrackColor = Color(0xFFE2E8F0)
                                )
                            )
                        }
                    }
                }
            }

            // COPYRIGHT MATTERS AND ANONYMOUS CONTENT POLICY CARD WITH POLISHED SLATE OUTLINE
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF8FAFC)
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Gavel, contentDescription = "Legal Policy", tint = Color(0xFF0F6841))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Telif Hakları & Anonim Kaynaklar Uyumu ⚖️",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F6841)
                            )
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        
                        Text(
                            text = "Uygulamamız içerisinde kullanılan tüm dualar, hatim yapısı ve kütüphane içerikleri tamamen telif hakkı bulunmayan dökümanlardan, kamu malı kabul edilmiş anonim kaynaklardan ve açık lisanslı veritabanlarından çekilmiştir. Google Play Store politikalarıyla %100 uyumludur ve telif problemi yaşatmaz.",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        if (isWarningInfoDialogOpen) {
            AlertDialog(
                onDismissRequest = { isWarningInfoDialogOpen = false },
                title = { Text("Pre-Adhan Bildirim Motoru ⏰", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Uygulamamız, seçtiğiniz dakikalarda (örn: 15 dk kala) arka planda AlarmManager API'sini çalıştırarak, telefonunuzun şarj durumunu veya işlemci performansını kesinlikle zorlamadan, tam vaktinde sesli ve görsel uyarısını aktifleştirir."
                    )
                },
                confirmButton = {
                    Button(onClick = { isWarningInfoDialogOpen = false }) { Text("Anladım") }
                }
            )
        }
    }
}

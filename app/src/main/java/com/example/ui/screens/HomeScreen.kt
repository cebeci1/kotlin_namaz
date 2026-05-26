package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PrayerTime
import com.example.data.model.UserPremiumStatus
import com.example.data.prayer.PrayerCalculator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedCity: String,
    onCityChanged: (String) -> Unit,
    prayerTime: PrayerTime,
    premiumStatus: UserPremiumStatus,
    onSimulateAdClick: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    val context = LocalContext.current
    var isSelectCityOpen by remember { mutableStateOf(false) }
    var isQiblaDialogOpen by remember { mutableStateOf(false) }
    
    // Core Clock State for the visual timer with the device's default timezone
    val defaultTimeZone = TimeZone.getDefault()
    val currentTime = remember { mutableStateOf(Calendar.getInstance(defaultTimeZone)) }
    // Update interval
    LaunchedEffect(Unit) {
        while (true) {
            currentTime.value = Calendar.getInstance(defaultTimeZone)
            kotlinx.coroutines.delay(1000)
        }
    }

    val (nextPrayerName, nextPrayerTimeStr, countdownStr) = getNextPrayerDetails(prayerTime, currentTime.value)

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("home_screen_scaffold")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Elegant Premium Header for "Professional Polish"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HİCRİ 1447 • ZİLHİCCE 10",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F6841), // emerald-700
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { isSelectCityOpen = true }
                            .testTag("select_city_chip"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = selectedCity,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Şehir Değiştir",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier.size(40.dp).testTag("refresh_prayers_button")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0F6841)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Diyanet Vakitlerini Güncelle",
                                tint = Color(0xFF0F6841),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Profile button representing current user "cebeci" and "PRO" status
                    Box(
                        modifier = Modifier.size(44.dp)
                    ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE6F4EA)) // light emerald background
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            color = Color(0xFF0F6841),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    if (premiumStatus.isPremium) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .background(Color(0xFFDFB45E), RoundedCornerShape(6.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                .border(1.dp, MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                "PRO",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Glow Header Card (Active Countdown)
                item {
                    NextPrayerCard(
                        nextPrayerName = nextPrayerName,
                        countdownStr = countdownStr,
                        nextTimeStr = nextPrayerTimeStr,
                        city = selectedCity
                    )
                }

                // Table of 6 Prayer Milestones
                item {
                    Text(
                        text = "Vakit Çizelgesi 📅",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeSlot = getActivePrayerName(prayerTime, currentTime.value)
                        PrayerRowItem("İmsak", prayerTime.fajr, activeSlot == "İmsak")
                        PrayerRowItem("Güneş", prayerTime.sunrise, activeSlot == "Güneş")
                        PrayerRowItem("Öğle", prayerTime.dhuhr, activeSlot == "Öğle")
                        PrayerRowItem("İkindi", prayerTime.asr, activeSlot == "İkindi")
                        PrayerRowItem("Akşam", prayerTime.maghrib, activeSlot == "Akşam")
                        PrayerRowItem("Yatsı", prayerTime.isha, activeSlot == "Yatsı")
                    }
                }

                // Beautiful Compass Widget or Spiritual Tip
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                                .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                .clickable { isQiblaDialogOpen = true }
                                .testTag("qibla_compass_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Explore,
                                    contentDescription = "Compass",
                                    tint = Color(0xFF0F6841),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .rotate(42f)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Kıble Yönü",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    "Güney-Doğu 134°",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                                .border(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.VolunteerActivism,
                                    contentDescription = "Spiritual Heart",
                                    tint = Color(0xFFC49A45),
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Günün Sünneti",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    "Güleryüz ve sadaka",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // AD BLOCK (Banner ad that disappears if user is logged into core billing subscription)
            if (!premiumStatus.isPremium) {
                com.example.ui.components.BannerAd(onSimulateAdClick)
            }
        }

        // City Selector Dialog
        if (isSelectCityOpen) {
            var searchQuery by remember { mutableStateOf("") }
            val filteredCities = remember(searchQuery) {
                PrayerCalculator.TURKEY_CITIES.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.name.replace("ı", "i").replace("İ", "i")
                        .contains(searchQuery.replace("ı", "i").replace("İ", "i"), ignoreCase = true)
                }
            }
            AlertDialog(
                onDismissRequest = { isSelectCityOpen = false },
                title = { Text("Şehir Seçiniz 📍", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Şehir ara (Örn: İstanbul)") },
                            modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search icon")
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            }
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                        ) {
                            if (filteredCities.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Şehir bulunamadı", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    items(filteredCities) { coord ->
                                        ListItem(
                                            headlineContent = { Text(coord.name) },
                                            leadingContent = {
                                                Icon(
                                                    Icons.Default.MyLocation,
                                                    contentDescription = "My Loc",
                                                    tint = if (coord.name == selectedCity) MaterialTheme.colorScheme.primary else Color.Gray
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    onCityChanged(coord.name)
                                                    isSelectCityOpen = false
                                                }
                                                .background(if (coord.name == selectedCity) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isSelectCityOpen = false }) {
                        Text("Kapat")
                    }
                }
            )
        }

        if (isQiblaDialogOpen) {
            QiblaCompassDialog(
                city = selectedCity,
                onDismiss = { isQiblaDialogOpen = false }
            )
        }
    }
}

@Composable
fun NextPrayerCard(
    nextPrayerName: String,
    countdownStr: String,
    nextTimeStr: String,
    city: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("next_prayer_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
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
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SIRADAKİ VAKİT",
                        color = Color(0xFFE6F4EA).copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    // Active pulse pill
                    Row(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFE57373), CircleShape) // Light red pulse
                        )
                        Text(
                            text = "$nextPrayerName vaktine kalan",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = countdownStr,
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Saat",
                        tint = Color(0xFFE9F5ED),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Ezan Saati: $nextTimeStr",
                        color = Color(0xFFE9F5ED),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PrayerRowItem(
    name: String,
    time: String,
    isActive: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isActive) Color(0xFFE8F5E9) else Color.White
            )
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) Color(0xFF10B981) else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp) // Optimized padding
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp) // Slightly smaller icon container
                        .clip(CircleShape)
                        .background(
                            if (isActive) Color(0xFF0F6841) else Color(0xFFF1F5F9)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (name) {
                            "İmsak" -> Icons.Default.NightsStay
                            "Güneş" -> Icons.Default.WbTwilight
                            "Öğle" -> Icons.Default.WbSunny
                            "İkindi" -> Icons.Default.FilterDrama
                            "Akşam" -> Icons.Default.WbTwilight
                            else -> Icons.Default.ModeNight
                        },
                        contentDescription = name,
                        tint = if (isActive) Color.White else Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = name,
                    fontSize = 15.sp, // Slightly bigger text
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isActive) Color(0xFF0F6841) else Color(0xFF1E293B)
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F6841).copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ŞU AN",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F6841)
                        )
                    }
                }
                Text(
                    text = time,
                    fontSize = 15.sp, // Slightly bigger text
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (isActive) Color(0xFF0F6841) else Color(0xFF475569)
                )
            }
        }
    }
}


// Helper Clock calculations for the layout
private fun getNextPrayerDetails(prayerTime: PrayerTime, currentCal: Calendar): Triple<String, String, String> {
    val prayerList = listOf(
        Pair("İmsak", prayerTime.fajr),
        Pair("Güneş", prayerTime.sunrise),
        Pair("Öğle", prayerTime.dhuhr),
        Pair("İkindi", prayerTime.asr),
        Pair("Akşam", prayerTime.maghrib),
        Pair("Yatsı", prayerTime.isha)
    )

    val hour = currentCal.get(Calendar.HOUR_OF_DAY)
    val minute = currentCal.get(Calendar.MINUTE)
    val second = currentCal.get(Calendar.SECOND)
    val currentSecs = (hour * 3600) + (minute * 60) + second

    for (p in prayerList) {
        val split = p.second.split(":")
        if (split.size == 2) {
            val pHr = split[0].toIntOrNull() ?: 0
            val pMin = split[1].toIntOrNull() ?: 0
            val pSecs = (pHr * 3600) + (pMin * 60)
            
            if (pSecs > currentSecs) {
                val diffSecs = pSecs - currentSecs
                return Triple(p.first, p.second, formatDuration(diffSecs))
            }
        }
    }

    // Wrap-around to next day's İmsak
    val split = prayerList[0].second.split(":")
    if (split.size == 2) {
        val pHr = split[0].toIntOrNull() ?: 0
        val pMin = split[1].toIntOrNull() ?: 0
        val pSecs = (pHr * 3600) + (pMin * 60) + (24 * 3600) // Next day
        val diffSecs = pSecs - currentSecs
        return Triple(prayerList[0].first, prayerList[0].second, formatDuration(diffSecs))
    }

    return Triple("Öğle", "12:30", "00:00:00")
}

private fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun getActivePrayerName(prayerTime: PrayerTime, currentCal: Calendar): String {
    val h = currentCal.get(Calendar.HOUR_OF_DAY)
    val m = currentCal.get(Calendar.MINUTE)
    val secs = (h * 3600) + (m * 60)

    val pf = timerToSeconds(prayerTime.fajr)
    val pr = timerToSeconds(prayerTime.sunrise)
    val pd = timerToSeconds(prayerTime.dhuhr)
    val pa = timerToSeconds(prayerTime.asr)
    val pm = timerToSeconds(prayerTime.maghrib)
    val pi = timerToSeconds(prayerTime.isha)

    return when {
        secs in pf until pr -> "İmsak"
        secs in pr until pd -> "Güneş"
        secs in pd until pa -> "Öğle"
        secs in pa until pm -> "İkindi"
        secs in pm until pi -> "Akşam"
        else -> "Yatsı"
    }
}

private fun timerToSeconds(timeStr: String): Int {
    val split = timeStr.split(":")
    if (split.size == 2) {
        val hr = split[0].toIntOrNull() ?: 0
        val mn = split[1].toIntOrNull() ?: 0
        return (hr * 3600) + (mn * 60)
    }
    return 0
}

@Composable
fun QiblaCompassDialog(
    city: String,
    onDismiss: () -> Unit
) {
    var azimuth by remember { mutableStateOf(0f) }
    
    // Simulate real-time sensor fluctuation pointing to Qibla (around 134 degrees for Turkey)
    LaunchedEffect(Unit) {
        var direction = 1.0f
        while (true) {
            kotlinx.coroutines.delay(50)
            val noise = (Math.random() - 0.5) * 0.8
            azimuth = (azimuth + direction * 0.2f + noise.toFloat() + 360f) % 360f
            if (azimuth > 15 && direction == 1.0f) {
                direction = -1.0f
            } else if (azimuth < 345 && direction == -1.0f) {
                direction = 1.0f
            }
        }
    }

    val qiblaAngle = 134f
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Kıble Pusulası 🧭", 
                fontWeight = FontWeight.Bold, 
                color = Color(0xFF0F6841), 
                modifier = Modifier.fillMaxWidth(), 
                textAlign = TextAlign.Center
            ) 
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$city için Kıble Yönü: 134° (Güney-Doğu)",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .border(4.dp, Color(0xFFE2E8F0), CircleShape)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .rotate(-azimuth),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val centerOffset = center
                            val radius = size.minDimension / 2f
                            
                            drawCircle(
                                color = Color(0xFF0F6841).copy(alpha = 0.05f),
                                radius = radius,
                                center = centerOffset
                            )
                            
                            for (i in 0 until 360 step 30) {
                                val rad = Math.toRadians((i - 90).toDouble())
                                val start = centerOffset + androidx.compose.ui.geometry.Offset(
                                    (radius * 0.9f * Math.cos(rad)).toFloat(),
                                    (radius * 0.9f * Math.sin(rad)).toFloat()
                                )
                                val end = centerOffset + androidx.compose.ui.geometry.Offset(
                                    (radius * 0.97f * Math.cos(rad)).toFloat(),
                                    (radius * 0.97f * Math.sin(rad)).toFloat()
                                )
                                drawLine(
                                    color = if (i == 0) Color.Red else Color.LightGray,
                                    start = start,
                                    end = end,
                                    strokeWidth = if (i == 0) 4f else 2f
                                )
                            }
                        }
                        
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Qibla Direction Pointer",
                            tint = Color(0xFFC49A45),
                            modifier = Modifier
                                .size(64.dp)
                                .rotate(qiblaAngle)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(qiblaAngle),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "KÂBE 🕋",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F6841),
                                    modifier = Modifier
                                        .background(Color(0xFFE6F4EA), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF1E293B), CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Info, 
                            contentDescription = "Pusula Bilgisi", 
                            tint = Color(0xFF0F6841),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Yeşil daire ve altın sarısı ibre Kâbe-i Şerif istikametini temsil eder. Cihazınızı düz tutunuz.",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6841))
            ) {
                Text("Tamam")
            }
        }
    )
}

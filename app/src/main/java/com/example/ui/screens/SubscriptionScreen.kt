package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserPremiumStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    premiumStatus: UserPremiumStatus,
    onPurchase: (String) -> Unit,
    onCancel: () -> Unit
) {
    var selectedTier by remember { mutableStateOf("Monthly") }
    var isPurchasingSimulating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Premium Abonelik 💎", fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (premiumStatus.isPremium) {
                // PREMIUM ACTIVE DASHBOARD WITH AMAZING GRADIENT
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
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
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = "Active", tint = Color(0xFFDFB45E), modifier = Modifier.size(36.dp))
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            Text("Süper Huzur Üyesisiniz!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Abonelik Tipi: ${when(premiumStatus.tierType) {
                                    "Weekly" -> "Haftalık Paket"
                                    "Monthly" -> "Aylık Paket"
                                    else -> "Yıllık Paket"
                                }}", 
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDFB45E)
                            )
                            Text(
                                text = "Reklamlar tamamen kaldırıldı ve bulut yedekleme sınırsız olarak aktif edildi.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE6F4EA),
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Spacer(Modifier.height(24.dp))
                            
                            OutlinedButton(
                                onClick = onCancel,
                                modifier = Modifier.testTag("cancel_sub_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                            ) {
                                Text("Aboneliği Sonlandır (Mock)")
                            }
                        }
                    }
                }
            } else {
                // PURCHASE SELECTION HUD
                Text(
                    text = "Huzur Premium Özellikleri 👑",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F6841)
                )
                Text(
                    text = "Abonelik ile namaz asistanınızı daha kapsamlı kılın",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 20.dp, top = 4.dp)
                )

                // Premium benefits checklist with clean styling
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumBenefitItem("Google Admob Reklamlarını Tamamen Engeller 🚫")
                    PremiumBenefitItem("5 Vakit İçin Özel Gelişmiş Ezan Uyarı Sesleri 🎵")
                    PremiumBenefitItem("Otomatik Bulut Yedekleme & Sınırsız Hatim Grubu ☁️")
                    PremiumBenefitItem("Cihazınızı Hiç Yormayan Ultra-Hafif Kod Altyapısı ⚡")
                }

                Spacer(Modifier.height(28.dp))

                // Subscription Packages selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierCard("Haftalık", "29 TL", "Weekly", selectedTier == "Weekly", Modifier.weight(1f)) { selectedTier = "Weekly" }
                    TierCard("Aylık", "69 TL", "Monthly", selectedTier == "Monthly", Modifier.weight(1f)) { selectedTier = "Monthly" }
                    TierCard("Yıllık", "369 TL", "Annual", selectedTier == "Annual", Modifier.weight(1f)) { selectedTier = "Annual" }
                }

                Spacer(Modifier.height(30.dp))

                Button(
                    onClick = {
                        isPurchasingSimulating = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("purchase_premium_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F6841)
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Buy", tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Güvenli Ödeme Yap (%${if(selectedTier=="Annual") "50 indirimli" else "PlayStore"})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Mock Payment Flow Overlay Dialog
        if (isPurchasingSimulating) {
            AlertDialog(
                onDismissRequest = { isPurchasingSimulating = false },
                title = { Text("Google Play Billing Simülatörü 💳", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Google Play Hizmetleri aracılığıyla güvenli abonelik işlemi taklit ediliyor...")
                        Spacer(Modifier.height(12.dp))
                        Text("Tutar: ${when(selectedTier){ "Weekly" -> "29,00 TL" "Monthly" -> "69,00 TL" else -> "369,00 TL" }}", fontWeight = FontWeight.Bold)
                        Text("Hesap: cebeci.zafer@gmail.com", style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        onPurchase(selectedTier)
                        isPurchasingSimulating = false
                    }) {
                        Text("Ödemeyi Onayla (Success)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isPurchasingSimulating = false }) {
                        Text("İptal Et")
                    }
                }
            )
        }
    }
}

@Composable
fun PremiumBenefitItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = "Benefit tick", tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = text, fontSize = 13.sp, color = Color(0xFF1E293B), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TierCard(
    title: String,
    price: String,
    key: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF0F6841) else Color(0xFFCBD5E1).copy(alpha = 0.5f),
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE6F4EA) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (isSelected) Color(0xFF0F6841) else Color(0xFF1E293B))
            Spacer(Modifier.height(4.dp))
            Text(price, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF0F6841))
            Spacer(Modifier.height(4.dp))
            if (key == "Annual") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFDFB45E))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Kazançlı", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Text("Standart", fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

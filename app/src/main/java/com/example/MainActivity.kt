package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.KuranSure
import com.example.data.notification.PrayerNotificationHelper
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

enum class AppTab {
    PRAYER, HATIM, KURAN, LIBRARY, PREMIUM, SETTINGS
}

class MainActivity : ComponentActivity() {
    
    // Simple constructor injection-like ViewModel delegation
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge compliance
        enableEdgeToEdge()
        
        // Setup pre-alarm notification channel
        PrayerNotificationHelper.createNotificationChannel(applicationContext)

        setContent {
            val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
            MyApplicationTheme(themeName = selectedTheme) {
                var currentTab by remember { mutableStateOf(AppTab.PRAYER) }
                var currentSurahToRead by remember { mutableStateOf<KuranSure?>(null) }
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val context = LocalContext.current

                // Collect ViewModel States
                val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
                val selectedAdhanSound by viewModel.selectedAdhanSound.collectAsStateWithLifecycle()
                val cloudSync by viewModel.cloudSync.collectAsStateWithLifecycle()
                val supabaseUrl by viewModel.supabaseUrl.collectAsStateWithLifecycle()
                val premiumStatus by viewModel.premiumStatus.collectAsStateWithLifecycle()
                val warningSettings by viewModel.warningSettings.collectAsStateWithLifecycle()
                val hatimGroups by viewModel.hatimGroups.collectAsStateWithLifecycle()
                val activeGroupId by viewModel.activeGroupId.collectAsStateWithLifecycle()
                val allocations by viewModel.activeGroupAllocations.collectAsStateWithLifecycle()
                val prayerTimeState by viewModel.currentPrayerTime.collectAsStateWithLifecycle()
                val isRefreshingPrayers by viewModel.isRefreshingPrayers.collectAsStateWithLifecycle()
                val booksRef by viewModel.allBooks.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("app_root_scaffold"),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = NavigationBarDefaults.Elevation
                        ) {
                            NavigationBarItem(
                                selected = currentTab == AppTab.PRAYER,
                                onClick = { currentTab = AppTab.PRAYER },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.PRAYER) Icons.Filled.Mosque else Icons.Outlined.Mosque,
                                        contentDescription = "Vakitler"
                                    )
                                },
                                label = { Text("Namaz", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_prayer")
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.HATIM,
                                onClick = { currentTab = AppTab.HATIM },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.HATIM) Icons.Filled.AutoStories else Icons.Outlined.AutoStories,
                                        contentDescription = "Hatim"
                                    )
                                },
                                label = { Text("Hatim", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_hatim")
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.KURAN,
                                onClick = { currentTab = AppTab.KURAN },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.KURAN) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                        contentDescription = "Kuran"
                                    )
                                },
                                label = { Text("Kuran", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_kuran")
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.LIBRARY,
                                onClick = { currentTab = AppTab.LIBRARY },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.LIBRARY) Icons.Filled.LocalLibrary else Icons.Outlined.LocalLibrary,
                                        contentDescription = "Kütüphane"
                                    )
                                },
                                label = { Text("Kütüphane", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_library")
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.PREMIUM,
                                onClick = { currentTab = AppTab.PREMIUM },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.PREMIUM) Icons.Filled.WorkspacePremium else Icons.Outlined.WorkspacePremium,
                                        contentDescription = "Premium"
                                    )
                                },
                                label = { Text("Premium", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_premium")
                            )

                            NavigationBarItem(
                                selected = currentTab == AppTab.SETTINGS,
                                onClick = { currentTab = AppTab.SETTINGS },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                        contentDescription = "Ayarlar"
                                    )
                                },
                                label = { Text("Ayarlar", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("tab_settings")
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            when (currentTab) {
                                AppTab.PRAYER -> {
                                    if (prayerTimeState != null) {
                                        HomeScreen(
                                            selectedCity = selectedCity,
                                            onCityChanged = { city ->
                                                viewModel.setCity(city)
                                                Toast.makeText(context, "$city seçildi. Vakitler güncelleniyor.", Toast.LENGTH_SHORT).show()
                                            },
                                            prayerTime = prayerTimeState!!,
                                            premiumStatus = premiumStatus,
                                            onSimulateAdClick = {
                                                currentTab = AppTab.PREMIUM
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Reklam kaldırımı için premium pakete geçebilirsiniz!")
                                                }
                                            },
                                            isRefreshing = isRefreshingPrayers,
                                            onRefresh = {
                                                viewModel.loadPrayersForCurrentState(forceRefresh = true)
                                                Toast.makeText(context, "Diyanet Namaz Vakitleri güncelleniyor...", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator()
                                        }
                                    }
                                }

                                AppTab.HATIM -> {
                                    HatimScreen(
                                        groups = hatimGroups,
                                        allocations = allocations,
                                        activeGroupId = activeGroupId,
                                        cloudSync = cloudSync,
                                        supabaseUrl = supabaseUrl,
                                        onActiveGroupChanged = { viewModel.setActiveGroup(it) },
                                        onToggleCloudSync = { enabled ->
                                            viewModel.toggleCloudSync(enabled)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (enabled) "Supabase bulut yedekleme aktifleşti!"
                                                    else "Isar yerel veritabanı moduna geçiş yapıldı."
                                                )
                                            }
                                        },
                                        onSupabaseUrlChanged = { url ->
                                            viewModel.updateSupabaseUrl(url)
                                            scope.launch { snackbarHostState.showSnackbar("Bulut sunucu URL'i güncellendi!") }
                                        },
                                        onCreateGroup = { name, desc, date ->
                                            viewModel.createGroup(name, desc, date)
                                            scope.launch { snackbarHostState.showSnackbar("Aylık Hatim Grubu başarıyla kuruldu!") }
                                        },
                                        onClaimJuz = { id, idx, uId, uName ->
                                            viewModel.claimJuz(id, idx, uId, uName)
                                            scope.launch { snackbarHostState.showSnackbar("$idx. Cüz üzerinize alındı. Dualarla okuyunuz.") }
                                        },
                                        onReleaseJuz = { id, idx ->
                                            viewModel.releaseJuz(id, idx)
                                            scope.launch { snackbarHostState.showSnackbar("$idx. Cüz okuma talebiniz iptal edildi.") }
                                        },
                                        onUpdateJuzProgress = { id, idx, prog, uId, uName ->
                                            viewModel.updateJuzProgress(id, idx, prog, uId, uName)
                                            scope.launch {
                                                if (prog == 100) {
                                                    snackbarHostState.showSnackbar("Tebrikler! $idx. Cüz okuması tamamlandı. Allah kabul etsin! 🎉")
                                                } else {
                                                    snackbarHostState.showSnackbar("$idx. Cüz ilerleme %$prog olarak güncellendi.")
                                                }
                                            }
                                        }
                                    )
                                }
                                
                                AppTab.KURAN -> {
                                    if (currentSurahToRead != null) {
                                        KuranReaderScreen(
                                            sure = currentSurahToRead!!,
                                            onBack = { currentSurahToRead = null }
                                        )
                                    } else {
                                        val sures by viewModel.allSures.collectAsStateWithLifecycle()
                                        KuranScreen(
                                            sures = sures,
                                            onDownloadSure = { sure ->
                                                viewModel.downloadSure(sure)
                                                scope.launch { snackbarHostState.showSnackbar("${sure.name} indiriliyor...") }
                                            },
                                            onSureClicked = { sure -> currentSurahToRead = sure }
                                        )
                                    }
                                }

                                AppTab.LIBRARY -> {
                                    LibraryScreen(
                                        books = booksRef,
                                        onAddBook = { title, author, desc, content ->
                                            viewModel.addLibraryBook(title, author, desc, content)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Yeni eser Kütüphanenize eklendi! 📚")
                                            }
                                        },
                                        onDeleteBook = { bookId ->
                                            viewModel.deleteLibraryBook(bookId)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Eser kütüphanenizden kaldırıldı.")
                                            }
                                        }
                                    )
                                }

                                AppTab.PREMIUM -> {
                                    SubscriptionScreen(
                                        premiumStatus = premiumStatus,
                                        onPurchase = { tier ->
                                            viewModel.purchasePremium(tier)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Premium başarıyla aktifleştirildi! Reklamlar kaldırıldı."
                                                )
                                            }
                                        },
                                        onCancel = {
                                            viewModel.cancelSubscription()
                                            scope.launch { snackbarHostState.showSnackbar("Abonelik iptal edildi.") }
                                        }
                                    )
                                }

                                AppTab.SETTINGS -> {
                                    SettingsScreen(
                                        warningSettings = warningSettings,
                                        onToggleWarning = { name, enabled ->
                                            viewModel.setWarningEnabled(name, enabled)
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    if (enabled) "$name uyarısı aktif!"
                                                    else "$name uyarısı sessize alındı."
                                                )
                                            }
                                        },
                                        onMinutesChanged = { name, minutes ->
                                            viewModel.setWarningMinutes(name, minutes)
                                            // Demonstrate scheduling simulation
                                            val curTime = prayerTimeState?.let {
                                                when(name) {
                                                    "İmsak (Fajr)" -> it.fajr
                                                    "Güneş (Sunrise)" -> it.sunrise
                                                    "Öğle (Dhuhr)" -> it.dhuhr
                                                    "İkindi (Asr)" -> it.asr
                                                    "Akşam (Maghrib)" -> it.maghrib
                                                    else -> it.isha
                                                }
                                            } ?: "00:00"
                                            PrayerNotificationHelper.scheduleAlarmForPrayer(context, name, curTime, minutes)
                                        },
                                        selectedAdhanSound = selectedAdhanSound,
                                        onAdhanSoundChanged = { sound ->
                                            viewModel.setSelectedAdhanSound(sound)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("$sound aktif edildi!")
                                            }
                                        },
                                        selectedTheme = selectedTheme,
                                        onThemeChanged = { theme ->
                                            viewModel.setSelectedTheme(theme)
                                        }
                                    )
                                }
                            }
                        }
                        
                        if (!premiumStatus.isPremium && currentTab != AppTab.KURAN) {
                            com.example.ui.components.BannerAd(onSimulateAdClick = {
                                currentTab = AppTab.PREMIUM
                                scope.launch { snackbarHostState.showSnackbar("Reklam kaldırımı için premium pakete geçebilirsiniz!") }
                            })
                        }
                    }
                }
            }
        }
    }
}

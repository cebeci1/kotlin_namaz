package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.prayer.PrayerCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class AppRepository(
    private val database: AppDatabase,
    private val context: Context
) {
    private val prayerDao = database.prayerDao()
    private val warningDao = database.warningDao()
    private val hatimDao = database.hatimDao()
    private val premiumDao = database.premiumDao()
    private val bookDao = database.bookDao()

    val allBooks: Flow<List<LibraryBook>> = bookDao.getAllBooks()

    suspend fun addNewBook(title: String, author: String, description: String, content: String) {
        withContext(Dispatchers.IO) {
            bookDao.insertBook(
                LibraryBook(
                    title = title,
                    author = author,
                    description = description,
                    content = content,
                    isUserCreated = true
                )
            )
        }
    }

    suspend fun removeBook(bookId: Int) {
        withContext(Dispatchers.IO) {
            bookDao.deleteBook(bookId)
        }
    }

    // Preferences or simulated states
    private val prefs = context.getSharedPreferences("huzur_vakitleri_prefs", Context.MODE_PRIVATE)

    private val _selectedCity = MutableStateFlow(prefs.getString("selected_city", "İstanbul") ?: "İstanbul")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _selectedAdhanSound = MutableStateFlow(prefs.getString("selected_adhan_sound", "Mekke-i Mükerreme Ezanı (Hicaz)") ?: "Mekke-i Mükerreme Ezanı (Hicaz)")
    val selectedAdhanSound: StateFlow<String> = _selectedAdhanSound.asStateFlow()

    private val _cloudSyncEnabled = MutableStateFlow(prefs.getBoolean("cloud_sync_enabled", false))
    val cloudSyncEnabled: StateFlow<Boolean> = _cloudSyncEnabled.asStateFlow()

    private val _selectedSupabaseUrl = MutableStateFlow(prefs.getString("supabase_url", "https://your-supabase-project.supabase.co") ?: "https://your-supabase-project.supabase.co")
    val selectedSupabaseUrl: StateFlow<String> = _selectedSupabaseUrl.asStateFlow()

    fun updateSelectedCity(city: String) {
        _selectedCity.value = city
        prefs.edit().putString("selected_city", city).apply()
    }

    fun updateSelectedAdhanSound(sound: String) {
        _selectedAdhanSound.value = sound
        prefs.edit().putString("selected_adhan_sound", sound).apply()
        Log.d("AppRepository", "Ezan sesi güncellendi: $sound")
    }

    fun updateCloudSync(enabled: Boolean) {
        _cloudSyncEnabled.value = enabled
        prefs.edit().putBoolean("cloud_sync_enabled", enabled).apply()
        // Log simulated connection to Cloud (Supabase / Isar)
        if (enabled) {
            Log.d("AppRepository", "Supabase bulut bağlantısı aktif edildi: ${_selectedSupabaseUrl.value}")
        } else {
            Log.d("AppRepository", "Isar yerel veritabanı aktif edildi.")
        }
    }

    fun updateSupabaseUrl(url: String) {
        _selectedSupabaseUrl.value = url
        prefs.edit().putString("supabase_url", url).apply()
    }

    private val _selectedTheme = MutableStateFlow(prefs.getString("selected_theme", "SYSTEM") ?: "SYSTEM")
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    fun updateSelectedTheme(theme: String) {
        _selectedTheme.value = theme
        prefs.edit().putString("selected_theme", theme).apply()
    }

    // --- PRAYER TIMES ---
    private fun convertToEnglishSlug(input: String): String {
        return input
            .replace("ı", "i")
            .replace("İ", "I")
            .replace("ş", "s")
            .replace("Ş", "S")
            .replace("ğ", "g")
            .replace("Ğ", "G")
            .replace("ü", "u")
            .replace("Ü", "U")
            .replace("ö", "o")
            .replace("Ö", "O")
            .replace("ç", "c")
            .replace("Ç", "C")
    }

    private fun mapToEnglishCityName(city: String): String {
        val clean = city.trim()
        val english = convertToEnglishSlug(clean)
        return when (english.lowercase(java.util.Locale.US)) {
            "afyonkarahisar" -> "Afyon"
            "kahramanmaras" -> "Kahramanmaras"
            "sanliurfa" -> "Sanliurfa"
            else -> english
        }
    }

    suspend fun fetchPrayerTimesFromApi(date: Calendar, city: String): PrayerTime? {
        val sdfApi = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.US)
        val dateApiStr = sdfApi.format(date.time)
        val englishCity = mapToEnglishCityName(city)
        
        val urlString = "https://api.aladhan.com/v1/timingsByCity/$dateApiStr?city=$englishCity&country=Turkey&method=13"
        
        return withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(urlString)
                conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                
                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream))
                    val response = StringBuilder()
                    var line = reader.readLine()
                    while (line != null) {
                        response.append(line)
                        line = reader.readLine()
                    }
                    reader.close()
                    
                    val jsonResponse = JSONObject(response.toString())
                    if (jsonResponse.getInt("code") == 200) {
                        val data = jsonResponse.getJSONObject("data")
                        val timings = data.getJSONObject("timings")
                        
                        val sdfIso = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        val dateIso = sdfIso.format(date.time)
                        
                        return@withContext PrayerTime(
                            dateIso = dateIso,
                            city = city,
                            fajr = timings.getString("Fajr"),
                            sunrise = timings.getString("Sunrise"),
                            dhuhr = timings.getString("Dhuhr"),
                            asr = timings.getString("Asr"),
                            maghrib = timings.getString("Maghrib"),
                            isha = timings.getString("Isha")
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "Failed to fetch prayer times online: ${e.message}")
            } finally {
                conn?.disconnect()
            }
            null
        }
    }

    suspend fun getPrayerTimesForDate(date: Calendar, city: String, forceRefresh: Boolean = false): PrayerTime {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val dateIso = sdf.format(date.time)
        
        return withContext(Dispatchers.IO) {
            val cached = if (forceRefresh) null else prayerDao.getPrayerTimeForDay(dateIso, city)
            if (cached != null) {
                cached
            } else {
                val online = fetchPrayerTimesFromApi(date, city)
                if (online != null) {
                    prayerDao.insertPrayerTime(online)
                    online
                } else {
                    val calculated = PrayerCalculator.calculateForDate(city, date)
                    prayerDao.insertPrayerTime(calculated)
                    calculated
                }
            }
        }
    }

    // --- WARNING SETTINGS ---
    val allWarningSettings: Flow<List<WarningSetting>> = warningDao.getAllWarningSettings()

    suspend fun prepopulateDatabaseIfEmpty() {
        withContext(Dispatchers.IO) {
            try {
                // Check & Prepopulate warning settings if empty
                val currentWarnings = warningDao.getAllWarningSettings().firstOrNull() ?: emptyList()
                if (currentWarnings.isEmpty()) {
                    val defaults = listOf(
                        WarningSetting("İmsak (Fajr)", true, 15),
                        WarningSetting("Güneş (Sunrise)", false, 15),
                        WarningSetting("Öğle (Dhuhr)", true, 15),
                        WarningSetting("İkindi (Asr)", true, 15),
                        WarningSetting("Akşam (Maghrib)", true, 15),
                        WarningSetting("Yatsı (Isha)", true, 15)
                    )
                    defaults.forEach { warningDao.insertOrUpdateSetting(it) }
                    Log.d("AppRepository", "Default warning settings prepopulated.")
                }

                // Check & Prepopulate Hatim groups if empty
                val currentGroups = hatimDao.getAllGroups().firstOrNull() ?: emptyList()
                if (currentGroups.isEmpty()) {
                    val group1 = HatimGroup(
                        groupId = "ramazan_huzur_hatmi",
                        groupName = "Ramazan Huzur Hatmi 🌙",
                        createdBy = "Zafer Cebeci",
                        targetDateIso = "2026-06-25",
                        description = "Tüm Türkiye geneli hatim kardeşliği ile her gün 1 cüz okuyoruz. Biriz, Beraberiz.",
                        progressPercent = 40,
                        isCompleted = false,
                        activeMemberCount = 12
                    )
                    val group2 = HatimGroup(
                        groupId = "dua_kardesligi_grubu",
                        groupName = "Dua ve Selamet Kardeşliği 📖",
                        createdBy = "Anonim Hafız",
                        targetDateIso = "2026-06-15",
                        description = "Ölmüşlerimizin ruhuna ve vatanımızın selametine ithafen hatim kampanyası.",
                        progressPercent = 10,
                        isCompleted = false,
                        activeMemberCount = 4
                    )
                    hatimDao.createOrUpdateGroup(group1)
                    hatimDao.createOrUpdateGroup(group2)

                    // Prepopulate allocations
                    val allocations1 = (1..30).map { i ->
                        val (user, name, completed, progress) = when {
                            i == 1 -> Quadruple("cebeci_user", "Zafer Cebeci", true, 100)
                            i == 2 -> Quadruple("cebeci_user", "Zafer Cebeci", false, 40)
                            i == 5 -> Quadruple("hafiz_mehmet", "Mehmet Demir", true, 100)
                            i == 10 -> Quadruple("hafiz_fatma", "Fatma Kaya", true, 100)
                            i == 15 -> Quadruple("hafiz_ahmet", "Ahmet Öztürk", true, 100)
                            i == 20 -> Quadruple("hafiz_zeynep", "Zeynep Şahin", false, 80)
                            else -> Quadruple(null, null, false, 0)
                        }
                        HatimJuzAllocation(
                            allocationKey = "ramazan_huzur_hatmi_$i",
                            groupId = "ramazan_huzur_hatmi",
                            juzIndex = i,
                            claimedByUserId = user,
                            claimedByUserName = name,
                            isCompleted = completed,
                            progress = progress
                        )
                    }
                    hatimDao.insertJuzAllocations(allocations1)

                    val allocations2 = (1..30).map { i ->
                        val (user, name, completed, progress) = when {
                            i == 1 -> Quadruple("cebeci_user", "Zafer Cebeci", true, 100)
                            i == 3 -> Quadruple("hafiz_mehmet", "Mehmet Demir", false, 10)
                            else -> Quadruple(null, null, false, 0)
                        }
                        HatimJuzAllocation(
                            allocationKey = "dua_kardesligi_grubu_$i",
                            groupId = "dua_kardesligi_grubu",
                            juzIndex = i,
                            claimedByUserId = user,
                            claimedByUserName = name,
                            isCompleted = completed,
                            progress = progress
                        )
                    }
                    hatimDao.insertJuzAllocations(allocations2)
                    Log.d("AppRepository", "Default Hatim groups and allocations prepopulated.")
                }

                // Check & Prepopulate books if empty
                val currentBooks = bookDao.getAllBooks().firstOrNull() ?: emptyList()
                if (currentBooks.isEmpty()) {
                    val defaultBooks = listOf(
                        LibraryBook(
                            title = "Elmalılı Hamdi Yazır Tefsiri (Seçmeler)",
                            author = "Elmalılı M. Hamdi Yazır",
                            description = "Fâtiha ve Yâsin gibi temel surelerin Türkçe mealleri ve telifsiz özgün tefsir açıklamaları.",
                            content = """[Sûre-i Fâtiha]

1. Bismillahirrahmânirrahîm: Rahmân ve Rahîm olan Allah'ın adıyla.

2. Elhamdülillahi Rabbil-âlemîn: Hamd, âlemlerin Rabbi olan Allah'a mahsustur. Allah’a hamd etmek, O’na ta’zim ve şükürlerimizi sunmak her kulun ilk görevidir.

3. Er-Rahmânir-Rahîm: O, Rahmândır ve Rahîmdir. Dünyada tüm mahlûkuta merhamet eden, ahirette ise sadece inananlara rahmet eyleyendir.

4. Mâliki yevmiddîn: Din gününün (hesap gününün) yegâne sâhibi ve mâlikidir.

5. İyyâke na'büdü ve iyyâke nesteîn: (Rabbimiz!) Ancak Sana kulluk eder ve yalnız Senden yardım dileriz.

6. İhdinessırâtel-müstekîm: Bizi dosdoğru yola kılavuzla.

7. Sırâtellezîne en'amte aleyhim ğayril-mağdûbi aleyhim veleddâllîn: Kendilerine lütuf ve ikramda bulunduğun kimselerin yoluna ilet; gazaba uğramışların ve sapmışların yoluna değil. (Âmin.)

--------------------

[Sûre-i Yâsin'den Seçmeler]

1. Yâsîn.

2. Vel-Kur'ânil-hakîm: Hikmet dolu Kur'an'a andolsun ki,

3. İnneke leminel-murselîn: Şüphesiz sen gönderilen resullerdensin.

4. Alâ sırâtın mustekîm: Dosdoğru bir yol üzerindesin.

5. Tenzîlel-Azîzir-Rahîm: Bu Kitap, mutlak güç sahibi ve çok merhametli olan Allah tarafından indirilmiştir.

Te'vil ve Tefsir Notu: Elmalılı tefsirinde Yâsin Suresi, Kur'an'ın kalbi olarak nitelenir. İnsanın yaratılış gayesini, peygamberlerin tebliğ mücadelesini ve haşir (yeniden diriliş) hakikatini en mükemmel şekilde açıklar.""".trimIndent(),
                            isUserCreated = false
                        ),
                        LibraryBook(
                            title = "Riyâzü's-Sâlihîn'den Seçme Hadisler",
                            author = "İmam Nevevî",
                            description = "İslam ahlakı, niyet, sabır, dürüstlük ve güzel karakter üzerine kurgulanmış sahih hadisler ve Türkçe açıklamaları.",
                            content = """1. Hadis (Niyetlerin Önemi)

Ömer İbni Hattâb (r.a.)'dan rivayet edildiğine göre, Resûlullah (s.a.v.) şöyle buyurdu:

"Ameller ancak niyetlere göredir; herkes için ancak niyet ettiği şey vardır. Kimin hicreti Allah ve Resûlüne ise, onun hicreti Allah ve Resûlüne olmuş olur. Kimin hicreti de elde edeceği bir dünyalığa veya evleneceği bir kadına ise, onun hicreti de hicret ettiği şeye olur." (Buhârî, Bed'ül-vahy 1; Müslim, İmarat 155)

Açıklama: Bu hadis-i şerif İslam'ın temel direklerinden biridir. İhlas ve samimiyetin ibadetlerdeki rüknünü oluşturur.

--------------------

2. Hadis (Doğruluk)

İbni Mes'ud (r.a.)'dan rivayet edildiğine göre, Peygamber (s.a.v.) şöyle buyurdu:

"Şüphesiz ki doğruluk iyiliğe (bire) götürür, iyilik de cennete iletir. İnsan doğru söyleye söyleye Allah katında sıddîk (özü sözü doğru kimse) olarak yazılır. Yalancılık ise kötülüğe (fücura) sürükler, kötülük de cehenneme götürür." (Buhârî, Edeb 69; Müslim, Birr 103)

Açıklama: Dürüstlük, hem dünyada güveni hem de ahirette kurtuluşu temin eder.

--------------------

3. Hadis (Güzel Ahlak)

Ebû Hureyre (r.a.)'den rivayet edildiğine göre, Resûlullah (s.a.v.) şöyle buyurdu:

"Kıyamet gününde mü'min kulun terazisinde güzel ahlaktan daha ağır basacak hiçbir şey yoktur." (Tirmizî, Birr 62)""".trimIndent(),
                            isUserCreated = false
                        )
                    )
                    defaultBooks.forEach { bookDao.insertBook(it) }
                    Log.d("AppRepository", "Default library books prepopulated.")
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "Failed to prepopulate database: ${e.message}", e)
            }
        }
    }

    suspend fun updateWarningEnabled(prayerName: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            warningDao.setWarningEnabled(prayerName, enabled)
        }
    }

    suspend fun updateWarningMinutes(prayerName: String, minutes: Int) {
        withContext(Dispatchers.IO) {
            warningDao.setMinutesBefore(prayerName, minutes)
        }
    }

    // --- HATIM BROTHERHOOD ---
    val allHatimGroups: Flow<List<HatimGroup>> = hatimDao.getAllGroups()

    fun getAllocationsForGroup(groupId: String): Flow<List<HatimJuzAllocation>> {
        return hatimDao.getAllocationsForGroup(groupId)
    }

    suspend fun createNewGroup(name: String, description: String, dateIso: String, creator: String) {
        withContext(Dispatchers.IO) {
            val gid = UUID.randomUUID().toString()
            val newGroup = HatimGroup(
                groupId = gid,
                groupName = name,
                createdBy = creator,
                targetDateIso = dateIso,
                description = description,
                progressPercent = 0,
                isCompleted = false,
                activeMemberCount = 1
            )
            hatimDao.createOrUpdateGroup(newGroup)

            val allocations = (1..30).map { i ->
                HatimJuzAllocation(
                    allocationKey = "${gid}_$i",
                    groupId = gid,
                    juzIndex = i,
                    claimedByUserId = null,
                    claimedByUserName = null,
                    isCompleted = false,
                    progress = 0
                )
            }
            hatimDao.insertJuzAllocations(allocations)
            
            // Sync with active Server if enabled
            if (_cloudSyncEnabled.value) {
                executeRemoteSupabaseSync("INSERT", gid)
            }
        }
    }

    suspend fun claimJuz(groupId: String, juzIndex: Int, userId: String, userName: String) {
        withContext(Dispatchers.IO) {
            val key = "${groupId}_$juzIndex"
            hatimDao.updateJuzReadingProgress(key, userId, userName, 0, false, System.currentTimeMillis())
            recalculateGroupProgress(groupId)
        }
    }

    suspend fun releaseJuz(groupId: String, juzIndex: Int) {
        withContext(Dispatchers.IO) {
            val key = "${groupId}_$juzIndex"
            hatimDao.updateJuzReadingProgress(key, null, null, 0, false, System.currentTimeMillis())
            recalculateGroupProgress(groupId)
        }
    }

    suspend fun updateJuzProgress(groupId: String, juzIndex: Int, progress: Int, userId: String, userName: String) {
        withContext(Dispatchers.IO) {
            val key = "${groupId}_$juzIndex"
            val completed = progress >= 100
            hatimDao.updateJuzReadingProgress(key, userId, userName, progress.coerceIn(0, 100), completed, System.currentTimeMillis())
            recalculateGroupProgress(groupId)
        }
    }

    private suspend fun recalculateGroupProgress(groupId: String) {
        // Collect allocations directly
        val allocations = hatimDao.getAllocationsForGroup(groupId).firstOrNull() ?: return
        val completedCount = allocations.count { it.isCompleted }
        val sumProgress = allocations.sumOf { it.progress }
        val overallProgress = sumProgress / 30 // Since total is 30 * 100 = 3000 max

        val existingGroup = hatimDao.getGroupById(groupId) ?: return
        val activeParticipants = allocations.mapNotNull { it.claimedByUserId }.distinct().size.coerceAtLeast(1)

        val updatedGroup = existingGroup.copy(
            progressPercent = overallProgress,
            isCompleted = completedCount == 30,
            activeMemberCount = activeParticipants
        )
        hatimDao.createOrUpdateGroup(updatedGroup)

        // Sync triggers
        if (_cloudSyncEnabled.value) {
            executeRemoteSupabaseSync("UPDATE", groupId)
        }
    }

    private fun executeRemoteSupabaseSync(operation: String, itemId: String) {
        Log.d("SupabaseSync", "Bulut [SUPABASE/ISAR] eşzamanlama tetiklendi! Op: $operation, Id: $itemId")
    }

    // --- SUBSCRIPTION & PREMIUM CONTROL ---
    val premiumStatus: Flow<UserPremiumStatus> = premiumDao.getPremiumStatusFlow()
        .map { it ?: UserPremiumStatus(isPremium = false) }

    suspend fun purchasePremium(tier: String) {
        withContext(Dispatchers.IO) {
            val expTime = when (tier) {
                "Weekly" -> System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
                "Monthly" -> System.currentTimeMillis() + 30 * 24 * 60 * 60 * 1000L
                "Annual" -> System.currentTimeMillis() + 365 * 24 * 60 * 60 * 1000L
                else -> 0L
            }
            val status = UserPremiumStatus(
                id = "local_user",
                isPremium = true,
                tierType = tier,
                expiryTime = expTime,
                billingToken = "gp_mock_token_${UUID.randomUUID()}"
            )
            premiumDao.updatePremiumStatus(status)
            Log.d("BillingService", "Abonelik başarıyla aktifleştirildi: $tier ($status)")
        }
    }

    suspend fun cancelSubscription() {
        withContext(Dispatchers.IO) {
            val current = premiumDao.getPremiumStatusDirect()
            if (current != null) {
                premiumDao.updatePremiumStatus(
                    current.copy(isPremium = false, tierType = "None")
                )
            }
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

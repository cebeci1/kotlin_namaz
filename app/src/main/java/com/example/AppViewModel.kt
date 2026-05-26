package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.db.AppDatabase
import com.example.data.model.HatimGroup
import com.example.data.model.HatimJuzAllocation
import com.example.data.model.PrayerTime
import com.example.data.model.UserPremiumStatus
import com.example.data.model.WarningSetting
import com.example.data.model.LibraryBook
import com.example.data.model.KuranSure
import com.example.data.model.Ayah
import com.example.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class AppViewModel(application: Application) : AndroidViewModel(application) {
    
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "huzur_namaz_hatim_db_v1"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    val repository: AppRepository by lazy {
        AppRepository(database, application)
    }

    // States
    val selectedCity: StateFlow<String> by lazy { repository.selectedCity }
    val selectedAdhanSound: StateFlow<String> by lazy { repository.selectedAdhanSound }
    val cloudSync: StateFlow<Boolean> by lazy { repository.cloudSyncEnabled }
    val supabaseUrl: StateFlow<String> by lazy { repository.selectedSupabaseUrl }
    val selectedTheme: StateFlow<String> by lazy { repository.selectedTheme }

    fun setSelectedTheme(theme: String) {
        viewModelScope.launch {
            repository.updateSelectedTheme(theme)
        }
    }

    val premiumStatus: StateFlow<UserPremiumStatus> by lazy {
        repository.premiumStatus
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPremiumStatus())
    }

    val warningSettings: StateFlow<List<WarningSetting>> by lazy {
        repository.allWarningSettings
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    val hatimGroups: StateFlow<List<HatimGroup>> by lazy {
        repository.allHatimGroups
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private val _activeGroupId = MutableStateFlow<String?>(null)
    val activeGroupId: StateFlow<String?> = _activeGroupId.asStateFlow()

    val allBooks: StateFlow<List<LibraryBook>> by lazy {
        repository.allBooks
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    val allSures = MutableStateFlow(listOf(
        KuranSure(1, "Fatiha", listOf(
            Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ", "Bismillahirrahmanirrahim", "Rahmân ve Rahîm olan Allah’ın adıyla."),
            Ayah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Elhamdülillahi rabbil-alemin", "Hamd, âlemlerin Rabbi Allah’a mahsustur."),
            Ayah(3, "الرَّحْمَنِ الرَّحِيمِ", "Errahmânir-rahîm", "Rahmân ve Rahîm'dir."),
            Ayah(4, "مَالِكِ يَوْمِ الدِّينِ", "Mâliki yevmid-dîn", "Hesap gününün mâlikidir."),
            Ayah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "İyyâke na'budu ve iyyâke nasta'în", "Ancak sana ibadet ederiz ve ancak senden yardım dileriz."),
            Ayah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "İhdinas-sırâtel mustakîm", "Bizi doğru yola, kendilerine nimet verdiklerinin yoluna ilet."),
            Ayah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلاَ الضَّآلِّينَ", "Sırâtellezîne en'amte aleyhim, gayril mağdûbi aleyhim veled-dâllîn", "Gazaba uğrayanların ve sapkınların yoluna değil.")
        ), 2.1),
        KuranSure(2, "Bakara", listOf(
            Ayah(1, "الم", "Elif lam mim", "Elif Lâm Mîm."),
            Ayah(2, "ذَلِكَ الْكِتَابُ لاَ رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ", "Zâlikel kitâbu lâ raybe fîh, huden lil muttekîn", "Bu, kendisinde şüphe olmayan, müttakîler (takva sahipleri) için yol gösterici (hidayet) olan kitaptır."),
            Ayah(3, "الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلاَةَ وَمِمَّا رَزَقْنَاهُمْ يُنفِقُونَ", "Ellezîne yu'minûne bil gaybi ve yukîmûnes salâte ve mimmâ razaknâhum yunfikûn", "Onlar gayba iman ederler, namazı dosdoğru kılarlar ve kendilerine rızık olarak verdiğimiz şeylerden infak ederler.")
        ), 12.5)
    ))

    fun downloadSure(sure: KuranSure) {
        viewModelScope.launch {
            val currentSures = allSures.value
            val updatedSures = currentSures.map {
                if (it.id == sure.id) it.copy(isDownloaded = true) else it
            }
            allSures.value = updatedSures
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeGroupAllocations: StateFlow<List<HatimJuzAllocation>> by lazy {
        _activeGroupId
            .flatMapLatest { gid ->
                if (gid == null) flowOf(emptyList())
                else repository.getAllocationsForGroup(gid)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private val _currentPrayerTime = MutableStateFlow<PrayerTime?>(null)
    val currentPrayerTime: StateFlow<PrayerTime?> = _currentPrayerTime.asStateFlow()

    private val _isRefreshingPrayers = MutableStateFlow(false)
    val isRefreshingPrayers: StateFlow<Boolean> = _isRefreshingPrayers.asStateFlow()

    init {
        // Prepopulate database defaults in background safely to prevent ANRs or recursive emissions
        viewModelScope.launch {
            repository.prepopulateDatabaseIfEmpty()
        }

        loadPrayersForCurrentState()
        
        // Refresh prayers on city updates
        viewModelScope.launch {
            selectedCity.collect {
                loadPrayersForCurrentState()
            }
        }
    }

    fun loadPrayersForCurrentState(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isRefreshingPrayers.value = true
            val today = Calendar.getInstance(TimeZone.getDefault())
            val pt = repository.getPrayerTimesForDate(today, selectedCity.value, forceRefresh)
            _currentPrayerTime.value = pt
            _isRefreshingPrayers.value = false
        }
    }

    fun setCity(city: String) {
        repository.updateSelectedCity(city)
    }

    fun setSelectedAdhanSound(sound: String) {
        viewModelScope.launch {
            repository.updateSelectedAdhanSound(sound)
        }
    }

    fun toggleCloudSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateCloudSync(enabled)
        }
    }

    fun updateSupabaseUrl(url: String) {
        viewModelScope.launch {
            repository.updateSupabaseUrl(url)
        }
    }

    fun setWarningEnabled(prayerName: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateWarningEnabled(prayerName, enabled)
        }
    }

    fun setWarningMinutes(prayerName: String, minutes: Int) {
        viewModelScope.launch {
            repository.updateWarningMinutes(prayerName, minutes)
        }
    }

    fun setActiveGroup(groupId: String?) {
        _activeGroupId.value = groupId
    }

    fun createGroup(name: String, desc: String, targetDate: String) {
        viewModelScope.launch {
            repository.createNewGroup(name, desc, targetDate, "cebeci_user")
        }
    }

    fun claimJuz(groupId: String, index: Int, userId: String, userName: String) {
        viewModelScope.launch {
            repository.claimJuz(groupId, index, userId, userName)
        }
    }

    fun releaseJuz(groupId: String, index: Int) {
        viewModelScope.launch {
            repository.releaseJuz(groupId, index)
        }
    }

    fun updateJuzProgress(groupId: String, index: Int, progress: Int, userId: String, userName: String) {
        viewModelScope.launch {
            repository.updateJuzProgress(groupId, index, progress, userId, userName)
        }
    }

    fun purchasePremium(tier: String) {
        viewModelScope.launch {
            repository.purchasePremium(tier)
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            repository.cancelSubscription()
        }
    }

    fun addLibraryBook(title: String, author: String, description: String, content: String) {
        viewModelScope.launch {
            repository.addNewBook(title, author, description, content)
        }
    }

    fun deleteLibraryBook(bookId: Int) {
        viewModelScope.launch {
            repository.removeBook(bookId)
        }
    }
}

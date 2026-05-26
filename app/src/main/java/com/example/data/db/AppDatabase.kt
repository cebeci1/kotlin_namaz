package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_times WHERE dateIso = :dateIso AND city = :city LIMIT 1")
    suspend fun getPrayerTimeForDay(dateIso: String, city: String): PrayerTime?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTime(prayerTime: PrayerTime)
}

@Dao
interface WarningDao {
    @Query("SELECT * FROM prayer_warning_settings")
    fun getAllWarningSettings(): Flow<List<WarningSetting>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSetting(setting: WarningSetting)

    @Query("UPDATE prayer_warning_settings SET isWarningEnabled = :enabled WHERE prayerName = :prayerName")
    suspend fun setWarningEnabled(prayerName: String, enabled: Boolean)

    @Query("UPDATE prayer_warning_settings SET minutesBefore = :minutes WHERE prayerName = :prayerName")
    suspend fun setMinutesBefore(prayerName: String, minutes: Int)
}

@Dao
interface HatimDao {
    @Query("SELECT * FROM hatim_groups")
    fun getAllGroups(): Flow<List<HatimGroup>>

    @Query("SELECT * FROM hatim_groups WHERE groupId = :groupId LIMIT 1")
    suspend fun getGroupById(groupId: String): HatimGroup?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createOrUpdateGroup(group: HatimGroup)

    @Query("DELETE FROM hatim_groups WHERE groupId = :groupId")
    suspend fun deleteGroup(groupId: String)

    @Query("SELECT * FROM hatim_juz_allocations WHERE groupId = :groupId ORDER BY juzIndex ASC")
    fun getAllocationsForGroup(groupId: String): Flow<List<HatimJuzAllocation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJuzAllocation(allocation: HatimJuzAllocation)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJuzAllocations(allocations: List<HatimJuzAllocation>)

    @Query("UPDATE hatim_juz_allocations SET claimedByUserId = :userId, claimedByUserName = :userName, progress = :prog, isCompleted = :completed, lastUpdatedMillis = :time WHERE allocationKey = :key")
    suspend fun updateJuzReadingProgress(key: String, userId: String?, userName: String?, prog: Int, completed: Boolean, time: Long)
}

@Dao
interface PremiumDao {
    @Query("SELECT * FROM user_premium_status WHERE id = 'local_user' LIMIT 1")
    fun getPremiumStatusFlow(): Flow<UserPremiumStatus?>

    @Query("SELECT * FROM user_premium_status WHERE id = 'local_user' LIMIT 1")
    suspend fun getPremiumStatusDirect(): UserPremiumStatus?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updatePremiumStatus(status: UserPremiumStatus)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM library_books")
    fun getAllBooks(): Flow<List<LibraryBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: LibraryBook)

    @Query("DELETE FROM library_books WHERE id = :bookId")
    suspend fun deleteBook(bookId: Int)
}

@Database(
    entities = [
        PrayerTime::class,
        WarningSetting::class,
        HatimGroup::class,
        HatimJuzAllocation::class,
        UserPremiumStatus::class,
        LibraryBook::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao
    abstract fun warningDao(): WarningDao
    abstract fun hatimDao(): HatimDao
    abstract fun premiumDao(): PremiumDao
    abstract fun bookDao(): BookDao
}

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times")
data class PrayerTime(
    @PrimaryKey val dateIso: String, // e.g. "2026-05-26"
    val city: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)

@Entity(tableName = "prayer_warning_settings")
data class WarningSetting(
    @PrimaryKey val prayerName: String, // Fajr, Dhuhr, Asr, Maghrib, Isha
    val isWarningEnabled: Boolean = true,
    val minutesBefore: Int = 15, // 15, 30, 45 or Custom
    val ringToneName: String = "Varsayılan Uyarı Sesi"
)

@Entity(tableName = "hatim_groups")
data class HatimGroup(
    @PrimaryKey val groupId: String,
    val groupName: String,
    val createdBy: String,
    val targetDateIso: String,
    val description: String,
    val progressPercent: Int = 0,
    val isCompleted: Boolean = false,
    val activeMemberCount: Int = 1
)

@Entity(tableName = "hatim_juz_allocations")
data class HatimJuzAllocation(
    @PrimaryKey val allocationKey: String, // groupId + "_" + juzIndex
    val groupId: String,
    val juzIndex: Int, // 1 to 30
    val claimedByUserId: String?,
    val claimedByUserName: String?,
    val isCompleted: Boolean = false,
    val progress: Int = 0, // 0 to 100%
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_premium_status")
data class UserPremiumStatus(
    @PrimaryKey val id: String = "local_user",
    val isPremium: Boolean = false,
    val tierType: String = "None", // "None", "Weekly", "Monthly", "Annual"
    val expiryTime: Long = 0L,
    val billingToken: String = ""
)

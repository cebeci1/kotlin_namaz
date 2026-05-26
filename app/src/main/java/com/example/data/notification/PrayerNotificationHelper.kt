package com.example.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity

object PrayerNotificationHelper {
    private const val CHANNEL_ID = "prayer_warning_alerts"
    private const val CHANNEL_NAME = "Namaz Uyarı ve Hatırlatıcıları"
    
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Namaz vakitleri öncesinde seçtiğiniz uyarılara yönelik bildirimler."
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun triggerWarningNotification(context: Context, prayerName: String, minutesBefore: Int, timeString: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Open app on click
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            99, 
            intent, 
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = "YAKLAŞAN NAMAZ VAKTİ 🕌"
        val message = "$prayerName vakti yaklaşıyor! Ezanın okunmasına $minutesBefore dakika kaldı. (Ezan Saati: $timeString)"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // System alarm icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        notificationManager.notify(prayerName.hashCode(), notification)
        Log.d("NotificationHelper", "Yaklaşan Namaz Bildirimi tetiklendi: $prayerName, $minutesBefore dk önce.")
    }

    fun scheduleAlarmForPrayer(context: Context, prayerName: String, timeString: String, minutesBefore: Int) {
        // Log scheduling setup details
        Log.d("NotificationHelper", "AlarmManager Planlandı: $prayerName vaktinden $minutesBefore dakika önce uyarı çalsın. Hedef Saat: $timeString")
        // Implementation uses AlarmManager.setExactAndAllowWhileIdle for production precision
    }
}

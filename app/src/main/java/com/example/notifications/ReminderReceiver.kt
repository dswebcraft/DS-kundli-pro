package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.cities.IndianCities
import com.example.data.i18n.LocalizationManager
import com.example.data.local.PreferencesManager
import com.example.domain.astrology.DashaAndPanchangEngine
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prefs = PreferencesManager(context)
        if (prefs.quietHoursEnabled) {
            val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val s = prefs.quietStartHour
            val e = prefs.quietEndHour
            val inQuiet = if (s <= e) h in s until e else (h >= s || h < e)
            if (inQuiet) return
        }
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "rashifal"
        val title = intent.getStringExtra(EXTRA_TITLE)
        val body = intent.getStringExtra(EXTRA_BODY)

        val (notifTitle, notifBody) = if (type == "festival" && !title.isNullOrBlank()) {
            title to (body ?: "Auspicious Vrat / Festival reminder from DS Kundli Pro.")
        } else {
            val city = IndianCities.all.firstOrNull { it.name == prefs.defaultCityName } ?: IndianCities.all.first()
            val panchang = DashaAndPanchangEngine.calculatePanchang(city, prefs.ayanamsha)
            val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
            val entry = rashifal.getOrNull(prefs.selectedRashiPref) ?: rashifal.first()
            val rName = LocalizationManager.rashiName(prefs.language, entry.rashiIndex)
            "Today's Rashifal — $rName" to
                "Lucky Color: ${entry.luckyColorKey} • No: ${entry.luckyNumber} • ${LocalizationManager.rashifalTip(prefs.language, entry.tipIndex)}"
        }

        ensureChannel(context)
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 100, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(notifTitle)
            .setContentText(notifBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notifBody))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching {
            nm.notify(if (type == "festival") 2002 else 2001, notification)
        }
    }

    companion object {
        const val CHANNEL_ID = "ds_kundli_reminders"
        const val EXTRA_TYPE = "extra_type"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val ch = NotificationChannel(
                        CHANNEL_ID,
                        "Rashifal & Vrat Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Daily 7:00 AM Rashifal and 2027 Vrat/Grahan alerts"
                    }
                    nm.createNotificationChannel(ch)
                }
            }
        }

        fun scheduleDailyRashifal(context: Context, enabled: Boolean) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_TYPE, "rashifal")
            val pi = PendingIntent.getBroadcast(
                context, 9001, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (!enabled) {
                runCatching { am.cancel(pi) }
                return
            }
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 7)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            runCatching {
                am.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pi
                )
            }
        }

        fun scheduleOneTimeAlert(context: Context, id: Int, title: String, body: String, delayMillis: Long = 5_000L) {
            ensureChannel(context)
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_TYPE, "festival")
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
            }
            val pi = PendingIntent.getBroadcast(
                context, 9100 + id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + delayMillis, pi)
            }
        }
    }
}

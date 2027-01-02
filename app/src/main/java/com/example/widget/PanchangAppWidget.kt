package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.cities.IndianCities
import com.example.data.i18n.LocalizationManager
import com.example.data.local.PreferencesManager
import com.example.domain.astrology.DashaAndPanchangEngine

class PanchangAppWidget : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_PANCHANG) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PanchangAppWidget::class.java))
            if (ids.isNotEmpty()) {
                onUpdate(context, manager, ids)
            }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        runCatching {
            val prefs = PreferencesManager(context)
            val lang = prefs.language
            val city = IndianCities.all.firstOrNull { it.name == prefs.defaultCityName } ?: IndianCities.all.first()
            val panchang = DashaAndPanchangEngine.calculatePanchang(city, prefs.ayanamsha)
            val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
            val luckyColor = rashifal.getOrNull(prefs.selectedRashiPref)?.luckyColorKey ?: "Gold"
            val tithiText = LocalizationManager.tithiLabel(lang, panchang.tithiNameIndex, panchang.isShuklaPaksha)
            val liveChogh = panchang.liveChoghadiya?.let {
                "Now: ${LocalizationManager.choghadiyaName(lang, it.typeIndex)} (${it.startTime}–${it.endTime})"
            } ?: "Abhijit: ${panchang.abhijitMuhurat}"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val refreshIntent = Intent(context, PanchangAppWidget::class.java).apply {
                action = ACTION_REFRESH_PANCHANG
                setPackage(context.packageName)
            }
            val refreshPi = PendingIntent.getBroadcast(
                context, 1, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_panchang).apply {
                    setTextViewText(R.id.widget_date, panchang.dateLabel)
                    setTextViewText(R.id.widget_tithi, tithiText)
                    setTextViewText(R.id.widget_chogh, liveChogh)
                    setTextViewText(R.id.widget_rahu, "Rahu Kaal: ${panchang.rahuKaal}")
                    setTextViewText(R.id.widget_lucky, "Lucky: $luckyColor")
                    setOnClickPendingIntent(R.id.widget_root, pi)
                    setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPi)
                }
                manager.updateAppWidget(id, views)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_PANCHANG = "com.example.widget.ACTION_REFRESH_PANCHANG"

        fun requestRefresh(context: Context) {
            runCatching {
                val intent = Intent(context, PanchangAppWidget::class.java).apply {
                    action = ACTION_REFRESH_PANCHANG
                    setPackage(context.packageName)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}

package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.AyanamshaType
import com.example.data.model.ChartStyle
import com.example.data.model.LicenseState
import com.example.data.model.PanditBranding
import com.example.data.model.PlanStatus
import java.util.UUID

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("ds_kundli_prefs", Context.MODE_PRIVATE)

    val deviceId: String
        get() {
            val existing = prefs.getString(KEY_DEVICE_ID, null)
            if (!existing.isNullOrBlank()) return existing
            val generated = "DSK-" + UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
            prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
            return generated
        }

    var themeMode: AppThemeMode
        get() = AppThemeMode.entries.firstOrNull { it.id == prefs.getString(KEY_THEME, null) }
            ?: AppThemeMode.SAFFRON_LIGHT
        set(value) = prefs.edit().putString(KEY_THEME, value.id).apply()

    var language: AppLanguage
        get() = AppLanguage.entries.firstOrNull { it.code == prefs.getString(KEY_LANG, null) }
            ?: AppLanguage.EN
        set(value) = prefs.edit().putString(KEY_LANG, value.code).apply()

    var ayanamsha: AyanamshaType
        get() = AyanamshaType.entries.firstOrNull { it.id == prefs.getString(KEY_AYAN, null) }
            ?: AyanamshaType.LAHIRI
        set(value) = prefs.edit().putString(KEY_AYAN, value.id).apply()

    var defaultCityName: String
        get() = prefs.getString(KEY_CITY, "Lucknow") ?: "Lucknow"
        set(value) = prefs.edit().putString(KEY_CITY, value).apply()

    var malaCount: Int
        get() = prefs.getInt(KEY_MALA_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_MALA_COUNT, value.coerceIn(0, 108)).apply()

    var malaTotalRounds: Int
        get() = prefs.getInt(KEY_MALA_ROUNDS, 0)
        set(value) = prefs.edit().putInt(KEY_MALA_ROUNDS, value.coerceAtLeast(0)).apply()

    var dailyReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_ON, false)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER_ON, value).apply()

    var selectedRashiPref: Int
        get() = prefs.getInt(KEY_RASHI_PREF, 0)
        set(value) = prefs.edit().putInt(KEY_RASHI_PREF, value.coerceIn(0, 11)).apply()

    var bilingualPdf: Boolean
        get() = prefs.getBoolean(KEY_BILINGUAL_PDF, true)
        set(value) = prefs.edit().putBoolean(KEY_BILINGUAL_PDF, value).apply()

    var chartStyle: ChartStyle
        get() = ChartStyle.entries.firstOrNull { it.name == prefs.getString(KEY_CHART_STYLE, null) }
            ?: ChartStyle.NORTH
        set(value) = prefs.edit().putString(KEY_CHART_STYLE, value.name).apply()

    var largeFontMode: Boolean
        get() = prefs.getBoolean(KEY_LARGE_FONT, false)
        set(value) = prefs.edit().putBoolean(KEY_LARGE_FONT, value).apply()

    var quietHoursEnabled: Boolean
        get() = prefs.getBoolean(KEY_QUIET_ON, true)
        set(value) = prefs.edit().putBoolean(KEY_QUIET_ON, value).apply()

    var quietStartHour: Int
        get() = prefs.getInt(KEY_QUIET_START, 22)
        set(value) = prefs.edit().putInt(KEY_QUIET_START, value.coerceIn(0, 23)).apply()

    var quietEndHour: Int
        get() = prefs.getInt(KEY_QUIET_END, 6)
        set(value) = prefs.edit().putInt(KEY_QUIET_END, value.coerceIn(0, 23)).apply()

    var appLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_APP_LOCK_ON, false)
        set(value) = prefs.edit().putBoolean(KEY_APP_LOCK_ON, value).apply()

    var biometricLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ON, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ON, value).apply()

    val hasAppLockPin: Boolean
        get() = !prefs.getString(KEY_APP_LOCK_HASH, null).isNullOrBlank()

    fun setAppLockPin(rawPin: String) {
        val hash = sha256(rawPin.trim())
        prefs.edit().putString(KEY_APP_LOCK_HASH, hash).apply()
    }

    fun verifyAppLockPin(rawPin: String): Boolean {
        val stored = prefs.getString(KEY_APP_LOCK_HASH, null) ?: return false
        return stored == sha256(rawPin.trim())
    }

    private fun sha256(value: String): String {
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val bytes = md.digest(("dskundli::$value").toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun getDailyChecklist(dateKey: String): Set<Int> {
        val raw = prefs.getString("remedy_$dateKey", "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun setDailyChecklist(dateKey: String, checked: Set<Int>) {
        prefs.edit().putString("remedy_$dateKey", checked.joinToString(",")).apply()
    }

    fun loadPanditBranding(): PanditBranding = PanditBranding(
        enabled = prefs.getBoolean(KEY_PANDIT_ON, false),
        shopName = prefs.getString(KEY_PANDIT_SHOP, "") ?: "",
        phoneNumber = prefs.getString(KEY_PANDIT_PHONE, "") ?: "",
        city = prefs.getString(KEY_PANDIT_CITY, "") ?: ""
    )

    fun savePanditBranding(b: PanditBranding) {
        prefs.edit()
            .putBoolean(KEY_PANDIT_ON, b.enabled)
            .putString(KEY_PANDIT_SHOP, b.shopName)
            .putString(KEY_PANDIT_PHONE, b.phoneNumber)
            .putString(KEY_PANDIT_CITY, b.city)
            .apply()
    }

    fun loadLicenseState(): LicenseState {
        val status = PlanStatus.entries.firstOrNull { it.id == prefs.getString(KEY_PLAN, null) }
            ?: PlanStatus.FREE
        return LicenseState(
            deviceId = deviceId,
            planStatus = status,
            trialStartMillis = prefs.getLong(KEY_TRIAL_START, 0L),
            expiresAtMillis = prefs.getLong(KEY_EXPIRES_AT, 0L),
            userPhone = prefs.getString(KEY_PHONE, "") ?: "",
            licenseKey = prefs.getString(KEY_LICENSE_KEY, "") ?: "",
            approvedByAdmin = prefs.getBoolean(KEY_APPROVED, false)
        )
    }

    fun saveLicenseState(state: LicenseState) {
        prefs.edit()
            .putString(KEY_PLAN, state.planStatus.id)
            .putLong(KEY_TRIAL_START, state.trialStartMillis)
            .putLong(KEY_EXPIRES_AT, state.expiresAtMillis)
            .putString(KEY_PHONE, state.userPhone)
            .putString(KEY_LICENSE_KEY, state.licenseKey)
            .putBoolean(KEY_APPROVED, state.approvedByAdmin)
            .apply()
    }

    companion object {
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANG = "app_lang"
        private const val KEY_AYAN = "ayanamsha_type"
        private const val KEY_CITY = "default_city"
        private const val KEY_PLAN = "plan_status"
        private const val KEY_TRIAL_START = "trial_start"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_LICENSE_KEY = "license_key"
        private const val KEY_APPROVED = "approved_by_admin"
        private const val KEY_MALA_COUNT = "mala_count"
        private const val KEY_MALA_ROUNDS = "mala_rounds"
        private const val KEY_REMINDER_ON = "daily_reminder_on"
        private const val KEY_RASHI_PREF = "rashi_pref"
        private const val KEY_BILINGUAL_PDF = "bilingual_pdf"
        private const val KEY_PANDIT_ON = "pandit_on"
        private const val KEY_PANDIT_SHOP = "pandit_shop"
        private const val KEY_PANDIT_PHONE = "pandit_phone"
        private const val KEY_PANDIT_CITY = "pandit_city"
        private const val KEY_APP_LOCK_ON = "app_lock_on"
        private const val KEY_APP_LOCK_HASH = "app_lock_hash"
        private const val KEY_BIOMETRIC_ON = "biometric_lock_on"
        private const val KEY_CHART_STYLE = "chart_style"
        private const val KEY_LARGE_FONT = "large_font_mode"
        private const val KEY_QUIET_ON = "quiet_hours_on"
        private const val KEY_QUIET_START = "quiet_hours_start"
        private const val KEY_QUIET_END = "quiet_hours_end"
    }
}

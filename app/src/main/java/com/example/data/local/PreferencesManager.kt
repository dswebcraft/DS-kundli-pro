package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.AyanamshaType
import com.example.data.model.LicenseState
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
        get() = prefs.getString(KEY_CITY, "New Delhi") ?: "New Delhi"
        set(value) = prefs.edit().putString(KEY_CITY, value).apply()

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
    }
}

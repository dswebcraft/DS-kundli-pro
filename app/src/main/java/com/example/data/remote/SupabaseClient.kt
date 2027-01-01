package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.AdminLicenseRecord
import com.example.data.model.LicenseState
import com.example.data.model.PlanStatus
import com.example.data.model.SavedProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class SupabaseResult<T>(
    val ok: Boolean,
    val data: T? = null,
    val message: String = ""
)

/**
 * Lightweight Supabase PostgREST client with graceful offline fallback.
 * Reads SUPABASE_URL and SUPABASE_ANON_KEY from BuildConfig (.env / Secrets panel).
 */
class SupabaseClient {

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private val baseUrl: String
        get() = runCatching { BuildConfig.SUPABASE_URL.trim().trimEnd('/') }.getOrDefault("")

    private val anonKey: String
        get() = runCatching { BuildConfig.SUPABASE_ANON_KEY.trim() }.getOrDefault("")

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            !baseUrl.contains("YOUR_") &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_")

    val upiId: String
        get() = runCatching { BuildConfig.DS_UPI_ID.trim() }.getOrDefault("dswebcraft@upi")
            .ifBlank { "dswebcraft@upi" }

    val adminPin: String
        get() = runCatching { BuildConfig.DS_ADMIN_PIN.trim() }.getOrDefault("7007")
            .ifBlank { "7007" }

    private fun baseHeaders(requestBuilder: Request.Builder, deviceId: String): Request.Builder {
        return requestBuilder
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("x-device-id", deviceId)
            .addHeader("Content-Type", "application/json")
    }

    suspend fun fetchLicenseForDevice(deviceId: String): SupabaseResult<LicenseState> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext SupabaseResult(
                ok = false,
                message = "Offline Mode: Supabase not configured yet. Using local license & trial."
            )
        }
        try {
            val encodedId = URLEncoder.encode(deviceId, "UTF-8")
            val url = "$baseUrl/rest/v1/licenses?device_id=eq.$encodedId&select=*"
            val req = baseHeaders(Request.Builder().url(url).get(), deviceId).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SupabaseResult(false, message = "Server HTTP ${resp.code}")
                }
                val arr = JSONArray(resp.body?.string() ?: "[]")
                if (arr.length() == 0) {
                    return@withContext SupabaseResult(true, data = null, message = "No remote license record yet.")
                }
                val obj = arr.getJSONObject(0)
                SupabaseResult(true, data = parseLicense(obj, deviceId), message = "License synced from Supabase.")
            }
        } catch (e: Exception) {
            SupabaseResult(false, message = "Network unavailable: running offline.")
        }
    }

    suspend fun restoreLicense(deviceId: String, phoneOrKey: String): SupabaseResult<LicenseState> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext SupabaseResult(
                ok = false,
                message = "Offline Mode: Configure SUPABASE_URL & SUPABASE_ANON_KEY to enable cloud recovery."
            )
        }
        val query = phoneOrKey.trim()
        if (query.isEmpty()) return@withContext SupabaseResult(false, message = "Enter mobile number or license key.")
        try {
            val enc = URLEncoder.encode(query, "UTF-8")
            val url = "$baseUrl/rest/v1/licenses?or=(user_phone.eq.$enc,license_key.eq.$enc)&select=*&limit=1"
            val req = baseHeaders(Request.Builder().url(url).get(), deviceId).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SupabaseResult(false, message = "Recovery failed (HTTP ${resp.code})")
                }
                val arr = JSONArray(resp.body?.string() ?: "[]")
                if (arr.length() == 0) {
                    return@withContext SupabaseResult(false, message = "No matching license found for '$query'.")
                }
                val obj = arr.getJSONObject(0)
                SupabaseResult(true, data = parseLicense(obj, deviceId), message = "License restored successfully.")
            }
        } catch (e: Exception) {
            SupabaseResult(false, message = "Could not reach Supabase. Please try again.")
        }
    }

    suspend fun registerTrialRecord(deviceId: String, trialStartMillis: Long): SupabaseResult<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext SupabaseResult(false, message = "Offline trial started locally.")
        try {
            val payload = JSONObject().apply {
                put("device_id", deviceId)
                put("plan_status", "trial")
                put("trial_start", formatIsoUtc(trialStartMillis))
                put("approved_by_admin", false)
            }
            val url = "$baseUrl/rest/v1/licenses"
            val req = baseHeaders(
                Request.Builder().url(url)
                    .addHeader("Prefer", "resolution=merge-duplicates")
                    .post(payload.toString().toRequestBody(jsonType)),
                deviceId
            ).build()
            http.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) SupabaseResult(true, Unit, "Trial registered.")
                else SupabaseResult(false, message = "Trial saved locally (HTTP ${resp.code}).")
            }
        } catch (_: Exception) {
            SupabaseResult(false, message = "Trial saved locally.")
        }
    }

    suspend fun syncSavedProfile(deviceId: String, profile: SavedProfile): SupabaseResult<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext SupabaseResult(false, message = "Saved locally. Configure Supabase to sync to cloud.")
        }
        try {
            val payload = JSONObject().apply {
                put("device_id", deviceId)
                put("client_profile_id", profile.id)
                put("name", profile.name)
                put("gender", profile.gender.id)
                put("birth_date", "%04d-%02d-%02d".format(profile.year, profile.month, profile.day))
                put("birth_time", "%02d:%02d".format(profile.hour, profile.minute))
                put("place_name", profile.placeName)
                put("latitude", profile.latitude)
                put("longitude", profile.longitude)
                put("timezone_offset", profile.timezoneOffset)
                put("ayanamsha", profile.ayanamshaId)
            }
            val url = "$baseUrl/rest/v1/saved_kundlis"
            val req = baseHeaders(
                Request.Builder().url(url)
                    .addHeader("Prefer", "resolution=merge-duplicates")
                    .post(payload.toString().toRequestBody(jsonType)),
                deviceId
            ).build()
            http.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) SupabaseResult(true, Unit, "Synced to Supabase.")
                else SupabaseResult(false, message = "Sync failed (HTTP ${resp.code}).")
            }
        } catch (_: Exception) {
            SupabaseResult(false, message = "Offline: profile remains safely stored on device.")
        }
    }

    suspend fun adminFetchLicenses(deviceId: String): SupabaseResult<List<AdminLicenseRecord>> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext SupabaseResult(false, data = emptyList(), message = "Supabase not configured.")
        }
        try {
            val url = "$baseUrl/rest/v1/licenses?select=*&order=created_at.desc&limit=30"
            val req = baseHeaders(Request.Builder().url(url).get(), deviceId).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SupabaseResult(false, message = "Admin fetch HTTP ${resp.code}")
                }
                val arr = JSONArray(resp.body?.string() ?: "[]")
                val records = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    AdminLicenseRecord(
                        deviceId = o.optString("device_id"),
                        userName = o.optString("user_name", "—"),
                        userPhone = o.optString("user_phone", "—"),
                        planStatus = o.optString("plan_status", "free"),
                        approvedByAdmin = o.optBoolean("approved_by_admin", false),
                        licenseKey = o.optString("license_key", "—"),
                        expiresAt = o.optString("expires_at", "—").take(10)
                    )
                }
                SupabaseResult(true, records, "Loaded ${records.size} license records.")
            }
        } catch (_: Exception) {
            SupabaseResult(false, message = "Unable to connect to Supabase.")
        }
    }

    private fun parseLicense(obj: JSONObject, fallbackDeviceId: String): LicenseState {
        val statusStr = obj.optString("plan_status", "free")
        val status = PlanStatus.entries.firstOrNull { it.id == statusStr } ?: PlanStatus.FREE
        val trialStr = obj.optString("trial_start", "")
        val expStr = obj.optString("expires_at", "")
        val trialMs = parseIsoMillis(trialStr)
        val expMs = parseIsoMillis(expStr)
        return LicenseState(
            deviceId = obj.optString("device_id", fallbackDeviceId),
            planStatus = status,
            trialStartMillis = trialMs,
            expiresAtMillis = expMs,
            userPhone = obj.optString("user_phone", ""),
            licenseKey = obj.optString("license_key", ""),
            approvedByAdmin = obj.optBoolean("approved_by_admin", false),
            isSynced = true,
            statusMessage = "Synced"
        )
    }

    private fun formatIsoUtc(epochMillis: Long): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
        sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return sdf.format(java.util.Date(epochMillis))
    }

    private fun parseIsoMillis(iso: String): Long {
        if (iso.isBlank() || iso == "null") return 0L
        val clean = iso.replace(Regex("\\.\\d+"), "").replace("+00:00", "Z")
        return runCatching {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            sdf.parse(clean)?.time ?: 0L
        }.getOrDefault(0L)
    }
}

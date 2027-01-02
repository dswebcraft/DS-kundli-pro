package com.example.ui.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cities.IndianCities
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.ProfileRepository
import com.example.data.model.AdminLicenseRecord
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.ChartDivision
import com.example.data.model.ChartStyle
import com.example.data.model.CityLocation
import com.example.data.model.Gender
import com.example.data.model.KundliResult
import com.example.data.model.LicenseState
import com.example.data.model.LifeSummaryReport
import com.example.data.model.MilanResult
import com.example.data.model.PanchangResult
import com.example.data.model.PanditBranding
import com.example.data.model.PdfReportMode
import com.example.data.model.PlanStatus
import com.example.data.model.RashifalEntry
import com.example.data.model.RelationshipTag
import com.example.data.model.SavedProfile
import com.example.data.remote.SupabaseClient
import com.example.domain.astrology.DashaAndPanchangEngine
import com.example.domain.astrology.KundliMilanEngine
import com.example.domain.astrology.LifeSummaryEngine
import com.example.domain.astrology.VedicMathEngine
import com.example.notifications.ReminderReceiver
import com.example.pdf.PdfReportGenerator
import com.example.widget.PanchangAppWidget
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class MainUiState(
    val selectedTab: Int = 0,
    val themeMode: AppThemeMode = AppThemeMode.SAFFRON_LIGHT,
    val language: AppLanguage = AppLanguage.EN,
    val ayanamsha: AyanamshaType = AyanamshaType.LAHIRI,
    val selectedCity: CityLocation = IndianCities.all.first { it.name == "Lucknow" },
    val panchang: PanchangResult? = null,
    val rashifal: List<RashifalEntry> = emptyList(),
    val selectedRashiIndex: Int = 0,
    val kundliInput: BirthDetails = BirthDetails(),
    val kundliResult: KundliResult? = null,
    val lifeSummary: LifeSummaryReport? = null,
    val chartStyle: ChartStyle = ChartStyle.NORTH,
    val chartDivision: ChartDivision = ChartDivision.D1_LAGNA,
    val kundliSubTab: Int = 0, // 0=Summary, 1=Charts, 2=Planets, 3=Dasha, 4=Gochar
    val boyInput: BirthDetails = BirthDetails(
        name = "Rohan Verma",
        gender = Gender.MALE,
        year = 1994, month = 5, day = 12, hour = 9, minute = 15,
        stateName = "Uttar Pradesh",
        placeName = "Varanasi, Uttar Pradesh", latitude = 25.3176, longitude = 82.9739, timezoneOffset = 5.5
    ),
    val girlInput: BirthDetails = BirthDetails(
        name = "Ananya Joshi",
        gender = Gender.FEMALE,
        year = 1996, month = 11, day = 23, hour = 14, minute = 40,
        stateName = "Maharashtra",
        placeName = "Pune, Maharashtra", latitude = 18.5204, longitude = 73.8567, timezoneOffset = 5.5
    ),
    val milanResult: MilanResult? = null,
    val license: LicenseState = LicenseState(deviceId = "DSK-INIT"),
    val panditBranding: PanditBranding = PanditBranding(),
    val bilingualPdf: Boolean = true,
    val dailyReminderEnabled: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 6,
    val largeFontMode: Boolean = false,
    val appLockEnabled: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val hasAppLockPin: Boolean = false,
    val malaCount: Int = 0,
    val malaRounds: Int = 0,
    val dailyChecklistChecked: Set<Int> = emptySet(),
    val isSupabaseConfigured: Boolean = false,
    val upiId: String = "dswebcraft@upi",
    val adminPin: String = "7007",
    val adminRecords: List<AdminLicenseRecord> = emptyList(),
    val adminStatusMessage: String = "",
    val isBusy: Boolean = false,
    val statusBanner: String? = null,
    val lastGeneratedPdf: File? = null,
    val lastPdfSubject: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val supabase = SupabaseClient()
    private val db = AppDatabase.getInstance(application)
    private val profileRepo = ProfileRepository(db.savedProfileDao())

    val savedProfiles: StateFlow<List<SavedProfile>> = profileRepo.profiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val initialCity = IndianCities.all.firstOrNull { it.name == prefs.defaultCityName }
            ?: IndianCities.all.firstOrNull { it.name == "Lucknow" } ?: IndianCities.all.first()
        val initialLang = prefs.language
        val initialTheme = prefs.themeMode
        val initialAyan = prefs.ayanamsha
        val initialLicense = prefs.loadLicenseState()

        val panchang = DashaAndPanchangEngine.calculatePanchang(initialCity, initialAyan)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        val defaultKundli = VedicMathEngine.calculateKundli(BirthDetails(), initialAyan)
        val defaultSummary = LifeSummaryEngine.generate(defaultKundli, initialLang)
        val defaultMilan = KundliMilanEngine.calculateMilan(
            _uiState.value.boyInput, _uiState.value.girlInput, initialAyan
        )

        _uiState.update {
            it.copy(
                themeMode = initialTheme,
                language = initialLang,
                ayanamsha = initialAyan,
                selectedCity = initialCity,
                panchang = panchang,
                rashifal = rashifal,
                selectedRashiIndex = panchang.moonRashiIndex,
                kundliResult = defaultKundli,
                lifeSummary = defaultSummary,
                milanResult = defaultMilan,
                chartStyle = prefs.chartStyle,
                license = initialLicense,
                panditBranding = prefs.loadPanditBranding(),
                bilingualPdf = prefs.bilingualPdf,
                dailyReminderEnabled = prefs.dailyReminderEnabled,
                quietHoursEnabled = prefs.quietHoursEnabled,
                quietStartHour = prefs.quietStartHour,
                quietEndHour = prefs.quietEndHour,
                largeFontMode = prefs.largeFontMode,
                appLockEnabled = prefs.appLockEnabled && prefs.hasAppLockPin,
                biometricLockEnabled = prefs.biometricLockEnabled,
                hasAppLockPin = prefs.hasAppLockPin,
                malaCount = prefs.malaCount,
                malaRounds = prefs.malaTotalRounds,
                dailyChecklistChecked = prefs.getDailyChecklist(panchang.dateLabel),
                isSupabaseConfigured = supabase.isConfigured,
                upiId = supabase.upiId,
                adminPin = supabase.adminPin
            )
        }

        if (supabase.isConfigured) refreshLicenseFromCloud()
    }

    fun selectTab(index: Int) = _uiState.update { it.copy(selectedTab = index) }

    fun setTheme(mode: AppThemeMode) {
        prefs.themeMode = mode
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.language = lang
        val kundli = _uiState.value.kundliResult
        val summary = kundli?.let { LifeSummaryEngine.generate(it, lang) }
        _uiState.update { it.copy(language = lang, lifeSummary = summary) }
    }

    fun setAyanamsha(type: AyanamshaType) {
        prefs.ayanamsha = type
        val state = _uiState.value
        val panchang = DashaAndPanchangEngine.calculatePanchang(state.selectedCity, type)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        val kundli = VedicMathEngine.calculateKundli(state.kundliInput, type)
        val summary = LifeSummaryEngine.generate(kundli, state.language)
        val milan = KundliMilanEngine.calculateMilan(state.boyInput, state.girlInput, type)
        _uiState.update {
            it.copy(
                ayanamsha = type, panchang = panchang, rashifal = rashifal,
                kundliResult = kundli, lifeSummary = summary, milanResult = milan
            )
        }
    }

    fun setPanchangCity(city: CityLocation) {
        prefs.defaultCityName = city.name
        val panchang = DashaAndPanchangEngine.calculatePanchang(city, _uiState.value.ayanamsha)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        _uiState.update { it.copy(selectedCity = city, panchang = panchang, rashifal = rashifal) }
    }

    fun selectRashifal(rashiIndex: Int) {
        val safe = rashiIndex.coerceIn(0, 11)
        prefs.selectedRashiPref = safe
        _uiState.update { it.copy(selectedRashiIndex = safe) }
    }

    fun toggleDailyRemedy(index: Int) {
        val dateKey = _uiState.value.panchang?.dateLabel ?: return
        val next = _uiState.value.dailyChecklistChecked.toMutableSet()
        if (!next.add(index)) next.remove(index)
        prefs.setDailyChecklist(dateKey, next)
        _uiState.update { it.copy(dailyChecklistChecked = next) }
    }

    fun tapMalaBead() {
        val cur = _uiState.value.malaCount + 1
        var rounds = _uiState.value.malaRounds
        val nextCount = if (cur >= 108) {
            rounds += 1
            toast("108 Mala complete! Total rounds: $rounds")
            0
        } else cur
        prefs.malaCount = nextCount
        prefs.malaTotalRounds = rounds
        _uiState.update { it.copy(malaCount = nextCount, malaRounds = rounds) }
    }

    fun resetMala() {
        prefs.malaCount = 0
        _uiState.update { it.copy(malaCount = 0) }
    }

    fun updateKundliInput(details: BirthDetails) {
        _uiState.update { it.copy(kundliInput = details) }
    }

    fun generateKundli() {
        val state = _uiState.value
        viewModelScope.launch {
            val (result, summary) = withContext(Dispatchers.Default) {
                val k = VedicMathEngine.calculateKundli(state.kundliInput, state.ayanamsha)
                k to LifeSummaryEngine.generate(k, state.language)
            }
            _uiState.update { it.copy(kundliResult = result, lifeSummary = summary, kundliSubTab = 0) }
        }
    }

    fun generatePrashnaKundli() {
        val state = _uiState.value
        val now = Calendar.getInstance()
        val city = state.selectedCity
        val pDetails = BirthDetails(
            name = "Prashna (${now.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(now.get(Calendar.MINUTE))})",
            gender = Gender.OTHER,
            year = now.get(Calendar.YEAR),
            month = now.get(Calendar.MONTH) + 1,
            day = now.get(Calendar.DAY_OF_MONTH),
            hour = now.get(Calendar.HOUR_OF_DAY),
            minute = now.get(Calendar.MINUTE),
            stateName = city.state,
            placeName = "${city.name}, ${city.state}",
            latitude = city.latitude,
            longitude = city.longitude,
            timezoneOffset = city.timezoneOffset
        )
        viewModelScope.launch {
            val (k, s) = withContext(Dispatchers.Default) {
                val raw = VedicMathEngine.calculateKundli(pDetails, state.ayanamsha).copy(isPrashna = true)
                raw to LifeSummaryEngine.generate(raw, state.language)
            }
            _uiState.update {
                it.copy(kundliInput = pDetails, kundliResult = k, lifeSummary = s, kundliSubTab = 0)
            }
            toast("Prashna Kundli cast for current moment!")
        }
    }

    fun setChartStyle(style: ChartStyle) {
        prefs.chartStyle = style
        _uiState.update { it.copy(chartStyle = style) }
    }
    fun setChartDivision(division: ChartDivision) = _uiState.update { it.copy(chartDivision = division) }
    fun setKundliSubTab(tab: Int) = _uiState.update { it.copy(kundliSubTab = tab) }

    fun loadSampleKundli() {
        val sample = BirthDetails(
            name = "Arjun Sharma (Demo)",
            gender = Gender.MALE,
            year = 1995, month = 8, day = 15, hour = 10, minute = 30,
            stateName = "Uttar Pradesh",
            placeName = "Lucknow, Uttar Pradesh",
            latitude = 26.8467,
            longitude = 80.9462,
            timezoneOffset = 5.5
        )
        viewModelScope.launch {
            val (k, s) = withContext(Dispatchers.Default) {
                val res = VedicMathEngine.calculateKundli(sample, _uiState.value.ayanamsha)
                res to LifeSummaryEngine.generate(res, _uiState.value.language)
            }
            _uiState.update { it.copy(kundliInput = sample, kundliResult = k, lifeSummary = s, kundliSubTab = 0) }
            toast("Sample Kundli loaded — explore Summary, Charts & PDF!")
        }
    }

    fun saveCurrentProfile(tag: RelationshipTag = RelationshipTag.SELF) {
        val state = _uiState.value
        val d = state.kundliInput
        if (d.name.isBlank()) {
            toast("Please enter a name before saving.")
            return
        }
        val profile = SavedProfile(
            id = UUID.randomUUID().toString(),
            name = d.name.trim(),
            gender = d.gender,
            year = d.year, month = d.month, day = d.day, hour = d.hour, minute = d.minute,
            stateName = d.stateName, placeName = d.placeName,
            latitude = d.latitude, longitude = d.longitude, timezoneOffset = d.timezoneOffset,
            ayanamshaId = state.ayanamsha.id,
            createdAt = System.currentTimeMillis(),
            relationshipTag = tag
        )
        viewModelScope.launch {
            profileRepo.save(profile)
            toast("Saved '${profile.name}' (${tag.label}).")
            if (supabase.isConfigured) {
                val res = supabase.syncSavedProfile(state.license.deviceId, profile)
                if (res.ok) profileRepo.markSynced(profile.id, true)
            }
        }
    }

    fun loadSavedProfile(profile: SavedProfile) {
        val ayan = AyanamshaType.entries.firstOrNull { it.id == profile.ayanamshaId } ?: _uiState.value.ayanamsha
        val details = profile.toBirthDetails()
        viewModelScope.launch {
            val (k, s) = withContext(Dispatchers.Default) {
                val res = VedicMathEngine.calculateKundli(details, ayan)
                res to LifeSummaryEngine.generate(res, _uiState.value.language)
            }
            _uiState.update {
                it.copy(kundliInput = details, ayanamsha = ayan, kundliResult = k, lifeSummary = s, selectedTab = 1, kundliSubTab = 0)
            }
        }
    }

    fun useProfileInMilan(profile: SavedProfile, asBoy: Boolean) {
        val d = profile.toBirthDetails()
        val state = _uiState.value
        val boy = if (asBoy) d else state.boyInput
        val girl = if (asBoy) state.girlInput else d
        val res = KundliMilanEngine.calculateMilan(boy, girl, state.ayanamsha)
        _uiState.update { it.copy(boyInput = boy, girlInput = girl, milanResult = res, selectedTab = 2) }
        toast("Loaded ${profile.name} into Milan.")
    }

    fun deleteSavedProfile(id: String) {
        viewModelScope.launch { profileRepo.delete(id); toast("Profile removed.") }
    }

    fun updateProfileNotes(id: String, notes: String) {
        viewModelScope.launch {
            profileRepo.updateNotes(id, notes)
            toast("Consultation notes saved!")
        }
    }

    fun updateClientLog(id: String, notes: String, feeStatus: String, feeAmount: String, followUpDate: String) {
        viewModelScope.launch {
            profileRepo.updateClientLog(id, notes, feeStatus, feeAmount, followUpDate)
            toast("Notes & fee tracker updated!")
        }
    }

    fun setLargeFontMode(enabled: Boolean) {
        prefs.largeFontMode = enabled
        _uiState.update { it.copy(largeFontMode = enabled) }
        toast(if (enabled) "Large Text / Easy Read Mode ON" else "Standard text size restored.")
    }

    fun setQuietHours(enabled: Boolean, startHour: Int, endHour: Int) {
        prefs.quietHoursEnabled = enabled
        prefs.quietStartHour = startHour
        prefs.quietEndHour = endHour
        _uiState.update { it.copy(quietHoursEnabled = enabled, quietStartHour = startHour, quietEndHour = endHour) }
        toast(if (enabled) "Quiet hours saved (${startHour}:00–${endHour}:00)." else "Quiet hours turned off.")
    }

    fun refreshHomeWidget() {
        PanchangAppWidget.requestRefresh(getApplication())
        toast("Home Panchang widget refresh requested!")
    }

    fun clearLastPdf() {
        _uiState.update { it.copy(lastGeneratedPdf = null, lastPdfSubject = "") }
    }

    fun setAppLockPin(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            toast("Please enter a valid 4-digit PIN.")
            return
        }
        prefs.setAppLockPin(pin)
        prefs.appLockEnabled = true
        _uiState.update { it.copy(appLockEnabled = true, hasAppLockPin = true) }
        toast("App Lock 4-digit PIN enabled!")
    }

    fun disableAppLock() {
        prefs.appLockEnabled = false
        prefs.biometricLockEnabled = false
        _uiState.update { it.copy(appLockEnabled = false, biometricLockEnabled = false) }
        toast("App Lock turned off.")
    }

    fun setBiometricLock(enabled: Boolean) {
        prefs.biometricLockEnabled = enabled
        _uiState.update { it.copy(biometricLockEnabled = enabled) }
    }

    fun verifyPin(rawPin: String): Boolean = prefs.verifyAppLockPin(rawPin)

    fun syncProfileToCloud(profile: SavedProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = supabase.syncSavedProfile(_uiState.value.license.deviceId, profile)
            if (res.ok) profileRepo.markSynced(profile.id, true)
            _uiState.update { it.copy(isBusy = false) }
            toast(res.message)
        }
    }

    fun buildBackupJson(): String {
        val arr = JSONArray()
        savedProfiles.value.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id); put("name", p.name); put("gender", p.gender.id)
                put("year", p.year); put("month", p.month); put("day", p.day)
                put("hour", p.hour); put("minute", p.minute)
                put("stateName", p.stateName); put("placeName", p.placeName)
                put("latitude", p.latitude); put("longitude", p.longitude)
                put("timezoneOffset", p.timezoneOffset); put("ayanamshaId", p.ayanamshaId)
                put("createdAt", p.createdAt); put("relationshipTag", p.relationshipTag.id)
                put("notes", p.notes)
                put("feeStatus", p.feeStatus)
                put("feeAmount", p.feeAmount)
                put("followUpDate", p.followUpDate)
            })
        }
        return JSONObject().put("app", "DS Kundli Pro").put("version", 4).put("profiles", arr).toString(2)
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            runCatching {
                val root = JSONObject(json)
                val arr = root.getJSONArray("profiles")
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    SavedProfile(
                        id = o.optString("id", UUID.randomUUID().toString()),
                        name = o.optString("name", "Profile"),
                        gender = Gender.entries.firstOrNull { it.id == o.optString("gender") } ?: Gender.MALE,
                        year = o.optInt("year", 1995), month = o.optInt("month", 1), day = o.optInt("day", 1),
                        hour = o.optInt("hour", 10), minute = o.optInt("minute", 0),
                        stateName = o.optString("stateName", "Uttar Pradesh"),
                        placeName = o.optString("placeName", "Lucknow, Uttar Pradesh"),
                        latitude = o.optDouble("latitude", 26.8467),
                        longitude = o.optDouble("longitude", 80.9462),
                        timezoneOffset = o.optDouble("timezoneOffset", 5.5),
                        ayanamshaId = o.optString("ayanamshaId", "lahiri"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        relationshipTag = RelationshipTag.entries.firstOrNull { it.id == o.optString("relationshipTag") } ?: RelationshipTag.SELF,
                        notes = o.optString("notes", ""),
                        feeStatus = o.optString("feeStatus", "Pending"),
                        feeAmount = o.optString("feeAmount", ""),
                        followUpDate = o.optString("followUpDate", "")
                    )
                }
                profileRepo.saveAll(list)
                list.size
            }.onSuccess { count -> toast("Restored $count profile(s) from backup!") }
                .onFailure { toast("Invalid backup JSON file.") }
        }
    }

    fun updateBoyInput(details: BirthDetails) = _uiState.update { it.copy(boyInput = details) }
    fun updateGirlInput(details: BirthDetails) = _uiState.update { it.copy(girlInput = details) }

    fun calculateMilan() {
        val state = _uiState.value
        viewModelScope.launch {
            val res = withContext(Dispatchers.Default) {
                KundliMilanEngine.calculateMilan(state.boyInput, state.girlInput, state.ayanamsha)
            }
            _uiState.update { it.copy(milanResult = res) }
        }
    }

    fun importQrToMilan(payload: String, asBoy: Boolean): Boolean {
        val decoded = BirthDetails.decodeQrPayload(payload) ?: run {
            toast("Invalid DS Kundli QR code format.")
            return false
        }
        val state = _uiState.value
        val boy = if (asBoy) decoded else state.boyInput
        val girl = if (asBoy) state.girlInput else decoded
        val res = KundliMilanEngine.calculateMilan(boy, girl, state.ayanamsha)
        _uiState.update { it.copy(boyInput = boy, girlInput = girl, milanResult = res) }
        toast("QR imported for ${decoded.name}!")
        return true
    }

    fun setBilingualPdf(enabled: Boolean) {
        prefs.bilingualPdf = enabled
        _uiState.update { it.copy(bilingualPdf = enabled) }
    }

    fun savePanditBranding(branding: PanditBranding) {
        prefs.savePanditBranding(branding)
        _uiState.update { it.copy(panditBranding = branding) }
        toast("PDF branding saved!")
    }

    fun setDailyReminder(enabled: Boolean) {
        prefs.dailyReminderEnabled = enabled
        ReminderReceiver.scheduleDailyRashifal(getApplication(), enabled)
        _uiState.update { it.copy(dailyReminderEnabled = enabled) }
        toast(if (enabled) "Daily 7:00 AM Rashifal alert enabled!" else "Daily alert turned off.")
    }

    fun exportKundliPdf(mode: PdfReportMode = PdfReportMode.FULL_BOOK) {
        val state = _uiState.value
        val kundli = state.kundliResult ?: return
        val summary = state.lifeSummary ?: LifeSummaryEngine.generate(kundli, state.language)
        if (!state.license.isProActive) {
            toast("Start 3-day trial or upgrade to Pro to export PDF.")
            selectTab(4)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateKundliPdf(
                        context = getApplication(),
                        kundli = kundli,
                        summary = summary,
                        lang = state.language,
                        chartStyle = state.chartStyle,
                        bilingual = state.bilingualPdf,
                        panditBranding = state.panditBranding,
                        mode = mode
                    )
                }
            }.onSuccess { file ->
                val subj = "Janam Kundli — ${kundli.details.name}"
                _uiState.update { it.copy(isBusy = false, lastGeneratedPdf = file, lastPdfSubject = subj) }
            }.onFailure {
                _uiState.update { it.copy(isBusy = false) }
                toast("Failed to export PDF: ${it.localizedMessage}")
            }
        }
    }

    fun exportMilanPdf() {
        val state = _uiState.value
        val milan = state.milanResult ?: return
        if (!state.license.isProActive) {
            toast("Start 3-day trial or upgrade to Pro to export PDF.")
            selectTab(4)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateMilanPdf(
                        getApplication(), milan, state.language, state.chartStyle, state.bilingualPdf, state.panditBranding
                    )
                }
            }.onSuccess { file ->
                val subj = "Kundli Milan — ${milan.boyDetails.name} & ${milan.girlDetails.name}"
                _uiState.update { it.copy(isBusy = false, lastGeneratedPdf = file, lastPdfSubject = subj) }
            }.onFailure {
                _uiState.update { it.copy(isBusy = false) }
                toast("Failed to export PDF: ${it.localizedMessage}")
            }
        }
    }

    fun startFreeTrial() {
        val current = _uiState.value.license
        if (current.trialStartMillis > 0L) {
            toast("3-day free trial was already used on this device.")
            return
        }
        val now = System.currentTimeMillis()
        val updated = current.copy(planStatus = PlanStatus.TRIAL, trialStartMillis = now, statusMessage = "3-day Pro trial active!")
        prefs.saveLicenseState(updated)
        _uiState.update { it.copy(license = updated) }
        toast("3-day Pro trial activated!")
        viewModelScope.launch { supabase.registerTrialRecord(current.deviceId, now) }
    }

    fun refreshLicenseFromCloud() {
        viewModelScope.launch {
            val res = supabase.fetchLicenseForDevice(_uiState.value.license.deviceId)
            if (res.ok && res.data != null) {
                prefs.saveLicenseState(res.data)
                _uiState.update { it.copy(license = res.data) }
            }
        }
    }

    fun restorePurchase(phoneOrKey: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = supabase.restoreLicense(_uiState.value.license.deviceId, phoneOrKey)
            if (res.ok && res.data != null) {
                prefs.saveLicenseState(res.data)
                _uiState.update { it.copy(license = res.data, isBusy = false) }
            } else {
                _uiState.update { it.copy(isBusy = false) }
            }
            toast(res.message)
        }
    }

    fun fetchAdminLicenses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = supabase.adminFetchLicenses(_uiState.value.license.deviceId)
            _uiState.update { it.copy(isBusy = false, adminRecords = res.data ?: emptyList(), adminStatusMessage = res.message) }
        }
    }

    private fun toast(msg: String) = Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
}

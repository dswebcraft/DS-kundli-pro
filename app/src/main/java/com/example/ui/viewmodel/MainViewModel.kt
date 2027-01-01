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
import com.example.data.model.MilanResult
import com.example.data.model.PanchangResult
import com.example.data.model.PlanStatus
import com.example.data.model.RashifalEntry
import com.example.data.model.SavedProfile
import com.example.data.remote.SupabaseClient
import com.example.domain.astrology.DashaAndPanchangEngine
import com.example.domain.astrology.KundliMilanEngine
import com.example.domain.astrology.VedicMathEngine
import com.example.pdf.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class MainUiState(
    val selectedTab: Int = 0,
    val themeMode: AppThemeMode = AppThemeMode.SAFFRON_LIGHT,
    val language: AppLanguage = AppLanguage.EN,
    val ayanamsha: AyanamshaType = AyanamshaType.LAHIRI,
    val selectedCity: CityLocation = IndianCities.all.first(),
    val panchang: PanchangResult? = null,
    val rashifal: List<RashifalEntry> = emptyList(),
    val selectedRashiIndex: Int = 0,
    val kundliInput: BirthDetails = BirthDetails(),
    val kundliResult: KundliResult? = null,
    val chartStyle: ChartStyle = ChartStyle.NORTH,
    val chartDivision: ChartDivision = ChartDivision.D1_LAGNA,
    val kundliSubTab: Int = 0,
    val boyInput: BirthDetails = BirthDetails(
        name = "Rohan Verma",
        gender = Gender.MALE,
        year = 1994, month = 5, day = 12, hour = 9, minute = 15,
        placeName = "Jaipur, Rajasthan", latitude = 26.9124, longitude = 75.7873, timezoneOffset = 5.5
    ),
    val girlInput: BirthDetails = BirthDetails(
        name = "Ananya Joshi",
        gender = Gender.FEMALE,
        year = 1996, month = 11, day = 23, hour = 14, minute = 40,
        placeName = "Pune, Maharashtra", latitude = 18.5204, longitude = 73.8567, timezoneOffset = 5.5
    ),
    val milanResult: MilanResult? = null,
    val license: LicenseState = LicenseState(deviceId = "DSK-INIT"),
    val isSupabaseConfigured: Boolean = false,
    val upiId: String = "dswebcraft@upi",
    val adminPin: String = "7007",
    val adminRecords: List<AdminLicenseRecord> = emptyList(),
    val adminStatusMessage: String = "",
    val isBusy: Boolean = false,
    val statusBanner: String? = null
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
            ?: IndianCities.all.first()
        val initialLang = prefs.language
        val initialTheme = prefs.themeMode
        val initialAyan = prefs.ayanamsha
        val initialLicense = prefs.loadLicenseState()

        val panchang = DashaAndPanchangEngine.calculatePanchang(initialCity, initialAyan)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        val defaultKundli = VedicMathEngine.calculateKundli(BirthDetails(), initialAyan)
        val defaultMilan = KundliMilanEngine.calculateMilan(
            _uiState.value.boyInput,
            _uiState.value.girlInput,
            initialAyan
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
                milanResult = defaultMilan,
                license = initialLicense,
                isSupabaseConfigured = supabase.isConfigured,
                upiId = supabase.upiId,
                adminPin = supabase.adminPin
            )
        }

        // Non-blocking remote license check if Supabase is configured
        if (supabase.isConfigured) {
            refreshLicenseFromCloud()
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun setTheme(mode: AppThemeMode) {
        prefs.themeMode = mode
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.language = lang
        _uiState.update { it.copy(language = lang) }
    }

    fun setAyanamsha(type: AyanamshaType) {
        prefs.ayanamsha = type
        val state = _uiState.value
        val panchang = DashaAndPanchangEngine.calculatePanchang(state.selectedCity, type)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        val kundli = VedicMathEngine.calculateKundli(state.kundliInput, type)
        val milan = KundliMilanEngine.calculateMilan(state.boyInput, state.girlInput, type)
        _uiState.update {
            it.copy(
                ayanamsha = type,
                panchang = panchang,
                rashifal = rashifal,
                kundliResult = kundli,
                milanResult = milan
            )
        }
    }

    fun setPanchangCity(city: CityLocation) {
        prefs.defaultCityName = city.name
        val panchang = DashaAndPanchangEngine.calculatePanchang(city, _uiState.value.ayanamsha)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        _uiState.update {
            it.copy(
                selectedCity = city,
                panchang = panchang,
                rashifal = rashifal
            )
        }
    }

    fun selectRashifal(rashiIndex: Int) {
        _uiState.update { it.copy(selectedRashiIndex = rashiIndex.coerceIn(0, 11)) }
    }

    fun updateKundliInput(details: BirthDetails) {
        _uiState.update { it.copy(kundliInput = details) }
    }

    fun generateKundli() {
        val state = _uiState.value
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                VedicMathEngine.calculateKundli(state.kundliInput, state.ayanamsha)
            }
            _uiState.update { it.copy(kundliResult = result, statusBanner = "Kundli calculated (${state.ayanamsha.label})") }
        }
    }

    fun setChartStyle(style: ChartStyle) {
        _uiState.update { it.copy(chartStyle = style) }
    }

    fun setChartDivision(division: ChartDivision) {
        if (division == ChartDivision.D9_NAVAMSHA && !_uiState.value.license.isProActive) {
            _uiState.update { it.copy(chartDivision = division) } // Screen displays Pro gate gracefully
            return
        }
        _uiState.update { it.copy(chartDivision = division) }
    }

    fun setKundliSubTab(tab: Int) {
        _uiState.update { it.copy(kundliSubTab = tab) }
    }

    fun saveCurrentProfile() {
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
            year = d.year,
            month = d.month,
            day = d.day,
            hour = d.hour,
            minute = d.minute,
            placeName = d.placeName,
            latitude = d.latitude,
            longitude = d.longitude,
            timezoneOffset = d.timezoneOffset,
            ayanamshaId = state.ayanamsha.id,
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            profileRepo.save(profile)
            toast("Saved '${profile.name}' offline.")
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
            val kundli = withContext(Dispatchers.Default) {
                VedicMathEngine.calculateKundli(details, ayan)
            }
            _uiState.update {
                it.copy(
                    kundliInput = details,
                    ayanamsha = ayan,
                    kundliResult = kundli,
                    selectedTab = 1,
                    kundliSubTab = 0
                )
            }
        }
    }

    fun deleteSavedProfile(id: String) {
        viewModelScope.launch {
            profileRepo.delete(id)
            toast("Profile removed.")
        }
    }

    fun syncProfileToCloud(profile: SavedProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = supabase.syncSavedProfile(_uiState.value.license.deviceId, profile)
            if (res.ok) profileRepo.markSynced(profile.id, true)
            _uiState.update { it.copy(isBusy = false, statusBanner = res.message) }
            toast(res.message)
        }
    }

    fun updateBoyInput(details: BirthDetails) {
        _uiState.update { it.copy(boyInput = details) }
    }

    fun updateGirlInput(details: BirthDetails) {
        _uiState.update { it.copy(girlInput = details) }
    }

    fun calculateMilan() {
        val state = _uiState.value
        viewModelScope.launch {
            val res = withContext(Dispatchers.Default) {
                KundliMilanEngine.calculateMilan(state.boyInput, state.girlInput, state.ayanamsha)
            }
            _uiState.update { it.copy(milanResult = res) }
        }
    }

    fun exportKundliPdf() {
        val state = _uiState.value
        val kundli = state.kundliResult ?: return
        if (!state.license.isProActive) {
            toast("Start 3-day trial or upgrade to Pro to export PDF.")
            selectTab(4)
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateAndShareKundliPdf(
                        getApplication(),
                        kundli,
                        state.language,
                        state.chartStyle
                    )
                }
            }.onSuccess {
                toast("PDF report generated.")
            }.onFailure {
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
            runCatching {
                withContext(Dispatchers.IO) {
                    PdfReportGenerator.generateAndShareMilanPdf(
                        getApplication(),
                        milan,
                        state.language
                    )
                }
            }.onSuccess {
                toast("Milan PDF report generated.")
            }.onFailure {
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
        val updated = current.copy(
            planStatus = PlanStatus.TRIAL,
            trialStartMillis = now,
            statusMessage = "3-day Pro trial active!"
        )
        prefs.saveLicenseState(updated)
        _uiState.update { it.copy(license = updated, statusBanner = "3-day Pro trial activated!") }
        toast("3-day Pro trial activated!")
        viewModelScope.launch {
            supabase.registerTrialRecord(current.deviceId, now)
        }
    }

    fun refreshLicenseFromCloud() {
        viewModelScope.launch {
            val deviceId = _uiState.value.license.deviceId
            val res = supabase.fetchLicenseForDevice(deviceId)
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
                _uiState.update { it.copy(license = res.data, isBusy = false, statusBanner = res.message) }
            } else {
                _uiState.update { it.copy(isBusy = false, statusBanner = res.message) }
            }
            toast(res.message)
        }
    }

    fun fetchAdminLicenses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val res = supabase.adminFetchLicenses(_uiState.value.license.deviceId)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    adminRecords = res.data ?: emptyList(),
                    adminStatusMessage = res.message
                )
            }
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun toast(msg: String) {
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbTwilight
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.BabyNamesAndRemediesData
import com.example.data.content.VratAndGlossaryData
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.CityLocation
import com.example.data.model.PlanetId
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.SuperAppTool
import com.example.ui.components.SuperAppToolSheet
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState
import com.example.util.AudioTtsHelper
import com.example.util.StatusCardGenerator

@Composable
fun HomePanchangScreen(
    state: MainUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeCycle: (AppThemeMode) -> Unit,
    onCityChange: (CityLocation) -> Unit,
    onSelectRashi: (Int) -> Unit,
    onToggleDailyRemedy: (Int) -> Unit,
    onTapMala: () -> Unit,
    onOpenKundli: () -> Unit,
    onOpenPrashna: () -> Unit = onOpenKundli,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = state.language
    val dsColors = LocalDSColors.current
    val panchang = state.panchang
    var showLangSheet by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showDayChogh by remember { mutableStateOf(true) }
    var showDayHora by remember { mutableStateOf(true) }
    var activeTool by remember { mutableStateOf(SuperAppTool.NONE) }
    var globalQuery by remember { mutableStateOf("") }

    val voiceSearchLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) globalQuery = spoken
        }
    }

    val tts = remember { AudioTtsHelper(context) }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Language & Theme
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.brand_powered_by), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable { showLangSheet = true }.testTag("home_lang_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = "Change language", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(lang.code.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape,
                        modifier = Modifier.clip(CircleShape).clickable {
                            val next = when (state.themeMode) {
                                AppThemeMode.SAFFRON_LIGHT -> AppThemeMode.CLEAN_LIGHT
                                AppThemeMode.CLEAN_LIGHT -> AppThemeMode.MIDNIGHT_DARK
                                AppThemeMode.MIDNIGHT_DARK -> AppThemeMode.SAFFRON_LIGHT
                            }
                            onThemeCycle(next)
                        }.testTag("home_theme_button")
                    ) {
                        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                            val icon = when (state.themeMode) {
                                AppThemeMode.SAFFRON_LIGHT -> Icons.Rounded.Palette
                                AppThemeMode.CLEAN_LIGHT -> Icons.Rounded.LightMode
                                AppThemeMode.MIDNIGHT_DARK -> Icons.Rounded.DarkMode
                            }
                            Icon(icon, contentDescription = "Switch theme", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Smart Global Quick-Action Search Bar (with Mic Voice Shortcut)
        item {
            data class QuickAction(val label: String, val keywords: String, val action: () -> Unit)
            val actions = remember(lang) {
                listOf(
                    QuickAction("Vastu Compass", "vastu compass direction north east", { activeTool = SuperAppTool.VASTU_COMPASS }),
                    QuickAction("Numerology (Ank Jyotish)", "numerology mulank bhagyank lucky number", { activeTool = SuperAppTool.NUMEROLOGY }),
                    QuickAction("Shubh Muhurat 2027", "muhurat marriage griha pravesh vehicle", { activeTool = SuperAppTool.MUHURAT_2027 }),
                    QuickAction("Vrat, Festivals & Samagri", "vrat festival ekadashi diwali navratri samagri grahan", { activeTool = SuperAppTool.FESTIVALS_GRAHAN }),
                    QuickAction("Swapna Phal (Dreams)", "dream swapna sapna", { activeTool = SuperAppTool.SWAPNA_PHAL }),
                    QuickAction("Bhakti & Chalisa", "bhakti chalisa aarti mantra hanuman shiv", { activeTool = SuperAppTool.BHAKTI_READER }),
                    QuickAction("Vrat & Ekadashi Kathas", "katha story satyanarayan ekadashi karwa chauth", { activeTool = SuperAppTool.VRAT_KATHAS }),
                    QuickAction("Rashi & Paya Finder", "rashi paya name naam varna", { activeTool = SuperAppTool.RASHI_PAYA_FINDER }),
                    QuickAction("Glossary (Jyotish Seekhein)", "glossary learn meaning lagna dasha gochar sade sati", { activeTool = SuperAppTool.GLOSSARY }),
                    QuickAction("Pooja Sankalp", "pooja puja sankalp gotra", { activeTool = SuperAppTool.POOJA_SANKALP }),
                    QuickAction("Baby Names", "baby child name naamkaran", { activeTool = SuperAppTool.BABY_NAMES }),
                    QuickAction("Prashna Kundli", "prashna question instant horary", onOpenPrashna),
                    QuickAction("Janam Kundli", "kundli chart birth horoscope", onOpenKundli)
                )
            }
            val matches = remember(globalQuery, actions) {
                val q = globalQuery.trim().lowercase()
                if (q.isEmpty()) emptyList()
                else actions.filter { it.label.lowercase().contains(q) || it.keywords.contains(q) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = globalQuery,
                    onValueChange = { globalQuery = it },
                    placeholder = { Text(LocalizationManager.t(lang, "global_search_hint"), maxLines = 1) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Search Kundli tool")
                                }
                                voiceSearchLauncher.launch(intent)
                            }.onFailure {
                                Toast.makeText(context, "Voice search unavailable", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice search tools", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_global_search_input")
                )
                if (matches.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(matches) { qa ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    globalQuery = ""
                                    qa.action()
                                },
                                label = { Text(qa.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner + Live Choghadiya badge
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_panchang_hero) else null
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(22.dp))) {
                AsyncImage(
                    model = R.drawable.img_panchang_hero, contentDescription = stringResource(R.string.cd_panchang_hero),
                    placeholder = previewPainter, error = previewPainter, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.78f)))))
                if (panchang != null) {
                    // Live "Abhi ka Samay" badge
                    val live = panchang.liveChoghadiya
                    if (live != null) {
                        val badNow = panchang.isNowRahuKaal || !live.isGood
                        Surface(
                            color = if (badNow) Color(0xCC991B1B) else Color(0xCC166534),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        ) {
                            Text(
                                if (panchang.isNowRahuKaal) "LIVE • Rahu Kaal"
                                else "${LocalizationManager.t(lang, "live_now")}: ${LocalizationManager.choghadiyaName(lang, live.typeIndex)}",
                                style = MaterialTheme.typography.labelMedium, color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                        Text(LocalizationManager.t(lang, "home_greeting"), style = MaterialTheme.typography.labelMedium, color = Color(0xFFFFD88D))
                        Text(LocalizationManager.tithiLabel(lang, panchang.tithiNameIndex, panchang.isShuklaPaksha), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text("${LocalizationManager.vaarName(lang, panchang.vaarIndex)} • ${panchang.dateLabel} • ${panchang.cityName}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                    }
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.48f), shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).clip(RoundedCornerShape(20.dp)).clickable { showCityDialog = true }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFFFD88D), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(state.selectedCity.name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
        }

        // Vastu, Bhakti & Super-App Tools Hub
        item {
            Text(LocalizationManager.t(lang, "tools_hub"), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolTile(Icons.Rounded.Explore, LocalizationManager.t(lang, "vastu_compass"), Modifier.weight(1f)) { activeTool = SuperAppTool.VASTU_COMPASS }
                    ToolTile(Icons.Rounded.Calculate, LocalizationManager.t(lang, "numerology"), Modifier.weight(1f)) { activeTool = SuperAppTool.NUMEROLOGY }
                    ToolTile(Icons.Rounded.Schedule, LocalizationManager.t(lang, "muhurat_2027"), Modifier.weight(1f)) { activeTool = SuperAppTool.MUHURAT_2027 }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolTile(Icons.Rounded.CalendarMonth, LocalizationManager.t(lang, "festivals_grahan"), Modifier.weight(1f)) { activeTool = SuperAppTool.FESTIVALS_GRAHAN }
                    ToolTile(Icons.Rounded.NightsStay, LocalizationManager.t(lang, "swapna_phal"), Modifier.weight(1f)) { activeTool = SuperAppTool.SWAPNA_PHAL }
                    ToolTile(Icons.Rounded.MenuBook, LocalizationManager.t(lang, "bhakti_reader"), Modifier.weight(1f)) { activeTool = SuperAppTool.BHAKTI_READER }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolTile(Icons.Rounded.SelfImprovement, LocalizationManager.t(lang, "pooja_sankalp"), Modifier.weight(1f)) { activeTool = SuperAppTool.POOJA_SANKALP }
                    ToolTile(Icons.Rounded.ChildCare, LocalizationManager.t(lang, "baby_names"), Modifier.weight(1f)) { activeTool = SuperAppTool.BABY_NAMES }
                    ToolTile(Icons.Rounded.AutoStories, LocalizationManager.t(lang, "vrat_kathas"), Modifier.weight(1f)) { activeTool = SuperAppTool.VRAT_KATHAS }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToolTile(Icons.Rounded.AutoAwesome, LocalizationManager.t(lang, "rashi_paya_finder"), Modifier.weight(1f)) { activeTool = SuperAppTool.RASHI_PAYA_FINDER }
                    ToolTile(Icons.Rounded.HelpOutline, LocalizationManager.t(lang, "glossary_title"), Modifier.weight(1f)) { activeTool = SuperAppTool.GLOSSARY }
                }
            }
        }

        // Daily Remedy Checklist ("Aaj ke Upay")
        if (panchang != null) {
            item {
                val remedies = remember(panchang.vaarIndex) { BabyNamesAndRemediesData.dailyRemediesForVaar(panchang.vaarIndex) }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${LocalizationManager.t(lang, "aaj_ke_upay")} (${LocalizationManager.vaarName(lang, panchang.vaarIndex)})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        remedies.forEachIndexed { idx, txt ->
                            val checked = idx in state.dailyChecklistChecked
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onToggleDailyRemedy(idx) }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Mark remedy done",
                                    tint = if (checked) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(txt, style = MaterialTheme.typography.bodySmall, color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Disha Shool & Yatra Parihar Daily Travel Card
            item {
                val (avoidDir, parihar) = remember(panchang.vaarIndex) {
                    VratAndGlossaryData.dishaShoolForVaar(panchang.vaarIndex)
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${LocalizationManager.t(lang, "disha_shool")}: Avoid $avoidDir", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            Text("Travel Parihar: $parihar", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Core Panchang Grid
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(LocalizationManager.t(lang, "panchang_title"), style = MaterialTheme.typography.titleLarge)
                            Text(state.ayanamsha.id.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PanchangMiniTile(LocalizationManager.t(lang, "nakshatra"), LocalizationManager.nakshatraName(lang, panchang.nakshatraIndex), Modifier.weight(1f))
                            PanchangMiniTile(LocalizationManager.t(lang, "yoga"), LocalizationManager.yogaName(panchang.yogaIndex), Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PanchangMiniTile(LocalizationManager.t(lang, "karana"), LocalizationManager.karanaName(panchang.karanaIndex), Modifier.weight(1f))
                            PanchangMiniTile(LocalizationManager.t(lang, "rashi"), LocalizationManager.rashiName(lang, panchang.moonRashiIndex), Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SunTile(Icons.Rounded.WbTwilight, LocalizationManager.t(lang, "sunrise"), panchang.sunriseTime, dsColors.goldAccent, Modifier.weight(1f))
                            SunTile(Icons.Rounded.Brightness5, LocalizationManager.t(lang, "sunset"), panchang.sunsetTime, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        }
                        Surface(color = dsColors.challengingContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = dsColors.challenging, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(LocalizationManager.t(lang, "rahu_kaal"), style = MaterialTheme.typography.labelLarge, color = dsColors.challenging)
                                }
                                Text(panchang.rahuKaal, style = MaterialTheme.typography.labelLarge, color = dsColors.challenging)
                            }
                        }
                        Surface(color = dsColors.auspiciousContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = dsColors.auspicious, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(LocalizationManager.t(lang, "abhijit"), style = MaterialTheme.typography.labelLarge, color = dsColors.auspicious)
                                }
                                Text(panchang.abhijitMuhurat, style = MaterialTheme.typography.labelLarge, color = dsColors.auspicious)
                            }
                        }
                    }
                }
            }

            // Choghadiya Section
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = showDayChogh, onClick = { showDayChogh = true }, label = { Text(LocalizationManager.t(lang, "choghadiya_day")) })
                            FilterChip(selected = !showDayChogh, onClick = { showDayChogh = false }, label = { Text(LocalizationManager.t(lang, "choghadiya_night")) })
                        }
                        val slots = if (showDayChogh) panchang.choghadiyaDay else panchang.choghadiyaNight
                        slots.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { slot ->
                                    val bg = if (slot.isGood) dsColors.auspiciousContainer else dsColors.challengingContainer
                                    val fg = if (slot.isGood) dsColors.auspicious else dsColors.challenging
                                    Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(LocalizationManager.choghadiyaName(lang, slot.typeIndex), style = MaterialTheme.typography.titleSmall, color = fg)
                                            Text("${slot.startTime} – ${slot.endTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Planetary Hora Table
            if (panchang.horas.isNotEmpty()) {
                item {
                    val activeHora = panchang.horas.firstOrNull { it.isActive }
                    val displayedHoras = panchang.horas.filter { it.isDay == showDayHora }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, dsColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(LocalizationManager.t(lang, "hora_title"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                if (activeHora != null) {
                                    Surface(color = dsColors.auspiciousContainer, shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            "LIVE: ${LocalizationManager.planetName(lang, activeHora.planet)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = dsColors.auspicious,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (activeHora != null) {
                                Text(
                                    "${activeHora.startTime} – ${activeHora.endTime} • ${activeHora.activityHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = showDayHora, onClick = { showDayHora = true }, label = { Text("Day Hora") })
                                FilterChip(selected = !showDayHora, onClick = { showDayHora = false }, label = { Text("Night Hora") })
                            }
                            displayedHoras.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { slot ->
                                        Surface(
                                            color = if (slot.isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            border = if (slot.isActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    "${LocalizationManager.planetName(lang, slot.planet)}${if (slot.isActive) " ★" else ""}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (slot.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text("${slot.startTime} – ${slot.endTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(slot.activityHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Rashifal + Audio Listen + WhatsApp Status Card Share
        item {
            Text(LocalizationManager.t(lang, "rashifal_title"), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0 until 12).toList()) { rIdx ->
                    val selected = rIdx == state.selectedRashiIndex
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else dsColors.cardBorder),
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { onSelectRashi(rIdx) }
                    ) {
                        Text(LocalizationManager.rashiName(lang, rIdx), style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val entry = state.rashifal.getOrNull(state.selectedRashiIndex)
            if (entry != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(LocalizationManager.rashiName(lang, entry.rashiIndex), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    val rName = LocalizationManager.rashiName(lang, entry.rashiIndex)
                                    tts.speak("$rName. ${LocalizationManager.rashifalTip(lang, entry.tipIndex)}", lang)
                                }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen Rashifal", tint = MaterialTheme.colorScheme.primary)
                                }
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                                    Text("${entry.moodKey} • ${entry.luckScore}%", style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                        }
                        LinearProgressIndicator(progress = { entry.luckScore / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)))
                        Text(LocalizationManager.rashifalTip(lang, entry.tipIndex), style = MaterialTheme.typography.bodyMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${LocalizationManager.t(lang, "lucky_no")}: ${entry.luckyNumber}  •  ${entry.luckyColorKey}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { StatusCardGenerator.shareRashifalCard(context, entry, panchang?.dateLabel ?: "", lang) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Status Card", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        StatusCardGenerator.saveThemeWallpaper(
                                            context = context,
                                            themeMode = state.themeMode,
                                            headline = LocalizationManager.rashiName(lang, entry.rashiIndex),
                                            subtitle = "${panchang?.dateLabel ?: ""} • Lucky ${entry.luckyNumber} (${entry.luckyColorKey})"
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(LocalizationManager.t(lang, "save_wallpaper"), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Open Janam Kundli shortcut
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onOpenKundli() }
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(LocalizationManager.t(lang, "kundli_title"), style = MaterialTheme.typography.titleMedium)
                        Text("Aam Bhasha Summary • D1, Bhav Chalit & D9", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Open →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLangSheet) LanguagePickerSheet(current = lang, onSelect = onLanguageChange, onDismiss = { showLangSheet = false })
    if (showCityDialog) CityPickerDialog(initialState = state.selectedCity.state, onSelect = onCityChange, onDismiss = { showCityDialog = false })
    SuperAppToolSheet(
        tool = activeTool,
        birthDetails = state.kundliInput,
        panchang = panchang,
        lang = lang,
        moonNakshatraIndex = state.kundliResult?.moonNakshatraIndex ?: (panchang?.nakshatraIndex ?: 0),
        moonPada = state.kundliResult?.moonPada ?: 1,
        moonHouseFromLagna = state.kundliResult?.planets?.firstOrNull { it.planet == PlanetId.MOON }?.houseFromLagna ?: 1,
        malaCount = state.malaCount,
        onTapMala = onTapMala,
        onDismiss = { activeTool = SuperAppTool.NONE }
    )
}

@Composable
private fun ToolTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val dsColors = LocalDSColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, dsColors.cardBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun PanchangMiniTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
    }
}

@Composable
private fun SunTile(icon: ImageVector, label: String, time: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(time, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

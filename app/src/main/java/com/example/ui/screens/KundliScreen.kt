package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.ChartDivision
import com.example.data.model.ChartStyle
import com.example.data.model.PdfReportMode
import com.example.data.model.RelationshipTag
import com.example.domain.astrology.VedicMathEngine
import com.example.ui.components.BirthDetailsForm
import com.example.ui.components.KundliChartView
import com.example.ui.components.KundliSummarySection
import com.example.ui.components.PdfExportCustomizerDialog
import com.example.ui.components.ProLockedCard
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KundliScreen(
    state: MainUiState,
    onInputChange: (BirthDetails) -> Unit,
    onAyanamshaChange: (AyanamshaType) -> Unit,
    onGenerate: () -> Unit,
    onPrashna: () -> Unit,
    onLoadSample: () -> Unit,
    onSaveProfile: (RelationshipTag) -> Unit,
    onExportPdf: (PdfReportMode) -> Unit,
    onBilingualPdfChange: (Boolean) -> Unit,
    onChartStyleChange: (ChartStyle) -> Unit,
    onChartDivisionChange: (ChartDivision) -> Unit,
    onSubTabChange: (Int) -> Unit,
    onTapMala: () -> Unit,
    onResetMala: () -> Unit,
    onStartTrial: () -> Unit,
    onOpenProTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dsColors = LocalDSColors.current
    var showForm by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showPdfDialog by remember { mutableStateOf(false) }
    var showChartMenu by remember { mutableStateOf(false) }
    var showKpView by remember { mutableStateOf(false) }
    var expandedDashaIdx by remember { mutableStateOf(-1) }
    val kundli = state.kundliResult
    val summary = state.lifeSummary
    val isPro = state.license.isProActive
    val trialAvail = state.license.trialStartMillis == 0L

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(LocalizationManager.t(lang, "kundli_title"), style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = onPrashna, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Prashna", maxLines = 1)
                    }
                    OutlinedButton(onClick = { showForm = !showForm }, shape = RoundedCornerShape(14.dp)) {
                        Text(if (showForm) "Hide" else "Edit")
                        Icon(if (showForm) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onLoadSample,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sample_kundli_btn")
            ) {
                Text(LocalizationManager.t(lang, "sample_kundli"), maxLines = 1)
            }
        }

        item {
            AnimatedVisibility(visible = showForm) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BirthDetailsForm(details = state.kundliInput, lang = lang, onChange = onInputChange)
                        Text(LocalizationManager.t(lang, "ayanamsha"), style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AyanamshaType.entries.forEach { a ->
                                FilterChip(selected = state.ayanamsha == a, onClick = { onAyanamshaChange(a) }, label = { Text(a.name) })
                            }
                        }
                        Button(
                            onClick = { onGenerate(); showForm = false },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("generate_kundli_btn")
                        ) {
                            Icon(Icons.Rounded.AutoGraph, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(LocalizationManager.t(lang, "generate_kundli"))
                        }
                    }
                }
            }
        }

        if (kundli != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            Text(kundli.details.name, style = MaterialTheme.typography.titleLarge)
                            Text("${kundli.details.dateString()} • ${kundli.details.timeString()} • ${kundli.details.placeName}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Lagna: ${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)} (${VedicMathEngine.formatDegreeDms(kundli.lagnaDegreeInRashi)}) • ${kundli.ayanamshaType.name}",
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { showSaveDialog = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("save_profile_btn")) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(LocalizationManager.t(lang, "save_profile"), maxLines = 1)
                            }
                            Button(onClick = { showPdfDialog = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).testTag("export_kundli_pdf_btn")) {
                                Icon(if (isPro) Icons.Rounded.PictureAsPdf else Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(LocalizationManager.t(lang, "export_pdf"), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 5 Tabs: Summary | Charts | Planets | Dasha | Gochar
            item {
                val tabs = listOf("tab_summary", "tab_charts", "tab_planets", "tab_dasha", "tab_gochar")
                PrimaryScrollableTabRow(selectedTabIndex = state.kundliSubTab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { i, key ->
                        Tab(selected = state.kundliSubTab == i, onClick = { onSubTabChange(i) }, text = { Text(LocalizationManager.t(lang, key), maxLines = 1) })
                    }
                }
            }

            when (state.kundliSubTab) {
                0 -> {
                    item {
                        if (summary != null) {
                            KundliSummarySection(
                                kundli = kundli, summary = summary, lang = lang,
                                themeMode = state.themeMode, chartStyle = state.chartStyle,
                                malaCount = state.malaCount, malaRounds = state.malaRounds,
                                onTapMala = onTapMala, onResetMala = onResetMala
                            )
                        }
                    }
                }
                1 -> {
                    item {
                        val isHi = lang == com.example.data.model.AppLanguage.HI || lang == com.example.data.model.AppLanguage.MR
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item { FilterChip(selected = state.chartStyle == ChartStyle.NORTH, onClick = { onChartStyleChange(ChartStyle.NORTH) }, label = { Text(LocalizationManager.t(lang, "north_indian"), maxLines = 1) }) }
                            item { FilterChip(selected = state.chartStyle == ChartStyle.SOUTH, onClick = { onChartStyleChange(ChartStyle.SOUTH) }, label = { Text(LocalizationManager.t(lang, "south_indian"), maxLines = 1) }) }
                            item { FilterChip(selected = state.chartStyle == ChartStyle.EAST, onClick = { onChartStyleChange(ChartStyle.EAST) }, label = { Text(LocalizationManager.t(lang, "east_indian"), maxLines = 1) }) }
                        }
                        Spacer(Modifier.height(6.dp))

                        val divLabel: (ChartDivision) -> String = { d ->
                            when (d) {
                                ChartDivision.D1_LAGNA -> LocalizationManager.t(lang, "d1_lagna")
                                ChartDivision.MOON -> LocalizationManager.t(lang, "moon_chart")
                                ChartDivision.D9_NAVAMSHA -> "${LocalizationManager.t(lang, "d9_navamsha")}${if (!isPro) " ★" else ""}"
                                ChartDivision.BHAV_CHALIT -> LocalizationManager.t(lang, "bhav_chalit")
                                ChartDivision.D7_SAPTAMSHA -> LocalizationManager.t(lang, "d7_saptamsha")
                                ChartDivision.D10_DASHAMSHA -> LocalizationManager.t(lang, "d10_dashamsha")
                                ChartDivision.D12_DWADASHAMSHA -> LocalizationManager.t(lang, "d12_dwadashamsha")
                            }
                        }
                        val divDesc: (ChartDivision) -> String = { d ->
                            when (d) {
                                ChartDivision.D1_LAGNA -> if (isHi) "मुख्य जन्म कुंडली — शरीर, स्वभाव और पूरे जीवन की रूपरेखा।" else "Core birth chart showing overall personality, body, and life path."
                                ChartDivision.MOON -> if (isHi) "चंद्र कुंडली — मन, भावनाएं और दैनिक मानसिक स्थिति।" else "Mindset chart reflecting emotions, habits, and daily peace."
                                ChartDivision.D9_NAVAMSHA -> if (isHi) "नवांश (D9) — विवाह सुख, जीवनसाथी और ग्रहों की असली ताकत।" else "Marriage, inner dharma, and true planetary strength after age 30."
                                ChartDivision.BHAV_CHALIT -> if (isHi) "भाव चलित — डिग्री के अनुसार ग्रहों का वास्तविक भाव फल।" else "Actual house shifts when planets sit close to sign boundaries."
                                ChartDivision.D7_SAPTAMSHA -> if (isHi) "सप्तांश (D7) — संतान सुख और रचनात्मक वंश विस्तार।" else "Children, progeny blessings, and creative legacy."
                                ChartDivision.D10_DASHAMSHA -> if (isHi) "दशांश (D10) — करियर, नौकरी, व्यापार और समाज में पद-प्रतिष्ठा।" else "Career rise, authority, profession, and public achievements."
                                ChartDivision.D12_DWADASHAMSHA -> if (isHi) "द्वादशांश (D12) — माता-पिता और पूर्वजों के संस्कार व सहयोग।" else "Parents, family roots, lineage blessings, and heritage."
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showChartMenu = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Chart: ${divLabel(state.chartDivision)}", modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.ExpandMore, contentDescription = "Select chart")
                            }
                            DropdownMenu(expanded = showChartMenu, onDismissRequest = { showChartMenu = false }) {
                                ChartDivision.entries.forEach { div ->
                                    DropdownMenuItem(
                                        text = { Text(divLabel(div)) },
                                        onClick = {
                                            onChartDivisionChange(div)
                                            showChartMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))

                        if (state.chartDivision == ChartDivision.D9_NAVAMSHA && !isPro) {
                            ProLockedCard(lang = lang, onUpgradeClick = onOpenProTab, onStartTrialClick = onStartTrial, trialAvailable = trialAvail)
                        } else {
                            val displayPlanets = when (state.chartDivision) {
                                ChartDivision.BHAV_CHALIT -> kundli.planets.map { p ->
                                    val shift = when {
                                        p.degreeInRashi < 4.5 -> -1
                                        p.degreeInRashi > 25.5 -> 1
                                        else -> 0
                                    }
                                    p.copy(rashiIndex = (p.rashiIndex + shift + 12) % 12)
                                }
                                ChartDivision.D7_SAPTAMSHA -> kundli.planets.map { it.copy(rashiIndex = it.d7RashiIndex) }
                                ChartDivision.D10_DASHAMSHA -> kundli.planets.map { it.copy(rashiIndex = it.d10RashiIndex) }
                                ChartDivision.D12_DWADASHAMSHA -> kundli.planets.map { it.copy(rashiIndex = it.d12RashiIndex) }
                                else -> kundli.planets
                            }
                            val lagnaIdx = when (state.chartDivision) {
                                ChartDivision.D1_LAGNA, ChartDivision.BHAV_CHALIT -> kundli.lagnaRashiIndex
                                ChartDivision.MOON -> kundli.moonRashiIndex
                                ChartDivision.D9_NAVAMSHA -> kundli.lagnaNavamshaRashiIndex
                                ChartDivision.D7_SAPTAMSHA -> kundli.lagnaD7RashiIndex
                                ChartDivision.D10_DASHAMSHA -> kundli.lagnaD10RashiIndex
                                ChartDivision.D12_DWADASHAMSHA -> kundli.lagnaD12RashiIndex
                            }
                            KundliChartView(
                                chartStyle = state.chartStyle, lagnaRashiIndex = lagnaIdx,
                                planets = displayPlanets, useNavamsha = state.chartDivision == ChartDivision.D9_NAVAMSHA,
                                lang = lang, centerTitle = divLabel(state.chartDivision)
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(divDesc(state.chartDivision), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        val isHi = lang == com.example.data.model.AppLanguage.HI || lang == com.example.data.model.AppLanguage.MR
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = !showKpView, onClick = { showKpView = false }, label = { Text(LocalizationManager.t(lang, "tab_planets")) })
                            FilterChip(selected = showKpView, onClick = { showKpView = true }, label = { Text(LocalizationManager.t(lang, "tab_kp")) })
                        }
                        Spacer(Modifier.height(8.dp))
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (!showKpView) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        Text(LocalizationManager.t(lang, "planet"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.3f))
                                        Text(LocalizationManager.t(lang, "rashi"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.0f))
                                        Text(LocalizationManager.t(lang, "degree"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.85f))
                                        Text(LocalizationManager.t(lang, "nakshatra"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.2f))
                                        Text("H", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.4f))
                                    }
                                    HorizontalDivider(color = dsColors.cardBorder)
                                    kundli.planets.forEach { p ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1.3f)) {
                                                Text(
                                                    LocalizationManager.planetName(lang, p.planet),
                                                    style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold,
                                                    color = if (p.isRetrograde) dsColors.chartRetroText else MaterialTheme.colorScheme.onSurface
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    if (p.isRetrograde && p.planet != com.example.data.model.PlanetId.RAHU && p.planet != com.example.data.model.PlanetId.KETU) {
                                                        Surface(color = dsColors.goldAccent.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                                            Text(LocalizationManager.t(lang, "vakri_badge"), style = MaterialTheme.typography.labelSmall, color = dsColors.goldAccent, modifier = Modifier.padding(horizontal = 4.dp))
                                                        }
                                                    }
                                                    if (p.isCombust) {
                                                        Surface(color = dsColors.challengingContainer, shape = RoundedCornerShape(4.dp)) {
                                                            Text(LocalizationManager.t(lang, "ast_badge"), style = MaterialTheme.typography.labelSmall, color = dsColors.challenging, modifier = Modifier.padding(horizontal = 4.dp))
                                                        }
                                                    }
                                                }
                                            }
                                            Text(LocalizationManager.rashiName(lang, p.rashiIndex), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.0f))
                                            Text(VedicMathEngine.formatDegreeDms(p.degreeInRashi), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.85f))
                                            Text("${LocalizationManager.nakshatraName(lang, p.nakshatraIndex)}-${p.pada}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                                            Text("${p.houseFromLagna}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.4f))
                                        }
                                        HorizontalDivider(color = dsColors.cardBorder.copy(alpha = 0.4f))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        if (isHi) "Vakri (वक्री): भीतर की गहरी ऊर्जा, दोबारा प्रयास में लाभ। Ast (अस्त): सूर्य के करीब होने से फल धीरे परिपक्व होते हैं।"
                                        else "Vakri (Retrograde): Deep inner energy; rewards second attempts. Ast (Combust): Close to Sun; results mature gradually.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    // KP Sign Lord / Star Lord / Sub Lord Table
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        Text(LocalizationManager.t(lang, "planet"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.2f))
                                        Text("Sign Lord", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                        Text("Star Lord", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                        Text("Sub Lord", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    }
                                    HorizontalDivider(color = dsColors.cardBorder)
                                    kundli.planets.forEach { p ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(LocalizationManager.planetName(lang, p.planet), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.2f))
                                            Text(LocalizationManager.planetName(lang, p.signLord), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                            Text(LocalizationManager.planetName(lang, p.starLord), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                            Text(LocalizationManager.planetName(lang, p.subLord), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = dsColors.goldAccent, modifier = Modifier.weight(1f))
                                        }
                                        HorizontalDivider(color = dsColors.cardBorder.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        // Visual Shadbala Strength Bars
                        if (summary != null) {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, dsColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Text(LocalizationManager.t(lang, "shadbala"), style = MaterialTheme.typography.titleLarge)
                                    summary.shadbala.forEach { s ->
                                        val fg = when (s.status) {
                                            "Strong" -> dsColors.auspicious
                                            "Weak" -> dsColors.challenging
                                            else -> dsColors.goldAccent
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("${LocalizationManager.planetName(lang, s.planet)} (${s.dignityLabel})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                Text("${s.score}% • ${s.status}", style = MaterialTheme.typography.labelSmall, color = fg)
                                            }
                                            LinearProgressIndicator(
                                                progress = { s.score / 100f },
                                                color = fg,
                                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            // Sarvashtakvarga (SAV) 12-House Strength Grid
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, dsColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(LocalizationManager.t(lang, "sav_grid"), style = MaterialTheme.typography.titleMedium)
                                        Text("Total: ${summary.savScores.sum()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    summary.savScores.chunked(4).forEachIndexed { rowIdx, rowPts ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            rowPts.forEachIndexed { colIdx, pts ->
                                                val hNum = rowIdx * 4 + colIdx + 1
                                                val isStrong = pts >= 28
                                                val bg = if (isStrong) dsColors.auspiciousContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                val fg = if (isStrong) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant
                                                Surface(color = bg, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                                    Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("H$hNum", style = MaterialTheme.typography.labelSmall)
                                                        Text("$pts", style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        if (isHi) "हरे रंग वाले भाव (28+ बिंदु) मजबूत हैं और जीवन में तेजी से परिणाम देते हैं।"
                                        else "Houses highlighted in green (28+ points) are strong zones yielding smoother results.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        if (!isPro) {
                            ProLockedCard(lang = lang, onUpgradeClick = onOpenProTab, onStartTrialClick = onStartTrial, trialAvailable = trialAvail)
                        } else {
                            val df = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
                            Text(LocalizationManager.t(lang, "mahadasha"), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            kundli.mahadashas.forEachIndexed { idx, md ->
                                val expanded = expandedDashaIdx == idx
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (md.isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, if (md.isCurrent) MaterialTheme.colorScheme.primary else dsColors.cardBorder),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { expandedDashaIdx = if (expanded) -1 else idx }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text("${LocalizationManager.planetName(lang, md.lord)}${if (md.isCurrent) " • ${LocalizationManager.t(lang, "current")}" else ""}", style = MaterialTheme.typography.titleMedium)
                                                Text("${df.format(Date(md.startEpochMillis))}  →  ${df.format(Date(md.endEpochMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = "Expand antardasha")
                                        }
                                        if (expanded) {
                                            Spacer(Modifier.height(8.dp))
                                            HorizontalDivider(color = dsColors.cardBorder)
                                            Spacer(Modifier.height(6.dp))
                                            md.antardashas.forEach { ad ->
                                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(LocalizationManager.planetName(lang, ad.lord), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                    Text("${df.format(Date(ad.startEpochMillis))} – ${df.format(Date(ad.endEpochMillis))}", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        if (summary != null && summary.gocharImpacts.isNotEmpty()) {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Your Personal Transit Impact", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    summary.gocharImpacts.forEach { gi ->
                                        val bBg = when (gi.badge) {
                                            "Good" -> dsColors.auspiciousContainer
                                            "Caution" -> dsColors.challengingContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                        val bFg = when (gi.badge) {
                                            "Good" -> dsColors.auspicious
                                            "Caution" -> dsColors.challenging
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        Surface(color = bBg.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("${LocalizationManager.planetName(lang, gi.planet)} — ${LocalizationManager.rashiName(lang, gi.transitRashiIndex)} (Moon H${gi.houseFromMoon})", style = MaterialTheme.typography.titleSmall)
                                                    Surface(color = bFg.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                                                        Text(gi.badge, style = MaterialTheme.typography.labelSmall, color = bFg, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                                    }
                                                }
                                                Text(gi.takeaway, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Current Gochar (All Planets)", style = MaterialTheme.typography.titleLarge)
                                HorizontalDivider(color = dsColors.cardBorder)
                                kundli.transits.forEach { tr ->
                                    val badgeColor = when (tr.favorability) { 1 -> dsColors.auspiciousContainer; -1 -> dsColors.challengingContainer; else -> MaterialTheme.colorScheme.surfaceVariant }
                                    val badgeText = when (tr.favorability) { 1 -> dsColors.auspicious; -1 -> dsColors.challenging; else -> MaterialTheme.colorScheme.onSurfaceVariant }
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${LocalizationManager.planetName(lang, tr.planet)}${if (tr.isRetrograde) " (R)" else ""} — ${LocalizationManager.rashiName(lang, tr.rashiIndex)}", style = MaterialTheme.typography.titleSmall)
                                            Text("${VedicMathEngine.formatDegreeDms(tr.degreeInRashi)} • Moon H${tr.houseFromMoon} • Lagna H${tr.houseFromLagna}", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Surface(color = badgeColor, shape = RoundedCornerShape(10.dp)) {
                                            Text(when (tr.favorability) { 1 -> "Favorable"; -1 -> "Caution"; else -> "Neutral" },
                                                style = MaterialTheme.typography.labelSmall, color = badgeText, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showSaveDialog) {
        var pickedTag by remember { mutableStateOf(RelationshipTag.SELF) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Profile Tag") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tag '${state.kundliInput.name}' for quick family filtering:")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RelationshipTag.entries) { t ->
                            FilterChip(selected = pickedTag == t, onClick = { pickedTag = t }, label = { Text(t.label) })
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { onSaveProfile(pickedTag); showSaveDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPdfDialog) {
        PdfExportCustomizerDialog(
            lang = lang,
            bilingual = state.bilingualPdf,
            onBilingualChange = onBilingualPdfChange,
            onDismiss = { showPdfDialog = false },
            onConfirm = { mode ->
                showPdfDialog = false
                onExportPdf(mode)
            }
        )
    }
}

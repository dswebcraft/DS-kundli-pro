package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.content.BabyNamesAndRemediesData
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ChartStyle
import com.example.data.model.KundliResult
import com.example.data.model.LifeSummaryReport
import com.example.domain.astrology.LifeSummaryEngine
import com.example.ui.theme.LocalDSColors
import com.example.util.AudioTtsHelper
import com.example.util.StatusCardGenerator

@Composable
fun KundliSummarySection(
    kundli: KundliResult,
    summary: LifeSummaryReport,
    lang: AppLanguage,
    themeMode: AppThemeMode = AppThemeMode.SAFFRON_LIGHT,
    chartStyle: ChartStyle = ChartStyle.NORTH,
    malaCount: Int,
    malaRounds: Int,
    onTapMala: () -> Unit,
    onResetMala: () -> Unit
) {
    val context = LocalContext.current
    val dsColors = LocalDSColors.current
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember { AudioTtsHelper(context) { speaking -> isSpeaking = speaking } }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }

    var selectedQaKey by remember { mutableStateOf("job") }
    var expandedHouse by remember { mutableStateOf(1) }
    var expandedPlanetIdx by remember { mutableStateOf(0) }
    val qaAnswer = remember(selectedQaKey, kundli, lang) {
        LifeSummaryEngine.answerQuickQuestion(selectedQaKey, kundli, summary, lang)
    }

    val isHi = lang == AppLanguage.HI || lang == AppLanguage.MR
    val fullNarration = remember(summary, lang) {
        "${summary.strengthsText} ${summary.growthDriversText} ${summary.challengesText} ${summary.varshaphal2027}"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // Prashna Guidance Banner
        if (kundli.isPrashna && summary.prashnaGuidance.isNotBlank()) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(LocalizationManager.t(lang, "prashna_kundli"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(summary.prashnaGuidance, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Audio Faladesh (Play/Pause/Stop) + Sade Sati + Varshaphal 2027 + Viral Card/Wallpaper Export
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (summary.isSadeSatiActive) dsColors.challengingContainer else dsColors.auspiciousContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            summary.sadeSatiStatus,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (summary.isSadeSatiActive) dsColors.challenging else dsColors.auspicious,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { if (isSpeaking) tts.stop() else tts.speak(fullNarration, lang) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(if (isSpeaking) Icons.Rounded.Pause else Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSpeaking) LocalizationManager.t(lang, "pause_audio") else LocalizationManager.t(lang, "listen_audio"), maxLines = 1)
                        }
                        IconButton(onClick = { tts.stop() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = LocalizationManager.t(lang, "stop_audio"))
                        }
                    }
                }
                Text(LocalizationManager.t(lang, "varshaphal_title"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(summary.varshaphal2027, style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { StatusCardGenerator.shareKundliSummaryCard(context, kundli, summary, lang, chartStyle) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(LocalizationManager.t(lang, "share_card"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            StatusCardGenerator.saveThemeWallpaper(
                                context, themeMode,
                                LocalizationManager.rashiName(lang, kundli.moonRashiIndex),
                                "${kundli.details.name} • ${LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)}"
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(LocalizationManager.t(lang, "save_wallpaper"), maxLines = 1)
                    }
                }
            }
        }

        // 3 Core Aam Bhasha Cards
        SummaryTextCard(Icons.Rounded.Psychology, LocalizationManager.t(lang, "summary_strengths"), summary.strengthsText, MaterialTheme.colorScheme.primary)
        SummaryTextCard(Icons.Rounded.TrendingUp, LocalizationManager.t(lang, "summary_growth"), summary.growthDriversText, dsColors.auspicious)
        SummaryTextCard(Icons.Rounded.Healing, LocalizationManager.t(lang, "summary_challenges"), summary.challengesText, dsColors.goldAccent)

        // 4 Life Probability Meters
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(LocalizationManager.t(lang, "life_meters"), style = MaterialTheme.typography.titleLarge)
                summary.meters.forEach { m ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.title, style = MaterialTheme.typography.titleSmall)
                            Text("${m.percent}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { m.percent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(m.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // One-Tap Life Q&A Chips (5 questions)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(LocalizationManager.t(lang, "quick_qa_title"), style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = selectedQaKey == "job", onClick = { selectedQaKey = "job" }, label = { Text(if (isHi) "जॉब?" else "Job?", maxLines = 1) }) }
                    item { FilterChip(selected = selectedQaKey == "marriage", onClick = { selectedQaKey = "marriage" }, label = { Text(if (isHi) "शादी?" else "Marriage?", maxLines = 1) }) }
                    item { FilterChip(selected = selectedQaKey == "biz_vs_job", onClick = { selectedQaKey = "biz_vs_job" }, label = { Text(if (isHi) "व्यापार/जॉब?" else "Biz vs Job?", maxLines = 1) }) }
                    item { FilterChip(selected = selectedQaKey == "money", onClick = { selectedQaKey = "money" }, label = { Text(if (isHi) "धन?" else "Money?", maxLines = 1) }) }
                    item { FilterChip(selected = selectedQaKey == "health", onClick = { selectedQaKey = "health" }, label = { Text(if (isHi) "स्वास्थ्य?" else "Health?", maxLines = 1) }) }
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(qaAnswer, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // 12-House (Bhava) Detailed Expandable Analysis
        if (summary.houseReadings.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, dsColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(LocalizationManager.t(lang, "bhava_analysis"), style = MaterialTheme.typography.titleLarge)
                    summary.houseReadings.forEach { hr ->
                        val isExp = expandedHouse == hr.houseNumber
                        Surface(
                            color = if (isExp) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                expandedHouse = if (isExp) -1 else hr.houseNumber
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(hr.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            "${LocalizationManager.rashiName(lang, hr.rashiIndex)} • Lord: ${LocalizationManager.planetName(lang, hr.lord)}",
                                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(if (isExp) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                                }
                                AnimatedVisibility(visible = isExp) {
                                    Text(hr.reading, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Planet-by-Planet Deep Reading (All 9 Planets)
        if (summary.planetReadings.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, dsColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(LocalizationManager.t(lang, "planet_deep_reading"), style = MaterialTheme.typography.titleLarge)
                    summary.planetReadings.forEachIndexed { idx, pr ->
                        val isExp = expandedPlanetIdx == idx
                        Surface(
                            color = if (isExp) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                expandedPlanetIdx = if (isExp) -1 else idx
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(LocalizationManager.planetName(lang, pr.planet), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                            if (pr.isRetrograde) MiniTag(LocalizationManager.t(lang, "vakri_badge"), dsColors.goldAccent)
                                            if (pr.isCombust) MiniTag(LocalizationManager.t(lang, "ast_badge"), dsColors.challenging)
                                        }
                                        Text("H${pr.house} • ${LocalizationManager.rashiName(lang, pr.rashiIndex)} • ${pr.dignity} (${pr.score}%)", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Icon(if (isExp) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                                }
                                AnimatedVisibility(visible = isExp) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        Text(pr.controlsAndStrength, style = MaterialTheme.typography.bodySmall)
                                        Text("✓ ${if (isHi) "फायदा/तरक्की: " else "Positive Support: "}${pr.positiveEffect}", style = MaterialTheme.typography.bodySmall, color = dsColors.auspicious)
                                        Text("• ${if (isHi) "चुनौती व उपाय: " else "Challenge & Remedy: "}${pr.challengeAndRemedy}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Yogas & Doshas Detector
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(LocalizationManager.t(lang, "yogas_doshas"), style = MaterialTheme.typography.titleLarge)
                summary.yogasAndDoshas.forEach { yd ->
                    val bg = if (yd.isDosha && yd.isPresent) dsColors.challengingContainer
                    else if (!yd.isDosha && yd.isPresent) dsColors.auspiciousContainer
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    val fg = if (yd.isDosha && yd.isPresent) dsColors.challenging
                    else if (!yd.isDosha && yd.isPresent) dsColors.auspicious
                    else MaterialTheme.colorScheme.onSurfaceVariant
                    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(yd.title, style = MaterialTheme.typography.titleSmall, color = fg)
                                Text(yd.severityLabel, style = MaterialTheme.typography.labelSmall, color = fg)
                            }
                            Text(yd.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Mangal Dosha Cancellation (Bhang) Check
        val mFg = when (summary.mangalDoshaStatus) {
            "None", "Cancelled" -> dsColors.auspicious
            else -> dsColors.challenging
        }
        val mBg = if (mFg == dsColors.auspicious) dsColors.auspiciousContainer else dsColors.challengingContainer
        Surface(color = mBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizationManager.t(lang, "mangal_bhang_title"), style = MaterialTheme.typography.titleSmall, color = mFg, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    MiniTag(summary.mangalDoshaStatus, mFg)
                }
                Text(summary.mangalDoshaReason, style = MaterialTheme.typography.bodySmall)
            }
        }

        // 10-Year Sade Sati & Dhaiya Timeline (2027–2037)
        if (summary.sadeSatiTimeline.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, dsColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(LocalizationManager.t(lang, "sade_sati_timeline"), style = MaterialTheme.typography.titleLarge)
                    summary.sadeSatiTimeline.forEach { item ->
                        val isCur = item.status == "Current"
                        Surface(
                            color = if (isCur) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.periodLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    MiniTag(item.status, if (isCur) MaterialTheme.colorScheme.primary else dsColors.goldAccent)
                                }
                                Text(item.phaseName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                Text(item.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Expanded Life Timeline (Mahadasha + Antardasha + What to do / What to avoid)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(LocalizationManager.t(lang, "life_timeline"), style = MaterialTheme.typography.titleLarge)
                summary.dashaPhases.forEach { phase ->
                    Surface(
                        color = if (phase.isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(phase.periodTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(phase.dateRange, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (phase.antardashaSummary.isNotBlank()) {
                                Text(phase.antardashaSummary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            }
                            Text("Career: ${phase.careerText}", style = MaterialTheme.typography.bodySmall)
                            Text("Money: ${phase.moneyText}", style = MaterialTheme.typography.bodySmall)
                            Text("Family: ${phase.marriageText}", style = MaterialTheme.typography.bodySmall)
                            Text("Health: ${phase.healthText}", style = MaterialTheme.typography.bodySmall)
                            if (phase.whatToDo.isNotBlank()) {
                                Text("✓ Do: ${phase.whatToDo}", style = MaterialTheme.typography.bodySmall, color = dsColors.auspicious)
                            }
                            if (phase.whatToAvoid.isNotBlank()) {
                                Text("✕ Avoid: ${phase.whatToAvoid}", style = MaterialTheme.typography.bodySmall, color = dsColors.challenging)
                            }
                        }
                    }
                }
            }
        }

        // Lal Kitab Upay
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(LocalizationManager.t(lang, "lal_kitab"), style = MaterialTheme.typography.titleLarge)
                summary.lalKitabUpay.forEach { upay ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = dsColors.goldAccent, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("${LocalizationManager.planetName(lang, upay.planet)} (H${upay.house})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(upay.remedy, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider(color = dsColors.cardBorder.copy(alpha = 0.4f))
                }
            }
        }

        // Lucky Guide + 108-Bead Digital Japa Mala Counter
        val lg = summary.luckyGuide
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(LocalizationManager.t(lang, "lucky_guide"), style = MaterialTheme.typography.titleLarge)
                Text("Lucky Color: ${lg.luckyColor}  •  No: ${lg.luckyNumber}  •  Day: ${lg.luckyDay}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Gemstone: ${lg.gemstone}  •  Rudraksha: ${lg.rudraksha}", style = MaterialTheme.typography.bodySmall)
                Text(lg.gemstoneNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(lg.mantra, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.padding(10.dp), textAlign = TextAlign.Center)
                }
                HorizontalDivider(color = dsColors.cardBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("108 Japa Mala", style = MaterialTheme.typography.titleSmall)
                        Text("Rounds completed: $malaRounds", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onResetMala) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset Mala")
                        }
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable {
                                    vibrateShort(context)
                                    onTapMala()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$malaCount", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        // Baby Names (Naamkaran)
        val syllable = BabyNamesAndRemediesData.syllableFor(kundli.moonNakshatraIndex, kundli.moonPada)
        val suggestedNames = remember(syllable) { BabyNamesAndRemediesData.namesForSyllable(syllable) }
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, dsColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(LocalizationManager.t(lang, "baby_names"), style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Moon Nakshatra: ${LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)} Pada ${kundli.moonPada}  •  Auspicious Syllable: '$syllable'",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                suggestedNames.forEach { n ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${n.name} (${n.gender})", style = MaterialTheme.typography.titleSmall)
                            Text(n.meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Baby Name", "${n.name} - ${n.meaning}"))
                            Toast.makeText(context, "Copied ${n.name}", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ${n.name}", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniTag(label: String, tint: androidx.compose.ui.graphics.Color) {
    Surface(color = tint.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
    }
}

@Composable
private fun SummaryTextCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    text: String,
    tint: androidx.compose.ui.graphics.Color
) {
    val dsColors = LocalDSColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, dsColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            }
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun vibrateShort(context: Context) {
    runCatching {
        val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(22L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(22L)
        }
    }
}

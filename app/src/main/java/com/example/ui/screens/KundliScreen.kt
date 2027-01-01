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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.ChartDivision
import com.example.data.model.ChartStyle
import com.example.domain.astrology.VedicMathEngine
import com.example.ui.components.BirthDetailsForm
import com.example.ui.components.KundliChartView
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
    onSaveProfile: () -> Unit,
    onExportPdf: () -> Unit,
    onChartStyleChange: (ChartStyle) -> Unit,
    onChartDivisionChange: (ChartDivision) -> Unit,
    onSubTabChange: (Int) -> Unit,
    onStartTrial: () -> Unit,
    onOpenProTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dsColors = LocalDSColors.current
    var showForm by remember { mutableStateOf(false) }
    var expandedDashaIdx by remember { mutableStateOf(-1) }
    val kundli = state.kundliResult
    val isPro = state.license.isProActive
    val trialAvail = state.license.trialStartMillis == 0L

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(LocalizationManager.t(lang, "kundli_title"), style = MaterialTheme.typography.headlineMedium)
                OutlinedButton(
                    onClick = { showForm = !showForm },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (showForm) "Hide Form" else "Edit Birth")
                    Spacer(Modifier.width(4.dp))
                    Icon(if (showForm) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Collapsible Birth Details Form
        item {
            AnimatedVisibility(visible = showForm) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BirthDetailsForm(
                            details = state.kundliInput,
                            lang = lang,
                            onChange = onInputChange
                        )
                        Text(LocalizationManager.t(lang, "ayanamsha"), style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AyanamshaType.entries.forEach { a ->
                                FilterChip(
                                    selected = state.ayanamsha == a,
                                    onClick = { onAyanamshaChange(a) },
                                    label = { Text(a.name) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                onGenerate()
                                showForm = false
                            },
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

        // Active Profile Summary Bar + Save/PDF actions
        if (kundli != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(kundli.details.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${kundli.details.dateString()} • ${kundli.details.timeString()} • ${kundli.details.placeName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    "Lagna: ${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)} (${VedicMathEngine.formatDegreeDms(kundli.lagnaDegreeInRashi)}) • ${kundli.ayanamshaType.name}: ${VedicMathEngine.formatDegreeDms(kundli.ayanamshaDegrees)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onSaveProfile,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("save_profile_btn")
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(LocalizationManager.t(lang, "save_profile"), maxLines = 1)
                            }
                            Button(
                                onClick = onExportPdf,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("export_kundli_pdf_btn")
                            ) {
                                Icon(
                                    if (isPro) Icons.Rounded.PictureAsPdf else Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(LocalizationManager.t(lang, "export_pdf"), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Sub Tabs: Charts / Planets / Dasha / Gochar
            item {
                val tabs = listOf("tab_charts", "tab_planets", "tab_dasha", "tab_gochar")
                PrimaryTabRow(selectedTabIndex = state.kundliSubTab) {
                    tabs.forEachIndexed { i, key ->
                        Tab(
                            selected = state.kundliSubTab == i,
                            onClick = { onSubTabChange(i) },
                            text = { Text(LocalizationManager.t(lang, key), maxLines = 1) }
                        )
                    }
                }
            }

            when (state.kundliSubTab) {
                0 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = state.chartStyle == ChartStyle.NORTH,
                                    onClick = { onChartStyleChange(ChartStyle.NORTH) },
                                    label = { Text(LocalizationManager.t(lang, "north_indian")) }
                                )
                                FilterChip(
                                    selected = state.chartStyle == ChartStyle.SOUTH,
                                    onClick = { onChartStyleChange(ChartStyle.SOUTH) },
                                    label = { Text(LocalizationManager.t(lang, "south_indian")) }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = state.chartDivision == ChartDivision.D1_LAGNA,
                                onClick = { onChartDivisionChange(ChartDivision.D1_LAGNA) },
                                label = { Text(LocalizationManager.t(lang, "d1_lagna")) }
                            )
                            FilterChip(
                                selected = state.chartDivision == ChartDivision.MOON,
                                onClick = { onChartDivisionChange(ChartDivision.MOON) },
                                label = { Text(LocalizationManager.t(lang, "moon_chart")) }
                            )
                            FilterChip(
                                selected = state.chartDivision == ChartDivision.D9_NAVAMSHA,
                                onClick = { onChartDivisionChange(ChartDivision.D9_NAVAMSHA) },
                                label = {
                                    Text(
                                        "${LocalizationManager.t(lang, "d9_navamsha")}${if (!isPro) " ★" else ""}"
                                    )
                                }
                            )
                        }
                        Spacer(Modifier.height(10.dp))

                        if (state.chartDivision == ChartDivision.D9_NAVAMSHA && !isPro) {
                            ProLockedCard(
                                lang = lang,
                                onUpgradeClick = onOpenProTab,
                                onStartTrialClick = onStartTrial,
                                trialAvailable = trialAvail
                            )
                        } else {
                            val lagnaIdx = when (state.chartDivision) {
                                ChartDivision.D1_LAGNA -> kundli.lagnaRashiIndex
                                ChartDivision.MOON -> kundli.moonRashiIndex
                                ChartDivision.D9_NAVAMSHA -> kundli.lagnaNavamshaRashiIndex
                            }
                            val title = when (state.chartDivision) {
                                ChartDivision.D1_LAGNA -> LocalizationManager.t(lang, "d1_lagna")
                                ChartDivision.MOON -> LocalizationManager.t(lang, "moon_chart")
                                ChartDivision.D9_NAVAMSHA -> LocalizationManager.t(lang, "d9_navamsha")
                            }
                            KundliChartView(
                                chartStyle = state.chartStyle,
                                lagnaRashiIndex = lagnaIdx,
                                planets = kundli.planets,
                                useNavamsha = state.chartDivision == ChartDivision.D9_NAVAMSHA,
                                lang = lang,
                                centerTitle = title
                            )
                        }
                    }
                }
                1 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                    Text(LocalizationManager.t(lang, "planet"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.2f))
                                    Text(LocalizationManager.t(lang, "rashi"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.1f))
                                    Text(LocalizationManager.t(lang, "degree"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.9f))
                                    Text(LocalizationManager.t(lang, "nakshatra"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.4f))
                                    Text("H", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.45f))
                                }
                                HorizontalDivider(color = dsColors.cardBorder)
                                kundli.planets.forEach { p ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${LocalizationManager.planetName(lang, p.planet)}${if (p.isRetrograde) " (R)" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (p.isRetrograde) dsColors.chartRetroText else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1.2f)
                                        )
                                        Text(LocalizationManager.rashiName(lang, p.rashiIndex), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.1f))
                                        Text(VedicMathEngine.formatDegreeDms(p.degreeInRashi), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.9f))
                                        Text("${LocalizationManager.nakshatraName(lang, p.nakshatraIndex)}-${p.pada}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f))
                                        Text("${p.houseFromLagna}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.45f))
                                    }
                                    HorizontalDivider(color = dsColors.cardBorder.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        if (!isPro) {
                            ProLockedCard(
                                lang = lang,
                                onUpgradeClick = onOpenProTab,
                                onStartTrialClick = onStartTrial,
                                trialAvailable = trialAvail
                            )
                        } else {
                            val df = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
                            Text(LocalizationManager.t(lang, "mahadasha"), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            kundli.mahadashas.forEachIndexed { idx, md ->
                                val expanded = expandedDashaIdx == idx
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (md.isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(1.dp, if (md.isCurrent) MaterialTheme.colorScheme.primary else dsColors.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { expandedDashaIdx = if (expanded) -1 else idx }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    "${LocalizationManager.planetName(lang, md.lord)}${if (md.isCurrent) " • ${LocalizationManager.t(lang, "current")}" else ""}",
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    "${df.format(Date(md.startEpochMillis))}  →  ${df.format(Date(md.endEpochMillis))}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = "Expand antardasha")
                                        }
                                        if (expanded) {
                                            Spacer(Modifier.height(8.dp))
                                            HorizontalDivider(color = dsColors.cardBorder)
                                            Spacer(Modifier.height(6.dp))
                                            Text(LocalizationManager.t(lang, "antardasha"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                            md.antardashas.forEach { ad ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(LocalizationManager.planetName(lang, ad.lord), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                    Text(
                                                        "${df.format(Date(ad.startEpochMillis))} – ${df.format(Date(ad.endEpochMillis))}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Current Gochar (Transits)", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Relative to Moon (${LocalizationManager.rashiName(lang, kundli.moonRashiIndex)}) & Lagna (${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(color = dsColors.cardBorder)
                                kundli.transits.forEach { tr ->
                                    val badgeColor = when (tr.favorability) {
                                        1 -> dsColors.auspiciousContainer
                                        -1 -> dsColors.challengingContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    val badgeTextColor = when (tr.favorability) {
                                        1 -> dsColors.auspicious
                                        -1 -> dsColors.challenging
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val badgeLabel = when (tr.favorability) {
                                        1 -> "Favorable"
                                        -1 -> "Caution"
                                        else -> "Neutral"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${LocalizationManager.planetName(lang, tr.planet)}${if (tr.isRetrograde) " (R)" else ""} — ${LocalizationManager.rashiName(lang, tr.rashiIndex)}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                "${VedicMathEngine.formatDegreeDms(tr.degreeInRashi)} • Moon H${tr.houseFromMoon} • Lagna H${tr.houseFromLagna}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(color = badgeColor, shape = RoundedCornerShape(10.dp)) {
                                            Text(
                                                badgeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = badgeTextColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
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
}

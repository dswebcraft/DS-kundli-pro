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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.CityLocation
import com.example.ui.components.CityPickerDialog
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState

@Composable
fun HomePanchangScreen(
    state: MainUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeCycle: (AppThemeMode) -> Unit,
    onCityChange: (CityLocation) -> Unit,
    onSelectRashi: (Int) -> Unit,
    onOpenKundli: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dsColors = LocalDSColors.current
    val panchang = state.panchang
    var showLangSheet by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showDayChogh by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Quick Language & Theme Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.brand_powered_by),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showLangSheet = true }
                            .testTag("home_lang_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Language,
                                contentDescription = "Change language",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                lang.code.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                val next = when (state.themeMode) {
                                    AppThemeMode.SAFFRON_LIGHT -> AppThemeMode.CLEAN_LIGHT
                                    AppThemeMode.CLEAN_LIGHT -> AppThemeMode.MIDNIGHT_DARK
                                    AppThemeMode.MIDNIGHT_DARK -> AppThemeMode.SAFFRON_LIGHT
                                }
                                onThemeCycle(next)
                            }
                            .testTag("home_theme_button")
                    ) {
                        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                            val icon = when (state.themeMode) {
                                AppThemeMode.SAFFRON_LIGHT -> Icons.Rounded.Palette
                                AppThemeMode.CLEAN_LIGHT -> Icons.Rounded.LightMode
                                AppThemeMode.MIDNIGHT_DARK -> Icons.Rounded.DarkMode
                            }
                            Icon(
                                icon,
                                contentDescription = "Switch theme",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Sunrise Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_panchang_hero) else null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_panchang_hero,
                    contentDescription = stringResource(R.string.cd_panchang_hero),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    if (panchang != null) {
                        Text(
                            LocalizationManager.t(lang, "home_greeting"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFD88D)
                        )
                        Text(
                            LocalizationManager.tithiLabel(lang, panchang.tithiNameIndex, panchang.isShuklaPaksha),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            "${LocalizationManager.vaarName(lang, panchang.vaarIndex)} • ${panchang.dateLabel} • ${panchang.cityName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showCityDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFFFD88D), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(state.selectedCity.name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
        }

        // Core Panchang Grid
        if (panchang != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                LocalizationManager.t(lang, "panchang_title"),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                state.ayanamsha.id.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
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
                        Surface(
                            color = dsColors.challengingContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = dsColors.challenging, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(LocalizationManager.t(lang, "rahu_kaal"), style = MaterialTheme.typography.labelLarge, color = dsColors.challenging)
                                }
                                Text(panchang.rahuKaal, style = MaterialTheme.typography.labelLarge, color = dsColors.challenging)
                            }
                        }
                        Surface(
                            color = dsColors.auspiciousContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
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
                            FilterChip(
                                selected = showDayChogh,
                                onClick = { showDayChogh = true },
                                label = { Text(LocalizationManager.t(lang, "choghadiya_day")) },
                                leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                            FilterChip(
                                selected = !showDayChogh,
                                onClick = { showDayChogh = false },
                                label = { Text(LocalizationManager.t(lang, "choghadiya_night")) },
                                leadingIcon = { Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        val slots = if (showDayChogh) panchang.choghadiyaDay else panchang.choghadiyaNight
                        slots.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { slot ->
                                    val bg = if (slot.isGood) dsColors.auspiciousContainer else dsColors.challengingContainer
                                    val fg = if (slot.isGood) dsColors.auspicious else dsColors.challenging
                                    Surface(
                                        color = bg,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                LocalizationManager.choghadiyaName(lang, slot.typeIndex),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = fg
                                            )
                                            Text(
                                                "${slot.startTime} – ${slot.endTime}",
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

        // Daily Rashifal for all 12 Rashis
        item {
            Text(
                LocalizationManager.t(lang, "rashifal_title"),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0 until 12).toList()) { rIdx ->
                    val selected = rIdx == state.selectedRashiIndex
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else dsColors.cardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectRashi(rIdx) }
                    ) {
                        Text(
                            LocalizationManager.rashiName(lang, rIdx),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val entry = state.rashifal.getOrNull(state.selectedRashiIndex)
            if (entry != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                LocalizationManager.rashiName(lang, entry.rashiIndex),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "${entry.moodKey} • ${entry.luckScore}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { entry.luckScore / 100f },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            LocalizationManager.rashifalTip(lang, entry.tipIndex),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                "${LocalizationManager.t(lang, "lucky_no")}: ${entry.luckyNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "${LocalizationManager.t(lang, "lucky_color")}: ${entry.luckyColorKey}",
                                style = MaterialTheme.typography.labelLarge,
                                color = dsColors.goldAccent
                            )
                        }
                    }
                }
            }
        }

        // Quick CTA to Janam Kundli
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenKundli() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(LocalizationManager.t(lang, "kundli_title"), style = MaterialTheme.typography.titleMedium)
                        Text("D1, Moon & D9 Navamsha Charts", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Open →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLangSheet) {
        LanguagePickerSheet(current = lang, onSelect = onLanguageChange, onDismiss = { showLangSheet = false })
    }
    if (showCityDialog) {
        CityPickerDialog(onSelect = onCityChange, onDismiss = { showCityDialog = false })
    }
}

@Composable
private fun PanchangMiniTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
    }
}

@Composable
private fun SunTile(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, time: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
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

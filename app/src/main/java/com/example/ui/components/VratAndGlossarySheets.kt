package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.VratAndGlossaryData
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalDSColors
import com.example.util.AudioTtsHelper

@Composable
internal fun SamagriChecklistSection(lang: AppLanguage = AppLanguage.EN) {
    val dsColors = LocalDSColors.current
    var selectedFestivalId by remember { mutableStateOf(VratAndGlossaryData.samagriChecklists.first().id) }
    val checklist = remember(selectedFestivalId) {
        VratAndGlossaryData.samagriChecklists.first { it.id == selectedFestivalId }
    }
    val checkedMap = remember { mutableStateMapOf<String, Boolean>() }
    val doneCount = checklist.items.count { checkedMap["${checklist.id}_$it"] == true }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(VratAndGlossaryData.samagriChecklists) { f ->
                FilterChip(
                    selected = f.id == selectedFestivalId,
                    onClick = { selectedFestivalId = f.id },
                    label = { Text(f.festivalTitle, maxLines = 1) }
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(checklist.festivalTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text("$doneCount / ${checklist.items.size} ${LocalizationManager.t(lang, "ready_label")}", style = MaterialTheme.typography.labelSmall, color = dsColors.auspicious)
        }
        LazyColumn(modifier = Modifier.heightIn(max = 310.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(checklist.items) { item ->
                val key = "${checklist.id}_$item"
                val checked = checkedMap[key] == true
                Surface(
                    color = if (checked) dsColors.auspiciousContainer.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable {
                        checkedMap[key] = !checked
                    }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Toggle item",
                            tint = if (checked) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
internal fun VratKathaReaderSheetContent(lang: AppLanguage, onClose: () -> Unit) {
    val context = LocalContext.current
    var selectedId by remember { mutableStateOf(VratAndGlossaryData.vratKathas.first().id) }
    var fontSizeSp by remember { mutableStateOf(16) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember { AudioTtsHelper(context) { speaking -> isSpeaking = speaking } }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }
    val katha = remember(selectedId) { VratAndGlossaryData.vratKathas.first { it.id == selectedId } }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(LocalizationManager.t(lang, "vrat_kathas"), style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(VratAndGlossaryData.vratKathas) { k ->
                FilterChip(
                    selected = k.id == selectedId,
                    onClick = {
                        tts.stop()
                        selectedId = k.id
                    },
                    label = { Text(k.title, maxLines = 1) }
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(katha.subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(13) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease text size")
                }
                IconButton(onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(26) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase text size")
                }
            }
        }
        Surface(
            color = Color(0xFFFFF2DC),
            border = BorderStroke(1.dp, Color(0xFFE0B879)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp)
        ) {
            Text(
                katha.storyText,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 9).sp,
                color = Color(0xFF3E1807),
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { if (isSpeaking) tts.stop() else tts.speak(katha.storyText, lang) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isSpeaking) LocalizationManager.t(lang, "stop_katha") else LocalizationManager.t(lang, "listen_katha"), maxLines = 1)
            }
        }
    }
}

@Composable
internal fun RashiPayaFinderSheetContent(
    lang: AppLanguage,
    moonHouseFromLagna: Int,
    onClose: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    val match = remember(nameInput) { VratAndGlossaryData.quickFindByName(nameInput) }
    val (payaName, payaNote) = remember(moonHouseFromLagna) {
        VratAndGlossaryData.payaForMoonHouse(moonHouseFromLagna)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(LocalizationManager.t(lang, "rashi_paya_finder"), style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
        }
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text(LocalizationManager.t(lang, "enter_first_name")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (match != null) {
            val (rashiIdx, nakIdx, pada, varna) = match
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${LocalizationManager.t(lang, "naam_rashi")}: ${LocalizationManager.rashiName(lang, rashiIdx)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${LocalizationManager.t(lang, "nakshatra")}: ${LocalizationManager.nakshatraName(lang, nakIdx)} (${LocalizationManager.t(lang, "pada")} $pada)", style = MaterialTheme.typography.bodySmall)
                    Text("Varna: $varna", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${LocalizationManager.t(lang, "janma_paya")}: $payaName", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Text(payaNote, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(
            "Tip: Naam Rashi gives quick guidance from your spoken name; for complete marriage/life readings, always prefer your birth-chart Moon Rashi.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun GlossarySheetContent(lang: AppLanguage, onClose: () -> Unit) {
    val isHi = lang == AppLanguage.HI || lang == AppLanguage.MR
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(LocalizationManager.t(lang, "glossary_title"), style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VratAndGlossaryData.glossaryItems) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${item.term}  •  ${item.hindiTerm}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(if (isHi) item.explanationHi else item.explanationEn, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

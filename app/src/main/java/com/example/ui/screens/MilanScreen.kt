package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.model.BirthDetails
import com.example.ui.components.BirthDetailsForm
import com.example.ui.components.ProLockedCard
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState

@Composable
fun MilanScreen(
    state: MainUiState,
    onBoyChange: (BirthDetails) -> Unit,
    onGirlChange: (BirthDetails) -> Unit,
    onCalculate: () -> Unit,
    onExportPdf: () -> Unit,
    onStartTrial: () -> Unit,
    onOpenProTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val dsColors = LocalDSColors.current
    val isPro = state.license.isProActive
    val trialAvail = state.license.trialStartMillis == 0L
    var showInputs by remember { mutableStateOf(false) }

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
                Text(LocalizationManager.t(lang, "milan_title"), style = MaterialTheme.typography.headlineMedium)
                OutlinedButton(
                    onClick = { showInputs = !showInputs },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (showInputs) "Hide" else "Edit Couple")
                    Spacer(Modifier.width(4.dp))
                    Icon(if (showInputs) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Decorative twin lotus illustration
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_milan_lotus) else null
            AsyncImage(
                model = R.drawable.img_milan_lotus,
                contentDescription = stringResource(R.string.cd_milan_lotus),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.2f)
                    .clip(RoundedCornerShape(20.dp))
            )
        }

        if (!isPro) {
            item {
                ProLockedCard(
                    lang = lang,
                    onUpgradeClick = onOpenProTab,
                    onStartTrialClick = onStartTrial,
                    trialAvailable = trialAvail
                )
            }
        } else {
            item {
                AnimatedVisibility(visible = showInputs) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(LocalizationManager.t(lang, "boy_details"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                BirthDetailsForm(details = state.boyInput, lang = lang, showGender = false, onChange = onBoyChange)
                            }
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, dsColors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(LocalizationManager.t(lang, "girl_details"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                BirthDetailsForm(details = state.girlInput, lang = lang, showGender = false, onChange = onGirlChange)
                            }
                        }
                        Button(
                            onClick = {
                                onCalculate()
                                showInputs = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("calculate_milan_btn")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(LocalizationManager.t(lang, "match_btn"))
                        }
                    }
                }
            }

            val milan = state.milanResult
            if (milan != null) {
                // Score Gauge Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            val arcColor = when {
                                milan.totalScore >= 24.0 -> dsColors.auspicious
                                milan.totalScore >= 18.0 -> dsColors.goldAccent
                                else -> dsColors.challenging
                            }
                            Box(modifier = Modifier.size(98.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 10.dp.toPx()
                                    drawArc(trackColor, 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                    val sweep = (milan.totalScore / 36.0 * 360.0).toFloat()
                                    drawArc(arcColor, -90f, sweep, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "${milan.totalScore}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = arcColor
                                    )
                                    Text("/ 36", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    LocalizationManager.verdictLabel(lang, milan.verdictKey),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = arcColor
                                )
                                Text(
                                    "${milan.boyDetails.name} & ${milan.girlDetails.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "${LocalizationManager.rashiName(lang, milan.boyKundli.moonRashiIndex)} • ${LocalizationManager.rashiName(lang, milan.girlKundli.moonRashiIndex)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = onExportPdf,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("export_milan_pdf_btn")
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(LocalizationManager.t(lang, "export_pdf"))
                                }
                            }
                        }
                    }
                }

                // Ashtakoot Breakdown Table
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, dsColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(LocalizationManager.t(lang, "ashtakoot_score"), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Text("Koota", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.3f))
                                Text("Boy", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Text("Girl", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Text("Pts", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.75f))
                            }
                            HorizontalDivider(color = dsColors.cardBorder)
                            milan.kootas.forEach { k ->
                                val ptsColor = when (k.noteKey) {
                                    "good" -> dsColors.auspicious
                                    "avg" -> dsColors.goldAccent
                                    else -> dsColors.challenging
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(LocalizationManager.kootaName(lang, k.key), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                                    Text(k.boyAttr, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    Text(k.girlAttr, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    Text("${k.obtained}/${k.maxScore.toInt()}", style = MaterialTheme.typography.labelLarge, color = ptsColor, modifier = Modifier.weight(0.75f))
                                }
                                HorizontalDivider(color = dsColors.cardBorder.copy(alpha = 0.4f))
                            }
                        }
                    }
                }

                // Mangal Dosha Card
                item {
                    val md = milan.mangalDosha
                    val mdBg = if (md.isCancelled) dsColors.auspiciousContainer else dsColors.challengingContainer
                    val mdFg = if (md.isCancelled) dsColors.auspicious else dsColors.challenging
                    Surface(
                        color = mdBg,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (md.isCancelled) Icons.Rounded.Verified else Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = mdFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(LocalizationManager.t(lang, "mangal_dosha"), style = MaterialTheme.typography.titleMedium, color = mdFg)
                            }
                            Text(
                                "${milan.boyDetails.name}: ${if (md.isBoyManglik) LocalizationManager.t(lang, "manglik") else LocalizationManager.t(lang, "non_manglik")} (Mars H${md.boyHouse})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "${milan.girlDetails.name}: ${if (md.isGirlManglik) LocalizationManager.t(lang, "manglik") else LocalizationManager.t(lang, "non_manglik")} (Mars H${md.girlHouse})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                if (md.isCancelled) LocalizationManager.t(lang, "cancelled") else "Mars placement mismatch — review detailed remedies.",
                                style = MaterialTheme.typography.labelLarge,
                                color = mdFg
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

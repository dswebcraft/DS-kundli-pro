package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.speech.RecognizerIntent
import android.view.Display
import android.view.Surface
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.BabyNamesAndRemediesData
import com.example.data.content.MuhuratAndCalendarData
import com.example.data.content.SwapnaAndBhaktiData
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.BirthDetails
import com.example.data.model.PanchangResult
import com.example.notifications.ReminderReceiver
import com.example.ui.theme.LocalDSColors
import kotlin.math.roundToInt

enum class SuperAppTool {
    NONE, VASTU_COMPASS, NUMEROLOGY, MUHURAT_2027, FESTIVALS_GRAHAN, SWAPNA_PHAL, BHAKTI_READER,
    POOJA_SANKALP, BABY_NAMES, VRAT_KATHAS, RASHI_PAYA_FINDER, GLOSSARY
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAppToolSheet(
    tool: SuperAppTool,
    birthDetails: BirthDetails,
    panchang: PanchangResult? = null,
    lang: AppLanguage = AppLanguage.EN,
    moonNakshatraIndex: Int = 0,
    moonPada: Int = 1,
    moonHouseFromLagna: Int = 1,
    malaCount: Int,
    onTapMala: () -> Unit,
    onDismiss: () -> Unit
) {
    if (tool == SuperAppTool.NONE) return
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            when (tool) {
                SuperAppTool.VASTU_COMPASS -> VastuCompassSheetContent(onDismiss)
                SuperAppTool.NUMEROLOGY -> NumerologySheetContent(birthDetails, onDismiss)
                SuperAppTool.MUHURAT_2027 -> MuhuratSheetContent(onDismiss)
                SuperAppTool.FESTIVALS_GRAHAN -> FestivalsGrahanSheetContent(lang, onDismiss)
                SuperAppTool.SWAPNA_PHAL -> SwapnaPhalSheetContent(onDismiss)
                SuperAppTool.BHAKTI_READER -> BhaktiReaderSheetContent(malaCount, onTapMala, onDismiss)
                SuperAppTool.POOJA_SANKALP -> PoojaSankalpSheetContent(birthDetails, panchang, lang, onDismiss)
                SuperAppTool.BABY_NAMES -> BabyNamesSheetContent(moonNakshatraIndex, moonPada, lang, onDismiss)
                SuperAppTool.VRAT_KATHAS -> VratKathaReaderSheetContent(lang, onDismiss)
                SuperAppTool.RASHI_PAYA_FINDER -> RashiPayaFinderSheetContent(lang, moonHouseFromLagna, onDismiss)
                SuperAppTool.GLOSSARY -> GlossarySheetContent(lang, onDismiss)
                SuperAppTool.NONE -> Unit
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onClose: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun PoojaSankalpSheetContent(
    birthDetails: BirthDetails,
    panchang: PanchangResult?,
    lang: AppLanguage,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var devoteeName by remember { mutableStateOf(birthDetails.name.ifBlank { "भक्त" }) }
    var gotra by remember { mutableStateOf("कश्यप") }
    var purpose by remember { mutableStateOf("सुख-शांति, आरोग्य एवं समृद्धि") }

    val tithi = panchang?.let { LocalizationManager.tithiLabel(AppLanguage.HI, it.tithiNameIndex, it.isShuklaPaksha) } ?: "शुक्ल प्रतिपदा"
    val vaar = panchang?.let { LocalizationManager.vaarName(AppLanguage.HI, it.vaarIndex) } ?: "रविवार"
    val nak = panchang?.let { LocalizationManager.nakshatraName(AppLanguage.HI, it.nakshatraIndex) } ?: "अश्विनी"
    val place = "${birthDetails.districtOnly}, ${birthDetails.stateName}"

    val sankalpText = remember(devoteeName, gotra, purpose, tithi, vaar, nak, place) {
        """
        ॐ विष्णुर्विष्णुर्विष्णुः। श्रीमद्भगवतो महापुरुषस्य विष्णोराज्ञया प्रवर्तमानस्य अद्य ब्रह्मणोऽह्नि द्वितीयपरार्धे श्री श्वेतवाराहकल्पे वैवस्वतमन्वन्तरे अष्टाविंशतितमे कलियुगे कलिप्रथमचरणे, जम्बूद्वीपे भरतखण्डे भारतवर्षे आर्यावर्तैकदेशान्तर्गते $place क्षेत्रे,
        
        विक्रम संवत् २०८३, ${panchang?.dateLabel ?: "आज"}, $tithi, वासर: $vaar, नक्षत्रे: $nak,
        
        अहं $gotra गोत्रोत्पन्नः / गोत्रोत्पन्ना "$devoteeName" नामा, मम सपरिवारस्य आत्मनः च "$purpose" प्राप्त्यर्थं अद्य यथाशक्ति पूजनं / पाठं अहं करिष्ये।
        
        ॐ शान्तिः शान्तिः शान्तिः॥
        """.trimIndent()
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        SheetHeader(LocalizationManager.t(lang, "pooja_sankalp"), onClose)
        OutlinedTextField(value = devoteeName, onValueChange = { devoteeName = it }, label = { Text("Your Name / नाम") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = gotra, onValueChange = { gotra = it }, label = { Text("Gotra / गोत्र") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Purpose / कामना") }, singleLine = true, modifier = Modifier.weight(1.3f))
        }
        Surface(
            color = Color(0xFFFFF2DC),
            border = BorderStroke(1.dp, Color(0xFFE0B879)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                sankalpText,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                color = Color(0xFF3E1807),
                modifier = Modifier.padding(14.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = {
                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cb.setPrimaryClip(ClipData.newPlainText("Pooja Sankalp", sankalpText))
                Toast.makeText(context, "Sankalp copied!", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy")
            }
            Button(onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "$sankalpText\n\n— DS Kundli Pro | dswebcraft.pages.dev")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(send, "Share Sankalp").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
        }
    }
}

@Composable
private fun BabyNamesSheetContent(
    moonNakshatraIndex: Int,
    moonPada: Int,
    lang: AppLanguage,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val syllable = BabyNamesAndRemediesData.syllableFor(moonNakshatraIndex, moonPada)
    val names = remember(syllable) { BabyNamesAndRemediesData.namesForSyllable(syllable) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SheetHeader(LocalizationManager.t(lang, "baby_names"), onClose)
        Text(
            "Moon Nakshatra: ${LocalizationManager.nakshatraName(lang, moonNakshatraIndex)} Pada $moonPada • Syllable: '$syllable'",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        names.forEach { n ->
            Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${n.name} (${n.gender})", style = MaterialTheme.typography.titleSmall)
                        Text(n.meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("Baby Name", "${n.name} - ${n.meaning}"))
                        Toast.makeText(context, "Copied ${n.name}", Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy ${n.name}", modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

@Composable
private fun VastuCompassSheetContent(onClose: () -> Unit) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val grav = FloatArray(3)
        val geo = FloatArray(3)
        val rotMat = FloatArray(9)
        val remapped = FloatArray(9)
        val orient = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, grav, 0, 3)
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geo, 0, 3)
                }
                if (SensorManager.getRotationMatrix(rotMat, null, grav, geo)) {
                    val rotation = dm.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                    val (axX, axY) = when (rotation) {
                        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                    }
                    SensorManager.remapCoordinateSystem(rotMat, axX, axY, remapped)
                    SensorManager.getOrientation(remapped, orient)
                    val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                    azimuth = deg
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accel?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        magnet?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sm.unregisterListener(listener) }
    }

    val (dirName, tip) = remember(azimuth) { BabyNamesAndRemediesData.vastuTipForBearing(azimuth.toDouble()) }
    val primary = MaterialTheme.colorScheme.primary
    val gold = LocalDSColors.current.goldAccent

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        SheetHeader("Live Vastu Compass", onClose)
        Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(200.dp)) {
                val r = size.minDimension / 2f
                drawCircle(color = gold.copy(alpha = 0.2f), radius = r)
                drawCircle(color = gold, radius = r, style = Stroke(4.dp.toPx()))
                rotate(-azimuth) {
                    drawLine(primary, Offset(center.x, center.y), Offset(center.x, center.y - r + 18f), 6.dp.toPx())
                    drawLine(Color.Gray, Offset(center.x, center.y), Offset(center.x, center.y + r - 18f), 4.dp.toPx())
                }
                drawCircle(primary, radius = 8.dp.toPx())
            }
            Text("${azimuth.roundToInt()}°", style = MaterialTheme.typography.titleLarge, color = primary, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(dirName, style = MaterialTheme.typography.titleLarge, color = primary)
        Spacer(Modifier.height(6.dp))
        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(tip, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(14.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text("Hold phone flat to read live compass direction.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NumerologySheetContent(birthDetails: BirthDetails, onClose: () -> Unit) {
    val mulank = remember(birthDetails.day) { BabyNamesAndRemediesData.reduceToSingleDigit(birthDetails.day) }
    val bhagyank = remember(birthDetails) {
        BabyNamesAndRemediesData.reduceToSingleDigit(birthDetails.day + birthDetails.month + birthDetails.year)
    }
    val (mLord, mDesc) = BabyNamesAndRemediesData.numerologyMeaning(mulank)
    val (bLord, bDesc) = BabyNamesAndRemediesData.numerologyMeaning(bhagyank)
    var checkInput by remember { mutableStateOf("") }
    val (cSum, cVerdict) = remember(checkInput, mulank) { BabyNamesAndRemediesData.checkNumberCompatibility(checkInput, mulank) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        SheetHeader("Numerology (Ank Jyotish)", onClose)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Mulank", style = MaterialTheme.typography.labelMedium)
                    Text("$mulank", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                    Text(mLord, style = MaterialTheme.typography.labelSmall)
                }
            }
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Bhagyank", style = MaterialTheme.typography.labelMedium)
                    Text("$bhagyank", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.secondary)
                    Text(bLord, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Text("Mulank Insight: $mDesc", style = MaterialTheme.typography.bodySmall)
        Text("Bhagyank Insight: $bDesc", style = MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        Text("Mobile / Vehicle Lucky Checker", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = checkInput,
            onValueChange = { checkInput = it },
            label = { Text("Enter Mobile or Vehicle No.") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(if (cSum == 0) cVerdict else "Total Vibration: $cSum • $cVerdict", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun MuhuratSheetContent(onClose: () -> Unit) {
    var cat by remember { mutableStateOf("All") }
    val filtered = remember(cat) {
        if (cat == "All") MuhuratAndCalendarData.muhurat2027
        else MuhuratAndCalendarData.muhurat2027.filter { it.category == cat }
    }
    Column {
        SheetHeader("Shubh Muhurat 2027", onClose)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(MuhuratAndCalendarData.muhuratCategories) { c ->
                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { item ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.dateStr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Text(item.category, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("${item.auspiciousWindow} • ${item.nakshatra}", style = MaterialTheme.typography.bodySmall)
                        Text(item.tithiHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FestivalsGrahanSheetContent(lang: AppLanguage, onClose: () -> Unit) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) } // 0=Festivals, 1=Grahan, 2=Samagri
    val dsColors = LocalDSColors.current

    Column {
        SheetHeader(LocalizationManager.t(lang, "festivals_grahan"), onClose)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Vrat & Festivals", maxLines = 1) }) }
            item { FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Grahan & Sutak", maxLines = 1) }) }
            item { FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text(LocalizationManager.t(lang, "puja_samagri"), maxLines = 1) }) }
        }
        Spacer(Modifier.height(8.dp))
        when (tab) {
            2 -> SamagriChecklistSection(lang)
            1 -> LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MuhuratAndCalendarData.grahan2027) { g ->
                    Surface(color = dsColors.challengingContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${g.title} (${g.dateStr})", style = MaterialTheme.typography.titleSmall, color = dsColors.challenging)
                            Text("Peak: ${g.peakTime}", style = MaterialTheme.typography.labelMedium)
                            Text("Sutak: ${g.sutakTime}", style = MaterialTheme.typography.labelSmall)
                            Text(g.guidance, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            else -> LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MuhuratAndCalendarData.festivals2027) { f ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(f.title, style = MaterialTheme.typography.titleSmall)
                                Text("${f.dateStr} • ${f.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(f.note, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = {
                                ReminderReceiver.scheduleOneTimeAlert(context, f.title.hashCode(), f.title, "${f.dateStr}: ${f.note}", 10_000L)
                                Toast.makeText(context, "Reminder set for ${f.title}", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "Set reminder for ${f.title}", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwapnaPhalSheetContent(onClose: () -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) query = spoken
        }
    }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) SwapnaAndBhaktiData.dreams
        else SwapnaAndBhaktiData.dreams.filter {
            it.keyword.lowercase().contains(q) || it.hindiTerm.contains(q) || it.meaning.lowercase().contains(q)
        }
    }
    val dsColors = LocalDSColors.current

    Column {
        SheetHeader("Swapna Phal (${SwapnaAndBhaktiData.dreams.size}+ Dreams)", onClose)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search dream (snake, water, temple…)") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = {
                    runCatching {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak dream word")
                        }
                        voiceLauncher.launch(intent)
                    }.onFailure {
                        Toast.makeText(context, "Voice search unavailable", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice search dream", tint = MaterialTheme.colorScheme.primary)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { d ->
                val bg = if (d.isAuspicious) dsColors.auspiciousContainer else dsColors.challengingContainer
                val fg = if (d.isAuspicious) dsColors.auspicious else dsColors.challenging
                Surface(color = bg.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${d.keyword} • ${d.hindiTerm}", style = MaterialTheme.typography.titleSmall)
                            Text(if (d.isAuspicious) "Shubh" else "Caution", style = MaterialTheme.typography.labelSmall, color = fg)
                        }
                        Text(d.meaning, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BhaktiReaderSheetContent(malaCount: Int, onTapMala: () -> Unit, onClose: () -> Unit) {
    var selectedId by remember { mutableStateOf(SwapnaAndBhaktiData.bhaktiTexts.first().id) }
    var fontSizeSp by remember { mutableStateOf(16) }
    val item = remember(selectedId) { SwapnaAndBhaktiData.bhaktiTexts.first { it.id == selectedId } }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetHeader("Bhakti & Chalisa Reader", onClose)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(SwapnaAndBhaktiData.bhaktiTexts) { b ->
                FilterChip(selected = b.id == selectedId, onClick = { selectedId = b.id }, label = { Text(b.title, maxLines = 1) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(item.subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Row {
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
            modifier = Modifier.fillMaxWidth().heightIn(max = 290.dp)
        ) {
            Text(
                item.lyrics,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 9).sp,
                color = Color(0xFF3E1807),
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onTapMala, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text("Tap 108 Mala Counter ($malaCount / 108)")
        }
    }
}

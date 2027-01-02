package com.example.ui.components

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.cities.IndianCities
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.BirthDetails
import com.example.data.model.CityLocation
import com.example.data.model.Gender
import com.example.ui.theme.LocalDSColors
import com.example.util.ScannableQrCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(LocalizationManager.t(current, "language"), style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.height(14.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                items(AppLanguage.entries) { lang ->
                    val selected = lang == current
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(lang); onDismiss() }
                            .testTag("lang_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang.nativeName, style = MaterialTheme.typography.titleMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                            Text(lang.englishName, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2-Step Cascading State / UT -> District Picker (all 28 States + 8 UTs, ALL 75 UP districts)
 * with built-in Android RecognizerIntent Voice Mic Search.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerDialog(
    initialState: String = "Uttar Pradesh",
    onSelect: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedState by remember { mutableStateOf(if (initialState in IndianCities.allStates) initialState else "Uttar Pradesh") }
    var stateExpanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) query = spoken
        }
    }

    val filtered = remember(selectedState, query) {
        IndianCities.districtsForStateSearch(selectedState, query)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Select State & District", style = MaterialTheme.typography.titleLarge)
                        Text("${IndianCities.allStates.size} States/UTs • 75 UP Districts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Step 1: State / UT dropdown
                ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = !stateExpanded }) {
                    OutlinedTextField(
                        value = selectedState,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("1. State / UT") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = stateExpanded,
                        onDismissRequest = { stateExpanded = false },
                        modifier = Modifier.heightIn(max = 280.dp)
                    ) {
                        IndianCities.allStates.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("$st (${IndianCities.districtsForState(st).size})") },
                                onClick = {
                                    selectedState = st
                                    query = ""
                                    stateExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Step 2: Searchable District field with Mic voice input
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("2. Search District in $selectedState") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak district name")
                                }
                                voiceLauncher.launch(intent)
                            }.onFailure {
                                Toast.makeText(context, "Voice search unavailable on this device", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice search district", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                    items(filtered) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(city); onDismiss() }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(city.name, style = MaterialTheme.typography.titleSmall)
                                Text("${"%.2f".format(city.latitude)}°N, ${"%.2f".format(city.longitude)}°E", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
fun BirthDetailsForm(
    details: BirthDetails,
    lang: AppLanguage,
    showGender: Boolean = true,
    onChange: (BirthDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var showManualCoords by remember { mutableStateOf(false) }
    var latText by remember(details.latitude) { mutableStateOf(details.latitude.toString()) }
    var lonText by remember(details.longitude) { mutableStateOf(details.longitude.toString()) }
    var tzText by remember(details.timezoneOffset) { mutableStateOf(details.timezoneOffset.toString()) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = details.name,
            onValueChange = { onChange(details.copy(name = it)) },
            label = { Text(LocalizationManager.t(lang, "full_name")) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("birth_name_input")
        )

        if (showGender) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Gender.entries.forEach { g ->
                    FilterChip(
                        selected = details.gender == g,
                        onClick = { onChange(details.copy(gender = g)) },
                        label = { Text(LocalizationManager.t(lang, g.id)) }
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    runCatching {
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> onChange(details.copy(year = y.coerceIn(1900, 2100), month = (m + 1).coerceIn(1, 12), day = d.coerceIn(1, 31))) },
                            details.year.coerceIn(1900, 2100), (details.month - 1).coerceIn(0, 11), details.day.coerceIn(1, 31)
                        ).show()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(details.dateString(), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        TimePickerDialog(
                            context,
                            { _, h, min -> onChange(details.copy(hour = h.coerceIn(0, 23), minute = min.coerceIn(0, 59))) },
                            details.hour.coerceIn(0, 23), details.minute.coerceIn(0, 59), true
                        ).show()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(details.timeString(), style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedButton(
            onClick = { showCityPicker = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(details.placeName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1)
            Text("State/Dist", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }

        Text(
            text = if (showManualCoords) "Hide manual Lat / Lon / Timezone" else "Offline manual coordinates (${"%.2f".format(details.latitude)}°, ${"%.2f".format(details.longitude)}°)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { showManualCoords = !showManualCoords }.padding(vertical = 4.dp, horizontal = 2.dp)
        )

        if (showManualCoords) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = {
                        latText = it
                        it.toDoubleOrNull()?.takeIf { v -> v.isFinite() }?.let { v -> onChange(details.copy(latitude = v.coerceIn(-66.0, 66.0))) }
                    },
                    label = { Text("Lat") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lonText,
                    onValueChange = {
                        lonText = it
                        it.toDoubleOrNull()?.takeIf { v -> v.isFinite() }?.let { v -> onChange(details.copy(longitude = v.coerceIn(-180.0, 180.0))) }
                    },
                    label = { Text("Lon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tzText,
                    onValueChange = {
                        tzText = it
                        it.toDoubleOrNull()?.takeIf { v -> v.isFinite() }?.let { v -> onChange(details.copy(timezoneOffset = v.coerceIn(-12.0, 14.0))) }
                    },
                    label = { Text("UTC+") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            initialState = details.stateName,
            onSelect = { city ->
                onChange(
                    details.copy(
                        stateName = city.state,
                        placeName = "${city.name}, ${city.state}",
                        latitude = city.latitude,
                        longitude = city.longitude,
                        timezoneOffset = city.timezoneOffset
                    )
                )
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
fun ProLockedCard(
    lang: AppLanguage,
    onUpgradeClick: () -> Unit,
    onStartTrialClick: () -> Unit,
    trialAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    val dsColors = LocalDSColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, dsColors.goldAccent.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(LocalizationManager.t(lang, "pro_locked_title"), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(LocalizationManager.t(lang, "pro_locked_desc"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            if (trialAvailable) {
                Button(onClick = onStartTrialClick, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(LocalizationManager.t(lang, "start_trial"))
                }
                Spacer(Modifier.height(8.dp))
            }
            OutlinedButton(onClick = onUpgradeClick, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("View Pro Plans & UPI Activation")
            }
        }
    }
}

@Composable
fun UpiQrCard(upiId: String, modifier: Modifier = Modifier) {
    ScannableQrCode(
        data = "upi://pay?pa=$upiId&pn=DS%20WebCraft&cu=INR",
        contentDesc = "UPI payment QR code for $upiId",
        size = 180.dp,
        modifier = modifier
    )
}

@Composable
fun QrImportDialog(
    onImport: (payload: String, asBoy: Boolean) -> Boolean,
    onDismiss: () -> Unit
) {
    var payload by remember { mutableStateOf("") }
    var asBoy by remember { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Import Kundli QR Data")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Paste a scanned DS Kundli QR code (starts with DSK1|) to fill birth details instantly.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = asBoy, onClick = { asBoy = true }, label = { Text("Load as Boy") })
                    FilterChip(selected = !asBoy, onClick = { asBoy = false }, label = { Text("Load as Girl") })
                }
                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    label = { Text("DSK1|Name|YYYY-MM-DD|...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (onImport(payload, asBoy)) onDismiss() }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

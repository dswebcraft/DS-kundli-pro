package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalizationManager
import com.example.data.model.RelationshipTag
import com.example.data.model.SavedProfile
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState
import com.example.util.ScannableQrCode

@Composable
fun SavedProfilesScreen(
    state: MainUiState,
    profiles: List<SavedProfile>,
    onLoadProfile: (SavedProfile) -> Unit,
    onUseInMilan: (SavedProfile, Boolean) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onUpdateClientLog: (String, String, String, String, String) -> Unit,
    onSyncProfile: (SavedProfile) -> Unit,
    onBuildBackupJson: () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onOpenKundli: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = state.language
    val dsColors = LocalDSColors.current
    var search by remember { mutableStateOf("") }
    var filterTag by remember { mutableStateOf<RelationshipTag?>(null) }
    var qrProfile by remember { mutableStateOf<SavedProfile?>(null) }
    var notesProfile by remember { mutableStateOf<SavedProfile?>(null) }
    var notesDraft by remember { mutableStateOf("") }
    var feeStatusDraft by remember { mutableStateOf("Pending") }
    var feeAmountDraft by remember { mutableStateOf("") }
    var followUpDraft by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(onBuildBackupJson().toByteArray(Charsets.UTF_8)) }
                Toast.makeText(context, "Backup JSON exported!", Toast.LENGTH_SHORT).show()
            }.onFailure { Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show() }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val txt = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                if (txt.isNotBlank()) onRestoreBackupJson(txt)
                else Toast.makeText(context, "Backup file is empty.", Toast.LENGTH_SHORT).show()
            }.onFailure { Toast.makeText(context, "Could not read backup file.", Toast.LENGTH_SHORT).show() }
        }
    }

    val filtered = remember(profiles, search, filterTag) {
        val q = search.trim().lowercase()
        profiles.filter { p ->
            (filterTag == null || p.relationshipTag == filterTag) &&
                (q.isEmpty() || p.name.lowercase().contains(q) || p.placeName.lowercase().contains(q))
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(LocalizationManager.t(lang, "saved_title"), style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { exportLauncher.launch("DS_Kundli_Backup.json") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(LocalizationManager.t(lang, "backup_json"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(LocalizationManager.t(lang, "restore_json"), maxLines = 1)
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(LocalizationManager.t(lang, "notes_search_hint")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { FilterChip(selected = filterTag == null, onClick = { filterTag = null }, label = { Text("All") }) }
                    items(RelationshipTag.entries) { t ->
                        FilterChip(selected = filterTag == t, onClick = { filterTag = t }, label = { Text(t.label) })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape, modifier = Modifier.size(64.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp)) }
                        }
                        Text(LocalizationManager.t(lang, "saved_empty"), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        Text(LocalizationManager.t(lang, "saved_empty_hint"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        Button(onClick = onOpenKundli, shape = RoundedCornerShape(14.dp), modifier = Modifier.testTag("create_first_kundli_btn")) {
                            Text(LocalizationManager.t(lang, "generate_kundli"))
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { profile ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth().clickable { onLoadProfile(profile) }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape, modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                                        Text(profile.relationshipTag.label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Text("%04d-%02d-%02d • %02d:%02d • ${profile.placeName}".format(profile.year, profile.month, profile.day, profile.hour, profile.minute), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            IconButton(onClick = { qrProfile = profile }) { Icon(Icons.Rounded.QrCode2, contentDescription = "Show QR code", tint = MaterialTheme.colorScheme.primary) }
                            IconButton(onClick = { onSyncProfile(profile) }) {
                                Icon(if (profile.syncedToCloud) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload, contentDescription = "Sync to Supabase", tint = if (profile.syncedToCloud) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteProfile(profile.id) }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete profile", tint = dsColors.challenging) }
                        }
                        val hasFeeOrFollowUp = profile.feeAmount.isNotBlank() ||
                            profile.followUpDate.isNotBlank() ||
                            profile.feeStatus == "Paid"
                        if (hasFeeOrFollowUp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isPaid = profile.feeStatus == "Paid"
                                Surface(
                                    color = if (isPaid) dsColors.auspiciousContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    val amountSuffix = if (profile.feeAmount.isNotBlank()) " • ₹${profile.feeAmount}" else ""
                                    Text(
                                        "${if (isPaid) LocalizationManager.t(lang, "paid") else LocalizationManager.t(lang, "pending")}$amountSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPaid) dsColors.auspicious else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (profile.followUpDate.isNotBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                            Text(
                                                "Follow-up: ${profile.followUpDate}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (profile.notes.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        notesProfile = profile
                                        notesDraft = profile.notes
                                        feeStatusDraft = profile.feeStatus.ifBlank { "Pending" }
                                        feeAmountDraft = profile.feeAmount
                                        followUpDraft = profile.followUpDate
                                    }
                            ) {
                                Text(
                                    "📝 ${profile.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onLoadProfile(profile) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) { Text("Open Kundli", maxLines = 1) }
                            OutlinedButton(
                                onClick = {
                                    notesProfile = profile
                                    notesDraft = profile.notes
                                    feeStatusDraft = profile.feeStatus.ifBlank { "Pending" }
                                    feeAmountDraft = profile.feeAmount
                                    followUpDraft = profile.followUpDate
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (profile.notes.isBlank()) "Notes" else "Edit Notes", maxLines = 1)
                            }
                            OutlinedButton(onClick = { onUseInMilan(profile, profile.gender.id == "male") }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Milan", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    qrProfile?.let { p ->
        val payload = remember(p) { p.toBirthDetails().encodeQrPayload() }
        AlertDialog(
            onDismissRequest = { qrProfile = null },
            title = { Text("${p.name} — Kundli QR") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ScannableQrCode(data = payload, contentDesc = "QR code for ${p.name}", size = 180.dp)
                    Text("Scan or copy code into Milan for instant 1-tap Ashtakoot Gun Milan.", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    OutlinedButton(onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("Kundli QR", payload))
                        Toast.makeText(context, "QR payload copied!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy QR Code")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { qrProfile = null }) { Text(LocalizationManager.t(lang, "close")) } }
        )
    }

    notesProfile?.let { p ->
        AlertDialog(
            onDismissRequest = { notesProfile = null },
            title = { Text("${p.name} — ${LocalizationManager.t(lang, "notes_log")}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Private offline log for remedies, fees, follow-up dates, and predictions (included in JSON backup).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(LocalizationManager.t(lang, "fee_status"), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Paid" to "paid", "Pending" to "pending").forEach { (status, key) ->
                            FilterChip(
                                selected = feeStatusDraft == status,
                                onClick = { feeStatusDraft = status },
                                label = { Text(LocalizationManager.t(lang, key), maxLines = 1) },
                                modifier = Modifier.testTag("fee_status_${status.lowercase()}_chip")
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = feeAmountDraft,
                            onValueChange = { feeAmountDraft = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(LocalizationManager.t(lang, "fee_amount")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("fee_amount_input")
                        )
                        OutlinedTextField(
                            value = followUpDraft,
                            onValueChange = { followUpDraft = it },
                            label = { Text(LocalizationManager.t(lang, "followup_date")) },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1.1f).testTag("followup_date_input")
                        )
                    }
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        label = { Text("Add observation or date…") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth().testTag("profile_notes_input")
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateClientLog(
                        p.id,
                        notesDraft.trim(),
                        feeStatusDraft,
                        feeAmountDraft.trim(),
                        followUpDraft.trim()
                    )
                    notesProfile = null
                }, modifier = Modifier.testTag("save_profile_notes_btn")) {
                    Text(LocalizationManager.t(lang, "save_log"))
                }
            },
            dismissButton = { TextButton(onClick = { notesProfile = null }) { Text(LocalizationManager.t(lang, "cancel")) } }
        )
    }
}

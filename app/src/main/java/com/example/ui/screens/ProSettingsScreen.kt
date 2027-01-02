package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.AyanamshaType
import com.example.data.model.PanditBranding
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.UpiQrCard
import com.example.ui.theme.LocalDSColors
import com.example.ui.viewmodel.MainUiState
import java.net.URLEncoder

@Composable
fun ProSettingsScreen(
    state: MainUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onAyanamshaChange: (AyanamshaType) -> Unit,
    onSavePanditBranding: (PanditBranding) -> Unit,
    onDailyReminderChange: (Boolean) -> Unit,
    onQuietHoursChange: (Boolean, Int, Int) -> Unit,
    onLargeFontModeChange: (Boolean) -> Unit,
    onRefreshWidget: () -> Unit,
    onBilingualPdfChange: (Boolean) -> Unit,
    onSetAppLockPin: (String) -> Unit,
    onDisableAppLock: () -> Unit,
    onBiometricLockChange: (Boolean) -> Unit,
    onStartTrial: () -> Unit,
    onRestorePurchase: (String) -> Unit,
    onAdminFetch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = state.language
    val dsColors = LocalDSColors.current
    val license = state.license

    var selectedPlan by remember { mutableStateOf("Yearly Pro ₹499") }
    var buyerName by remember { mutableStateOf(state.kundliInput.name) }
    var shopName by remember(state.panditBranding.shopName) { mutableStateOf(state.panditBranding.shopName) }
    var shopPhone by remember(state.panditBranding.phoneNumber) { mutableStateOf(state.panditBranding.phoneNumber) }
    var shopCity by remember(state.panditBranding.city) { mutableStateOf(state.panditBranding.city) }
    var shopEnabled by remember(state.panditBranding.enabled) { mutableStateOf(state.panditBranding.enabled) }

    var showLangSheet by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreInput by remember { mutableStateOf("") }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var showAppLockPinDialog by remember { mutableStateOf(false) }
    var newLockPin by remember { mutableStateOf("") }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onDailyReminderChange(true)
        else Toast.makeText(context, "Notification permission required for 7 AM alerts.", Toast.LENGTH_SHORT).show()
    }

    val plans = listOf("Monthly ₹99", "Yearly Pro ₹499", "Lifetime ₹999")
    val supportEmail = stringResource(R.string.support_email)
    val websiteUrl = stringResource(R.string.brand_website)
    val waNumber = stringResource(R.string.whatsapp_number)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_pro_celestial) else null
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.5f).clip(RoundedCornerShape(22.dp))) {
                AsyncImage(model = R.drawable.img_pro_celestial, contentDescription = stringResource(R.string.cd_pro_banner), placeholder = previewPainter, error = previewPainter, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.78f)))))
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFD88D), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (license.isProActive) "PRO ACTIVE" else "DS KUNDLI PRO", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD88D))
                    }
                    Text(LocalizationManager.t(lang, "upgrade_title"), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(if (license.isProActive) { if (license.trialDaysRemaining > 0) "3-Day Trial Active (${license.trialDaysRemaining} day(s) left)" else "Full Pro unlocked" } else "Device ID: ${license.deviceId}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        // Device License + Trial + Restore
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.goldAccent.copy(alpha = 0.55f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Device License", style = MaterialTheme.typography.titleMedium)
                        Surface(color = if (license.isProActive) dsColors.auspiciousContainer else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = if (license.isProActive) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(license.planStatus.id.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (license.isProActive) dsColors.auspicious else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(license.deviceId, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { copyText(context, "Device ID", license.deviceId) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy")
                        }
                    }
                    if (!license.isProActive && license.trialStartMillis == 0L) {
                        Button(onClick = onStartTrial, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("start_trial_btn")) {
                            Text(LocalizationManager.t(lang, "start_trial"))
                        }
                    }
                    OutlinedButton(onClick = { showRestoreDialog = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("restore_purchase_btn")) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(LocalizationManager.t(lang, "restore_purchase"))
                    }
                }
            }
        }

        // Pandit / Astrologer White-Label Branded PDF (Pro)
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(LocalizationManager.t(lang, "pandit_branding"), style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = shopEnabled, enabled = license.isProActive, onCheckedChange = { shopEnabled = it })
                    }
                    OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Astrologer / Shop Name") }, enabled = license.isProActive, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = shopPhone, onValueChange = { shopPhone = it }, label = { Text("Phone") }, enabled = license.isProActive, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = shopCity, onValueChange = { shopCity = it }, label = { Text("City") }, enabled = license.isProActive, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = { onSavePanditBranding(PanditBranding(shopEnabled, shopName.trim(), shopPhone.trim(), shopCity.trim())) },
                        enabled = license.isProActive, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                    ) { Text(if (license.isProActive) "Save White-Label Header" else "Unlock Pro for White-Label PDFs") }
                }
            }
        }

        // UPI QR + WhatsApp Payment Activation
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("UPI Payment Activation", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        plans.forEach { plan ->
                            FilterChip(selected = selectedPlan == plan, onClick = { selectedPlan = plan }, label = { Text(plan.substringBefore(" "), maxLines = 1) })
                        }
                    }
                    Text("Selected Plan: $selectedPlan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    UpiQrCard(upiId = state.upiId)
                    OutlinedButton(onClick = { copyText(context, "UPI ID", state.upiId) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.testTag("copy_upi_btn")) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${LocalizationManager.t(lang, "copy_upi")}: ${state.upiId}")
                    }
                    OutlinedTextField(value = buyerName, onValueChange = { buyerName = it }, label = { Text("Your Name (for activation)") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val msg = "Hello DS WebCraft, I paid for DS Kundli Pro.\nName: ${buyerName.ifBlank { "User" }}\nPlan: $selectedPlan\nDevice ID: ${license.deviceId}\nAttaching payment screenshot."
                            openUrl(context, "https://wa.me/$waNumber?text=${URLEncoder.encode(msg, "UTF-8")}")
                        },
                        shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("whatsapp_activate_btn")
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(LocalizationManager.t(lang, "whatsapp_activate"))
                    }
                }
            }
        }

        // Settings: Reminder, Bilingual PDF, Language, Theme, Ayanamsha
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(LocalizationManager.t(lang, "settings_title"), style = MaterialTheme.typography.titleLarge)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(LocalizationManager.t(lang, "daily_reminder"), style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(checked = state.dailyReminderEnabled, onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else onDailyReminderChange(enable)
                        })
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(LocalizationManager.t(lang, "quiet_hours"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "%02d:00 – %02d:00".format(state.quietStartHour, state.quietEndHour),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.quietHoursEnabled,
                            onCheckedChange = { enabled ->
                                onQuietHoursChange(enabled, state.quietStartHour, state.quietEndHour)
                            },
                            modifier = Modifier.testTag("quiet_hours_switch")
                        )
                    }

                    if (state.quietHoursEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LocalizationManager.t(lang, "quiet_start"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            listOf(21, 22, 23).forEach { hr ->
                                FilterChip(
                                    selected = state.quietStartHour == hr,
                                    onClick = { onQuietHoursChange(true, hr, state.quietEndHour) },
                                    label = { Text("${hr}:00", maxLines = 1) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LocalizationManager.t(lang, "quiet_end"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            listOf(5, 6, 7).forEach { hr ->
                                FilterChip(
                                    selected = state.quietEndHour == hr,
                                    onClick = { onQuietHoursChange(true, state.quietStartHour, hr) },
                                    label = { Text("0${hr}:00", maxLines = 1) }
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(LocalizationManager.t(lang, "large_font_mode"), style = MaterialTheme.typography.titleSmall)
                                Text(LocalizationManager.t(lang, "large_font_hint"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = state.largeFontMode,
                            onCheckedChange = onLargeFontModeChange,
                            modifier = Modifier.testTag("large_font_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(LocalizationManager.t(lang, "bilingual_pdf"), style = MaterialTheme.typography.titleSmall)
                        Switch(checked = state.bilingualPdf, onCheckedChange = onBilingualPdfChange)
                    }

                    OutlinedButton(
                        onClick = {
                            onRefreshWidget()
                            Toast.makeText(context, "Home widget refreshed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("refresh_widget_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(LocalizationManager.t(lang, "refresh_widget"))
                    }

                    HorizontalDivider(color = dsColors.cardBorder)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(LocalizationManager.t(lang, "app_lock"), style = MaterialTheme.typography.titleSmall)
                                Text(if (state.appLockEnabled) "4-digit PIN protected" else "Keep family Kundlis private", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = state.appLockEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    newLockPin = ""
                                    showAppLockPinDialog = true
                                } else {
                                    onDisableAppLock()
                                }
                            },
                            modifier = Modifier.testTag("app_lock_switch")
                        )
                    }

                    if (state.appLockEnabled) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text("Biometric Unlock", style = MaterialTheme.typography.titleSmall)
                            }
                            Switch(checked = state.biometricLockEnabled, onCheckedChange = onBiometricLockChange)
                        }
                        OutlinedButton(
                            onClick = {
                                newLockPin = ""
                                showAppLockPinDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Change 4-Digit PIN") }
                    }

                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { showLangSheet = true }) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text(LocalizationManager.t(lang, "language"), style = MaterialTheme.typography.titleSmall)
                            }
                            Text("${lang.nativeName} (${lang.englishName})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Text(LocalizationManager.t(lang, "theme"), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = state.themeMode == AppThemeMode.SAFFRON_LIGHT, onClick = { onThemeChange(AppThemeMode.SAFFRON_LIGHT) }, label = { Text(LocalizationManager.t(lang, "theme_saffron"), maxLines = 1) })
                        FilterChip(selected = state.themeMode == AppThemeMode.CLEAN_LIGHT, onClick = { onThemeChange(AppThemeMode.CLEAN_LIGHT) }, label = { Text(LocalizationManager.t(lang, "theme_modern"), maxLines = 1) })
                        FilterChip(selected = state.themeMode == AppThemeMode.MIDNIGHT_DARK, onClick = { onThemeChange(AppThemeMode.MIDNIGHT_DARK) }, label = { Text(LocalizationManager.t(lang, "theme_dark"), maxLines = 1) })
                    }

                    Text(LocalizationManager.t(lang, "ayanamsha"), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AyanamshaType.entries.forEach { a ->
                            FilterChip(selected = state.ayanamsha == a, onClick = { onAyanamshaChange(a) }, label = { Text(a.name) })
                        }
                    }
                }
            }
        }

        // About DS WebCraft
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, dsColors.cardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(LocalizationManager.t(lang, "about_title"), style = MaterialTheme.typography.titleLarge)
                    Text("DS Kundli Pro • ${stringResource(R.string.brand_powered_by)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    HorizontalDivider(color = dsColors.cardBorder)
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { openEmail(context, supportEmail) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(LocalizationManager.t(lang, "support_email_label"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(supportEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { openUrl(context, websiteUrl) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(websiteUrl, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider(color = dsColors.cardBorder)
                    OutlinedButton(onClick = { showAdminPinDialog = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().testTag("admin_mode_btn")) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(LocalizationManager.t(lang, "admin_mode"))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showLangSheet) LanguagePickerSheet(current = lang, onSelect = onLanguageChange, onDismiss = { showLangSheet = false })
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text(LocalizationManager.t(lang, "restore_purchase")) },
            text = { OutlinedTextField(value = restoreInput, onValueChange = { restoreInput = it }, label = { Text("Mobile Number or License Key") }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { Button(onClick = { onRestorePurchase(restoreInput); showRestoreDialog = false }) { Text("Recover") } },
            dismissButton = { TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") } }
        )
    }
    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            title = { Text("Admin Verification") },
            text = { OutlinedTextField(value = pinInput, onValueChange = { pinInput = it }, label = { Text("Enter Admin PIN") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                Button(onClick = {
                    if (pinInput == state.adminPin) { showAdminPinDialog = false; showAdminPanel = true; onAdminFetch() }
                    else Toast.makeText(context, "Invalid Admin PIN", Toast.LENGTH_SHORT).show()
                    pinInput = ""
                }) { Text("Unlock") }
            },
            dismissButton = { TextButton(onClick = { showAdminPinDialog = false }) { Text("Cancel") } }
        )
    }
    if (showAdminPanel) {
        AlertDialog(
            onDismissRequest = { showAdminPanel = false },
            title = { Text("Admin License Registry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (state.isSupabaseConfigured) "Supabase Connected" else "Offline Mode: Configure Supabase to fetch live licenses.", style = MaterialTheme.typography.bodySmall)
                    if (state.adminStatusMessage.isNotBlank()) Text(state.adminStatusMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    state.adminRecords.take(8).forEach { rec ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("${rec.userName} (${rec.planStatus})", style = MaterialTheme.typography.labelLarge)
                                Text("${rec.deviceId} • ${rec.userPhone}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = onAdminFetch) { Text("Refresh") } },
            dismissButton = { TextButton(onClick = { showAdminPanel = false }) { Text("Close") } }
        )
    }
    if (showAppLockPinDialog) {
        AlertDialog(
            onDismissRequest = { showAppLockPinDialog = false },
            title = { Text("Set 4-Digit App Lock PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Stored securely as a salted SHA-256 hash on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newLockPin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newLockPin = it },
                        label = { Text("4-Digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("app_lock_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newLockPin.length == 4) {
                            onSetAppLockPin(newLockPin)
                            showAppLockPinDialog = false
                        } else {
                            Toast.makeText(context, "Enter exactly 4 digits.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("app_lock_pin_save_btn")
                ) { Text("Enable Lock") }
            },
            dismissButton = { TextButton(onClick = { showAppLockPinDialog = false }) { Text("Cancel") } }
        )
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show() }
}

private fun openEmail(context: Context, email: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
            putExtra(Intent.EXTRA_SUBJECT, "DS Kundli Pro Support")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }.onFailure { copyText(context, "Support Email", email) }
}

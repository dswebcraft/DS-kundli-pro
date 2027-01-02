package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.i18n.LocalizationManager
import com.example.ui.components.PdfReadyDialog
import com.example.ui.screens.HomePanchangScreen
import com.example.ui.screens.KundliScreen
import com.example.ui.screens.MilanScreen
import com.example.ui.screens.ProSettingsScreen
import com.example.ui.screens.SavedProfilesScreen
import com.example.ui.viewmodel.MainViewModel

private data class NavTab(
    val index: Int,
    val labelKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTab(0, "nav_home", Icons.Rounded.WbSunny, Icons.Outlined.WbSunny, "nav_home"),
    NavTab(1, "nav_kundli", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_kundli"),
    NavTab(2, "nav_milan", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_milan"),
    NavTab(3, "nav_saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_saved"),
    NavTab(4, "nav_pro", Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium, "nav_pro")
)

@Composable
fun DSKundliApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val savedProfiles by viewModel.savedProfiles.collectAsStateWithLifecycle()
    val lang = state.language

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_TABS.forEach { tab ->
                            val selected = state.selectedTab == tab.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab.index) },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = LocalizationManager.t(lang, tab.labelKey)
                                    )
                                },
                                label = {
                                    Text(
                                        LocalizationManager.t(lang, tab.labelKey),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        NAV_TABS.forEach { tab ->
                            val selected = state.selectedTab == tab.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab.index) },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = LocalizationManager.t(lang, tab.labelKey)
                                    )
                                },
                                label = { Text(LocalizationManager.t(lang, tab.labelKey), maxLines = 1) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentMod = Modifier.widthIn(max = 680.dp)
                    when (state.selectedTab) {
                        0 -> HomePanchangScreen(
                            state = state,
                            onLanguageChange = viewModel::setLanguage,
                            onThemeCycle = viewModel::setTheme,
                            onCityChange = viewModel::setPanchangCity,
                            onSelectRashi = viewModel::selectRashifal,
                            onToggleDailyRemedy = viewModel::toggleDailyRemedy,
                            onTapMala = viewModel::tapMalaBead,
                            onOpenKundli = { viewModel.selectTab(1) },
                            onOpenPrashna = {
                                viewModel.selectTab(1)
                                viewModel.generatePrashnaKundli()
                            },
                            modifier = contentMod
                        )
                        1 -> KundliScreen(
                            state = state,
                            onInputChange = viewModel::updateKundliInput,
                            onAyanamshaChange = viewModel::setAyanamsha,
                            onGenerate = viewModel::generateKundli,
                            onPrashna = viewModel::generatePrashnaKundli,
                            onLoadSample = viewModel::loadSampleKundli,
                            onSaveProfile = viewModel::saveCurrentProfile,
                            onExportPdf = viewModel::exportKundliPdf,
                            onBilingualPdfChange = viewModel::setBilingualPdf,
                            onChartStyleChange = viewModel::setChartStyle,
                            onChartDivisionChange = viewModel::setChartDivision,
                            onSubTabChange = viewModel::setKundliSubTab,
                            onTapMala = viewModel::tapMalaBead,
                            onResetMala = viewModel::resetMala,
                            onStartTrial = viewModel::startFreeTrial,
                            onOpenProTab = { viewModel.selectTab(4) },
                            modifier = contentMod
                        )
                        2 -> MilanScreen(
                            state = state,
                            onBoyChange = viewModel::updateBoyInput,
                            onGirlChange = viewModel::updateGirlInput,
                            onCalculate = viewModel::calculateMilan,
                            onImportQr = viewModel::importQrToMilan,
                            onExportPdf = viewModel::exportMilanPdf,
                            onStartTrial = viewModel::startFreeTrial,
                            onOpenProTab = { viewModel.selectTab(4) },
                            modifier = contentMod
                        )
                        3 -> SavedProfilesScreen(
                            state = state,
                            profiles = savedProfiles,
                            onLoadProfile = viewModel::loadSavedProfile,
                            onUseInMilan = viewModel::useProfileInMilan,
                            onDeleteProfile = viewModel::deleteSavedProfile,
                            onUpdateClientLog = viewModel::updateClientLog,
                            onSyncProfile = viewModel::syncProfileToCloud,
                            onBuildBackupJson = viewModel::buildBackupJson,
                            onRestoreBackupJson = viewModel::restoreFromBackupJson,
                            onOpenKundli = { viewModel.selectTab(1) },
                            modifier = contentMod
                        )
                        else -> ProSettingsScreen(
                            state = state,
                            onLanguageChange = viewModel::setLanguage,
                            onThemeChange = viewModel::setTheme,
                            onAyanamshaChange = viewModel::setAyanamsha,
                            onSavePanditBranding = viewModel::savePanditBranding,
                            onDailyReminderChange = viewModel::setDailyReminder,
                            onQuietHoursChange = viewModel::setQuietHours,
                            onLargeFontModeChange = viewModel::setLargeFontMode,
                            onRefreshWidget = viewModel::refreshHomeWidget,
                            onBilingualPdfChange = viewModel::setBilingualPdf,
                            onSetAppLockPin = viewModel::setAppLockPin,
                            onDisableAppLock = viewModel::disableAppLock,
                            onBiometricLockChange = viewModel::setBiometricLock,
                            onStartTrial = viewModel::startFreeTrial,
                            onRestorePurchase = viewModel::restorePurchase,
                            onAdminFetch = viewModel::fetchAdminLicenses,
                            modifier = contentMod
                        )
                    }
                }
            }
        }

        state.lastGeneratedPdf?.let { pdfFile ->
            PdfReadyDialog(
                file = pdfFile,
                subject = state.lastPdfSubject.ifBlank { "DS Kundli Pro Report" },
                lang = lang,
                onDismiss = viewModel::clearLastPdf
            )
        }
    }
}

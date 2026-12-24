package com.bascevir.app.feature.languagepacks.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.BuildConfig
import com.bascevir.app.core.i18n.AppUiLanguage
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.core.theme.BasCevirLogoMark
import com.bascevir.app.core.update.UpdateCheckState
import com.bascevir.app.feature.translator.domain.AppThemeMode
import com.bascevir.app.feature.translator.domain.FontScaleOption
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationTone
import com.bascevir.app.feature.translator.domain.TranslatorUiState
import com.bascevir.app.feature.translator.domain.VoiceGender
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeAndPacksSheet(
    uiState: TranslatorUiState,
    strings: UiStrings,
    initialTab: Int = 0,
    onSelectMode: (TranslationMode) -> Unit,
    onSelectTone: (TranslationTone) -> Unit,
    onSelectAppUiLanguage: (AppUiLanguage) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onSelectVoiceGender: (VoiceGender) -> Unit,
    onPreviewVoice: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleSaveHistory: (Boolean) -> Unit,
    onToggleVolumePtt: (Boolean) -> Unit,
    onBackupExport: () -> Unit,
    onBackupImport: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetSettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BasCevirColors.Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = BasCevirColors.Surface,
                contentColor = BasCevirColors.RightSpeakerAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.tabVoiceMode, maxLines = 1, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.tabPacks, maxLines = 1, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(strings.tabGeneralAbout, maxLines = 1, fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> ModeAndSettingsTab(
                    uiState = uiState,
                    strings = strings,
                    onSelectMode = onSelectMode,
                    onSelectTone = onSelectTone,
                    onToggleAutoSpeak = onToggleAutoSpeak,
                    onChangeSpeechRate = onChangeSpeechRate,
                    onSelectVoiceGender = onSelectVoiceGender,
                    onPreviewVoice = onPreviewVoice,
                    onSaveApiKey = onSaveApiKey
                )

                1 -> OfflinePacksTab(
                    uiState = uiState,
                    strings = strings,
                    onToggleWifiOnly = onToggleWifiOnly,
                    onDownloadModel = onDownloadModel,
                    onDeleteModel = onDeleteModel
                )

                else -> GeneralAndAboutTab(
                    uiState = uiState,
                    strings = strings,
                    onSelectAppUiLanguage = onSelectAppUiLanguage,
                    onSelectThemeMode = onSelectThemeMode,
                    onSelectFontScale = onSelectFontScale,
                    onToggleHaptic = onToggleHaptic,
                    onToggleKeepScreenOn = onToggleKeepScreenOn,
                    onToggleSaveHistory = onToggleSaveHistory,
                    onToggleVolumePtt = onToggleVolumePtt,
                    onBackupExport = onBackupExport,
                    onBackupImport = onBackupImport,
                    onReplayOnboarding = onReplayOnboarding,
                    onResetSettings = onResetSettings,
                    onCheckForUpdates = onCheckForUpdates,
                    onStartUpdate = onStartUpdate
                )
            }
        }
    }
}

@Composable
private fun ModeAndSettingsTab(
    uiState: TranslatorUiState,
    strings: UiStrings,
    onSelectMode: (TranslationMode) -> Unit,
    onSelectTone: (TranslationTone) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onSelectVoiceGender: (VoiceGender) -> Unit,
    onPreviewVoice: () -> Unit,
    onSaveApiKey: (String) -> Unit
) {
    var apiKeyInput by remember(uiState.geminiApiKey) { mutableStateOf(uiState.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.translationModeTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        ModeOptionRow(
            title = if (uiState.appUiLanguage == AppUiLanguage.TR) "Otomatik (Hibrit)" else "Auto (Hybrid)",
            subtitle = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                "İnternet ve API anahtarı varsa Online AI, yoksa anında Offline ML Kit kullanır."
            } else {
                "Uses Online AI when connected with an API key; falls back to Offline ML Kit."
            },
            selected = uiState.translationMode == TranslationMode.AUTO,
            onClick = { onSelectMode(TranslationMode.AUTO) }
        )
        ModeOptionRow(
            title = if (uiState.appUiLanguage == AppUiLanguage.TR) "Sadece Online (Gemini AI)" else "Online Only (Gemini AI)",
            subtitle = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                "Doğal konuşma dili ve deyimler için en yüksek kalite (internet gerekir)."
            } else {
                "Highest quality for natural speech, idioms, and Pinyin/transliteration."
            },
            selected = uiState.translationMode == TranslationMode.ONLINE_ONLY,
            onClick = { onSelectMode(TranslationMode.ONLINE_ONLY) }
        )
        ModeOptionRow(
            title = if (uiState.appUiLanguage == AppUiLanguage.TR) "Sadece Offline (İnternetsiz)" else "Offline Only",
            subtitle = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                "Tamamen cihaz içinde çalışır; indirilen dil paketlerini kullanır."
            } else {
                "Runs fully on-device using downloaded ML Kit language packs."
            },
            selected = uiState.translationMode == TranslationMode.OFFLINE_ONLY,
            onClick = { onSelectMode(TranslationMode.OFFLINE_ONLY) }
        )

        // Ceviri Tonu (Samimi / Dogal / Resmi)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.toneTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tones = listOf(
                    TranslationTone.CASUAL to strings.toneCasual,
                    TranslationTone.NORMAL to strings.toneNormal,
                    TranslationTone.FORMAL to strings.toneFormal
                )
                tones.forEach { (tone, label) ->
                    val selected = uiState.translationTone == tone
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTone(tone) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = strings.voiceSettingsTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        SettingSwitchRow(
            title = strings.autoSpeakTitle,
            subtitle = strings.autoSpeakSub,
            checked = uiState.autoSpeak,
            onCheckedChange = onToggleAutoSpeak,
            checkedTrackColor = BasCevirColors.LeftSpeakerAccent
        )

        // Ses Cinsiyeti (Varsayilan / Kadin / Erkek)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.voiceGenderTitle,
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                OutlinedButton(
                    onClick = onPreviewVoice,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = BasCevirColors.RightSpeakerAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = strings.previewVoice,
                        color = BasCevirColors.RightSpeakerAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    VoiceGender.DEFAULT to strings.voiceDefault,
                    VoiceGender.FEMALE to strings.voiceFemale,
                    VoiceGender.MALE to strings.voiceMale
                )
                options.forEach { (gender, label) ->
                    val selected = uiState.voiceGender == gender
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectVoiceGender(gender) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                maxLines = 1,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.RightSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.RightSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Konusma Hizi (0.50x - 1.50x + Hizli On Ayarlar)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val formattedRate = ((uiState.speechRate * 100).roundToInt() / 100f)
            val rateLabel = when {
                formattedRate <= 0.65f -> strings.rateVerySlow
                formattedRate <= 0.85f -> strings.rateSlow
                formattedRate <= 1.10f -> strings.rateNormal
                else -> strings.rateFast
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.speechRateTitle,
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = "$rateLabel (${formattedRate}x)",
                    color = BasCevirColors.LeftSpeakerAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }

            Slider(
                value = uiState.speechRate,
                onValueChange = { raw ->
                    val snapped = ((raw * 20).roundToInt() / 20f).coerceIn(0.50f, 1.50f)
                    onChangeSpeechRate(snapped)
                },
                valueRange = 0.50f..1.50f,
                steps = 19,
                colors = SliderDefaults.colors(
                    thumbColor = BasCevirColors.LeftSpeakerAccent,
                    activeTrackColor = BasCevirColors.LeftSpeakerAccent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    0.60f to strings.rateVerySlow,
                    0.80f to strings.rateSlow,
                    1.00f to strings.rateNormal,
                    1.25f to strings.rateFast
                )
                presets.forEach { (rate, label) ->
                    val isPresetActive = abs(uiState.speechRate - rate) < 0.03f
                    FilterChip(
                        selected = isPresetActive,
                        onClick = { onChangeSpeechRate(rate) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Opsiyonel Gemini API Anahtari
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(14.dp)
        ) {
            Text(
                text = strings.apiKeyTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = if (uiState.hasEffectiveOnlineKey) {
                    if (uiState.appUiLanguage == AppUiLanguage.TR) "Aktif anahtar tanımlı. Online mod hazır."
                    else "API key active. Online AI mode is ready."
                } else {
                    if (uiState.appUiLanguage == AppUiLanguage.TR) {
                        "Boş bırakılırsa Hibrit mod otomatik olarak Offline ML Kit paketlerini kullanır."
                    } else {
                        "If left empty, Hybrid mode automatically uses Offline ML Kit packs."
                    }
                },
                color = BasCevirColors.TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                placeholder = { Text("AIza...") },
                singleLine = true,
                visualTransformation = if (showApiKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BasCevirColors.RightSpeakerAccent,
                    unfocusedBorderColor = BasCevirColors.Border,
                    focusedTextColor = BasCevirColors.TextPrimary,
                    unfocusedTextColor = BasCevirColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onSaveApiKey(apiKeyInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.RightSpeakerAccent,
                    contentColor = BasCevirColors.OnAccent
                ),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GeneralAndAboutTab(
    uiState: TranslatorUiState,
    strings: UiStrings,
    onSelectAppUiLanguage: (AppUiLanguage) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleSaveHistory: (Boolean) -> Unit,
    onToggleVolumePtt: (Boolean) -> Unit,
    onBackupExport: () -> Unit,
    onBackupImport: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetSettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onStartUpdate: () -> Unit
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.generalTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        // Uygulama Arayuz Dili (Turkce / English)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.appLanguageTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppUiLanguage.entries.forEach { lang ->
                    val selected = uiState.appUiLanguage == lang
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectAppUiLanguage(lang) },
                        label = {
                            Text(
                                text = lang.label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.RightSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.RightSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Tema secimi (Sistem / Koyu / Acik)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.themeTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val themeOptions = listOf(
                    AppThemeMode.SYSTEM to strings.themeSystem,
                    AppThemeMode.DARK to strings.themeDark,
                    AppThemeMode.LIGHT to strings.themeLight
                )
                themeOptions.forEach { (mode, label) ->
                    val selected = uiState.themeMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectThemeMode(mode) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.RightSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.RightSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Yazi Boyutu secimi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.fontSizeTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sizeOptions = listOf(
                    FontScaleOption.SMALL to strings.fontSmall,
                    FontScaleOption.NORMAL to strings.fontNormal,
                    FontScaleOption.LARGE to strings.fontLarge
                )
                sizeOptions.forEach { (option, label) ->
                    val selected = uiState.fontScale == option
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFontScale(option) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.22f),
                            selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        SettingSwitchRow(
            title = strings.hapticTitle,
            subtitle = strings.hapticSub,
            checked = uiState.hapticEnabled,
            onCheckedChange = onToggleHaptic,
            checkedTrackColor = BasCevirColors.RightSpeakerAccent
        )

        SettingSwitchRow(
            title = strings.keepScreenOnTitle,
            subtitle = strings.keepScreenOnSub,
            checked = uiState.keepScreenOnEnabled,
            onCheckedChange = onToggleKeepScreenOn,
            checkedTrackColor = BasCevirColors.RightSpeakerAccent
        )

        SettingSwitchRow(
            title = strings.saveHistoryTitle,
            subtitle = strings.saveHistorySub,
            checked = uiState.saveHistoryEnabled,
            onCheckedChange = onToggleSaveHistory,
            checkedTrackColor = BasCevirColors.OnlineGreen
        )

        SettingSwitchRow(
            title = strings.volumePttTitle,
            subtitle = strings.volumePttSub,
            checked = uiState.volumeButtonPttEnabled,
            onCheckedChange = onToggleVolumePtt,
            checkedTrackColor = BasCevirColors.LeftSpeakerAccent
        )

        // Yedekle / Geri Yukle (JSON)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBackupExport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.backupExport,
                    color = BasCevirColors.TextPrimary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = onBackupImport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = strings.backupImport,
                    color = BasCevirColors.TextPrimary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        OutlinedButton(
            onClick = onReplayOnboarding,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = strings.replayOnboarding,
                color = BasCevirColors.RightSpeakerAccent,
                fontSize = 13.sp
            )
        }

        OutlinedButton(
            onClick = { showResetConfirm = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                tint = BasCevirColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.resetSettings,
                color = BasCevirColors.TextSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = BasCevirColors.Border)
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = strings.aboutTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BasCevirColors.SurfaceElevated)
                .border(1.dp, BasCevirColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasCevirLogoMark(size = 52.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.appName,
                        color = BasCevirColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        color = BasCevirColors.RightSpeakerAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                text = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                    "İki farklı dil konuşan kişinin tek telefon üzerinden anlık, çift yönlü, Online AI ve Offline ML Kit destekli sesli ve kameralı iletişim kurması için geliştirilmiş açık kaynak çeviri uygulaması."
                } else {
                    "Open-source real-time bidirectional voice & camera translator powered by Online Gemini AI and Offline Google ML Kit."
                },
                color = BasCevirColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            HorizontalDivider(color = BasCevirColors.Border.copy(alpha = 0.6f))

            AboutInfoRow(label = "Developer", value = "eekilinc")
            AboutInfoRow(label = "Engines", value = "ML Kit OCR & Translate · Gemini AI")
            AboutInfoRow(label = "Stack", value = "Kotlin · Jetpack Compose · M3")

            HorizontalDivider(color = BasCevirColors.Border.copy(alpha = 0.6f))

            if (BuildConfig.SELF_UPDATE_ENABLED) {
                val updateStatusText = when (val st = uiState.updateState) {
                    is UpdateCheckState.Idle -> "GitHub Releases"
                    is UpdateCheckState.Checking -> strings.checkingUpdates
                    is UpdateCheckState.UpToDate -> "v${st.currentVersion} ✓"
                    is UpdateCheckState.Available -> "${st.release.tagName}"
                    is UpdateCheckState.Downloading -> "%${(st.progress * 100).toInt()}"
                    is UpdateCheckState.ReadyToInstall -> "${st.release.tagName} ✓"
                    is UpdateCheckState.Error -> st.message
                }
                val canInstallOrUpdate = uiState.updateState is UpdateCheckState.Available ||
                    uiState.updateState is UpdateCheckState.ReadyToInstall

                Button(
                    onClick = if (canInstallOrUpdate) onStartUpdate else onCheckForUpdates,
                    enabled = uiState.updateState !is UpdateCheckState.Checking &&
                        uiState.updateState !is UpdateCheckState.Downloading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canInstallOrUpdate) {
                            BasCevirColors.LeftSpeakerAccent
                        } else {
                            BasCevirColors.RightSpeakerAccent
                        },
                        contentColor = BasCevirColors.OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (uiState.updateState) {
                            is UpdateCheckState.Checking -> strings.checkingUpdates
                            is UpdateCheckState.Available -> strings.downloadAndInstall
                            is UpdateCheckState.Downloading -> strings.downloading
                            is UpdateCheckState.ReadyToInstall -> strings.startInstall
                            else -> strings.checkUpdates
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = updateStatusText,
                    color = if (uiState.updateState is UpdateCheckState.Error) {
                        BasCevirColors.ErrorRed
                    } else {
                        BasCevirColors.TextSecondary
                    },
                    fontSize = 11.sp
                )
            } else {
                Button(
                    onClick = {
                        val playIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}")
                        )
                        runCatching { context.startActivity(playIntent) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BasCevirColors.RightSpeakerAccent,
                        contentColor = BasCevirColors.OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                            "Google Play'de Görüntüle"
                        } else {
                            "View on Google Play"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val privacyIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(BuildConfig.PRIVACY_POLICY_URL)
                    )
                    runCatching { context.startActivity(privacyIntent) }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                        "Gizlilik Politikası"
                    } else {
                        "Privacy Policy"
                    },
                    color = BasCevirColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = BasCevirColors.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/eekilinc/BasCevir")
                    )
                    runCatching { context.startActivity(intent) }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "GitHub · github.com/eekilinc/BasCevir",
                    color = BasCevirColors.RightSpeakerAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = BasCevirColors.RightSpeakerAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = BasCevirColors.Surface,
            title = {
                Text(
                    text = strings.resetConfirmTitle,
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.resetConfirmMessage,
                    color = BasCevirColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetSettings()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BasCevirColors.LeftSpeakerAccent,
                        contentColor = BasCevirColors.OnAccent
                    )
                ) {
                    Text(strings.resetButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel, color = BasCevirColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AboutInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = BasCevirColors.TextSecondary,
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = BasCevirColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkedTrackColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BasCevirColors.SurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = BasCevirColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = checkedTrackColor)
        )
    }
}

@Composable
private fun ModeOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) BasCevirColors.RightSpeakerAccent.copy(alpha = 0.14f)
                else BasCevirColors.SurfaceElevated
            )
            .border(
                width = 1.dp,
                color = if (selected) BasCevirColors.RightSpeakerAccent else BasCevirColors.Border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = BasCevirColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        if (selected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = BasCevirColors.RightSpeakerAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun OfflinePacksTab(
    uiState: TranslatorUiState,
    strings: UiStrings,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit
) {
    val context = LocalContext.current
    val activeCodes = setOf(uiState.leftLanguage.mlKitCode, uiState.rightLanguage.mlKitCode)
    val uniqueLanguages: List<SupportedLanguage> = remember(uiState.leftLanguage, uiState.rightLanguage) {
        val byCode = SupportedLanguages.all.distinctBy { it.mlKitCode }
        val active = byCode.filter { it.mlKitCode in activeCodes }
        val rest = byCode.filterNot { it.mlKitCode in activeCodes }
        active + rest
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Offline Ses & Ceviri Teshis Karti
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .border(1.dp, BasCevirColors.Border, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = strings.diagnosticsTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            listOf(uiState.leftLanguage, uiState.rightLanguage).forEach { lang ->
                val mlOk = lang.mlKitCode in uiState.downloadedMlKitCodes
                val ttsOk = uiState.ttsLanguageAvailability[lang.id] == true
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lang.displayName,
                        color = BasCevirColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Çeviri: ${if (mlOk) "✓" else "✗"}  ·  TTS: ${if (ttsOk) "✓" else "?"}",
                        color = if (mlOk && ttsOk) BasCevirColors.OnlineGreen else BasCevirColors.OfflineOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.openTtsSettings, fontSize = 11.sp, color = BasCevirColors.RightSpeakerAccent)
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.openVoiceSettings, fontSize = 11.sp, color = BasCevirColors.LeftSpeakerAccent)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        SettingSwitchRow(
            title = strings.wifiOnlyTitle,
            subtitle = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                "~30 MB / paket"
            } else {
                "~30 MB per pack"
            },
            checked = uiState.wifiOnlyDownload,
            onCheckedChange = onToggleWifiOnly,
            checkedTrackColor = BasCevirColors.OnlineGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uniqueLanguages, key = { it.mlKitCode }) { lang ->
                val isDownloaded = lang.mlKitCode in uiState.downloadedMlKitCodes
                val isDownloading = lang.mlKitCode in uiState.downloadingMlKitCodes
                val isActivePair = lang.mlKitCode in activeCodes

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BasCevirColors.SurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (isActivePair) {
                                BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.45f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isActivePair) "${lang.displayName} ★" else lang.displayName,
                            color = BasCevirColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when {
                                isDownloading -> strings.downloading
                                isDownloaded -> "Offline ✓ · ~30 MB"
                                else -> "~30 MB"
                            },
                            color = if (isDownloaded) BasCevirColors.OnlineGreen else BasCevirColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    when {
                        isDownloading -> {
                            CircularProgressIndicator(
                                color = BasCevirColors.RightSpeakerAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        isDownloaded -> {
                            IconButton(onClick = { onDeleteModel(lang.mlKitCode) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.delete,
                                    tint = BasCevirColors.ErrorRed
                                )
                            }
                        }

                        else -> {
                            IconButton(onClick = { onDownloadModel(lang.mlKitCode) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    tint = BasCevirColors.RightSpeakerAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (uiState.appUiLanguage == AppUiLanguage.TR) {
                "İpucu: İnternetsiz ses tanıma için telefonun Ayarlar → Google Sesle Yazma → Çevrimdışı konuşma tanıma bölümünden de ilgili dilleri indirmeniz önerilir."
            } else {
                "Tip: For offline speech-to-text, also download offline voice packs in Android Settings → Google Voice Typing."
            },
            color = BasCevirColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

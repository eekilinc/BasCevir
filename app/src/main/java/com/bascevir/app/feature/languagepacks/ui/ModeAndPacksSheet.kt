package com.bascevir.app.feature.languagepacks.ui

import android.content.Intent
import android.net.Uri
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
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.core.theme.BasCevirLogoMark
import com.bascevir.app.core.update.UpdateCheckState
import com.bascevir.app.feature.translator.domain.AppThemeMode
import com.bascevir.app.feature.translator.domain.FontScaleOption
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslatorUiState
import com.bascevir.app.feature.translator.domain.VoiceGender
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeAndPacksSheet(
    uiState: TranslatorUiState,
    initialTab: Int = 0,
    onSelectMode: (TranslationMode) -> Unit,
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
                    text = { Text("Ses & Mod", maxLines = 1, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Paketler", maxLines = 1, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Genel & Hakkında", maxLines = 1, fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> ModeAndSettingsTab(
                    uiState = uiState,
                    onSelectMode = onSelectMode,
                    onToggleAutoSpeak = onToggleAutoSpeak,
                    onChangeSpeechRate = onChangeSpeechRate,
                    onSelectVoiceGender = onSelectVoiceGender,
                    onPreviewVoice = onPreviewVoice,
                    onSaveApiKey = onSaveApiKey
                )

                1 -> OfflinePacksTab(
                    uiState = uiState,
                    onToggleWifiOnly = onToggleWifiOnly,
                    onDownloadModel = onDownloadModel,
                    onDeleteModel = onDeleteModel
                )

                else -> GeneralAndAboutTab(
                    uiState = uiState,
                    onSelectThemeMode = onSelectThemeMode,
                    onSelectFontScale = onSelectFontScale,
                    onToggleHaptic = onToggleHaptic,
                    onToggleKeepScreenOn = onToggleKeepScreenOn,
                    onToggleSaveHistory = onToggleSaveHistory,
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
    onSelectMode: (TranslationMode) -> Unit,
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
            text = "Çeviri Çalışma Modu",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        ModeOptionRow(
            title = "Otomatik (Hibrit)",
            subtitle = "İnternet ve API anahtarı varsa Online AI, yoksa anında Offline ML Kit kullanır.",
            selected = uiState.translationMode == TranslationMode.AUTO,
            onClick = { onSelectMode(TranslationMode.AUTO) }
        )
        ModeOptionRow(
            title = "Sadece Online (Gemini AI)",
            subtitle = "Doğal konuşma dili ve deyimler için en yüksek kalite (internet gerekir).",
            selected = uiState.translationMode == TranslationMode.ONLINE_ONLY,
            onClick = { onSelectMode(TranslationMode.ONLINE_ONLY) }
        )
        ModeOptionRow(
            title = "Sadece Offline (İnternetsiz)",
            subtitle = "Tamamen cihaz içinde çalışır; indirilen dil paketlerini kullanır.",
            selected = uiState.translationMode == TranslationMode.OFFLINE_ONLY,
            onClick = { onSelectMode(TranslationMode.OFFLINE_ONLY) }
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Seslendirme Ayarları",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        SettingSwitchRow(
            title = "Otomatik Seslendirme",
            subtitle = "Çeviri tamamlanınca hedef dilde hemen oku",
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
                    text = "Ses Seçimi (Kadın / Erkek)",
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
                        text = "Sesi Dene",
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
                    VoiceGender.DEFAULT to "Varsayılan",
                    VoiceGender.FEMALE to "Kadın",
                    VoiceGender.MALE to "Erkek"
                )
                options.forEach { (gender, label) ->
                    val selected = uiState.voiceGender == gender
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectVoiceGender(gender) },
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
            Text(
                text = "Cihazdaki yüklü seslere göre seçer; tek ses varsa doğal ton uyarlaması uygular.",
                color = BasCevirColors.TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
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
                formattedRate <= 0.65f -> "Çok Yavaş"
                formattedRate <= 0.85f -> "Yavaş"
                formattedRate <= 1.10f -> "Normal"
                else -> "Hızlı"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Seslendirme Hızı",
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
                    0.60f to "Çok Yavaş",
                    0.80f to "Yavaş",
                    1.00f to "Normal",
                    1.25f to "Hızlı"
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
                text = "Gemini API Anahtarı (Online AI için)",
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Text(
                text = if (uiState.hasEffectiveOnlineKey) {
                    "Aktif anahtar tanımlı. Online mod hazır."
                } else {
                    "Boş bırakılırsa Hibrit mod otomatik olarak Offline ML Kit paketlerini kullanır."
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
                            contentDescription = "Göster/Gizle"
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
                Text("Kaydet", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GeneralAndAboutTab(
    uiState: TranslatorUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectFontScale: (FontScaleOption) -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleSaveHistory: (Boolean) -> Unit,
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
            text = "Görünüm & Genel Ayarlar",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )

        // Tema secimi (Sistem / Koyu / Acik)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Uygulama Teması",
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
                    AppThemeMode.SYSTEM to "Sistem",
                    AppThemeMode.DARK to "Koyu",
                    AppThemeMode.LIGHT to "Açık"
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

        // Yazi Boyutu secimi (Kucuk / Normal / Buyuk)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Çeviri Yazı Boyutu",
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontScaleOption.entries.forEach { option ->
                    val selected = uiState.fontScale == option
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFontScale(option) },
                        label = {
                            Text(
                                text = option.label,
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
            title = "Titreşim (Dokunsal Geri Bildirim)",
            subtitle = "Mikrofona basarken ve bırakırken hafif titreşim ver",
            checked = uiState.hapticEnabled,
            onCheckedChange = onToggleHaptic,
            checkedTrackColor = BasCevirColors.RightSpeakerAccent
        )

        SettingSwitchRow(
            title = "Konuşurken Ekranı Açık Tut",
            subtitle = "Dinleme ve seslendirme sırasında ekranın kararmasını önler",
            checked = uiState.keepScreenOnEnabled,
            onCheckedChange = onToggleKeepScreenOn,
            checkedTrackColor = BasCevirColors.RightSpeakerAccent
        )

        SettingSwitchRow(
            title = "Sohbet Geçmişini Kaydet",
            subtitle = "Uygulama kapansa bile son 200 çeviri cihazda saklanır",
            checked = uiState.saveHistoryEnabled,
            onCheckedChange = onToggleSaveHistory,
            checkedTrackColor = BasCevirColors.OnlineGreen
        )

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
                text = "Ayarları Varsayılana Sıfırla",
                color = BasCevirColors.TextSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = BasCevirColors.Border)
        Spacer(modifier = Modifier.height(4.dp))

        // Hakkinda (About) Bolumu
        Text(
            text = "Hakkında",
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
                        text = "BasÇevir",
                        color = BasCevirColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Sürüm v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        color = BasCevirColors.RightSpeakerAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                text = "İki farklı dil konuşan kişinin tek telefon üzerinden anlık, çift yönlü, Online AI ve Offline ML Kit destekli sesli iletişim kurması için geliştirilmiş açık kaynak çeviri uygulaması.",
                color = BasCevirColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            HorizontalDivider(color = BasCevirColors.Border.copy(alpha = 0.6f))

            AboutInfoRow(label = "Geliştirici", value = "eekilinc")
            AboutInfoRow(label = "Çeviri Motorları", value = "Google ML Kit (Offline) · Gemini AI")
            AboutInfoRow(label = "Teknoloji", value = "Kotlin · Jetpack Compose · Material 3")

            HorizontalDivider(color = BasCevirColors.Border.copy(alpha = 0.6f))

            // Uygulama Ici Guncelleme Kart Satiri
            val updateStatusText = when (val st = uiState.updateState) {
                is UpdateCheckState.Idle -> "GitHub Releases üzerinden kontrol et"
                is UpdateCheckState.Checking -> "Yeni sürüm kontrol ediliyor..."
                is UpdateCheckState.UpToDate -> "En güncel sürümü kullanıyorsunuz (v${st.currentVersion})"
                is UpdateCheckState.Available -> "Yeni sürüm bulundu: ${st.release.tagName}"
                is UpdateCheckState.Downloading -> "İndiriliyor: %${(st.progress * 100).toInt()}"
                is UpdateCheckState.ReadyToInstall -> "${st.release.tagName} indirildi · Kuruluma hazır"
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
                        is UpdateCheckState.Checking -> "Kontrol Ediliyor..."
                        is UpdateCheckState.Available -> "Güncellemeyi İndir & Kur"
                        is UpdateCheckState.Downloading -> "İndiriliyor..."
                        is UpdateCheckState.ReadyToInstall -> "Kurulumu Başlat"
                        else -> "Güncellemeleri Denetle"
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

            HorizontalDivider(color = BasCevirColors.Border.copy(alpha = 0.6f))

            Text(
                text = "Hızlı İpuçları",
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Text(
                text = "• Kısa dokunuşla mikrofonu aç/kapat, basılı tutunca bırakana kadar konuş.\n" +
                    "• Çeviri metnine veya tam ekran ikonuna dokunarak karşı tarafa dev puntoyla göster.\n" +
                    "• Üst soldaki döndürme ikonuyla masada Yüz Yüze (180°) modu açabilirsin.",
                color = BasCevirColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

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
                    text = "Ayarları Sıfırla?",
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tema, ses hızı, ses seçimi ve genel tercihler varsayılan değerlere döner (kayıtlı API anahtarınız korunur).",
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
                    Text("Sıfırla", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("İptal", color = BasCevirColors.TextSecondary)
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
                contentDescription = "Seçili",
                tint = BasCevirColors.RightSpeakerAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun OfflinePacksTab(
    uiState: TranslatorUiState,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit
) {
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
        SettingSwitchRow(
            title = "Yalnızca Wi-Fi ile indir",
            subtitle = if (uiState.wifiOnlyDownload) {
                "Her paket ~30 MB · Mobil veriyle indirmek için kapatın"
            } else {
                "Mobil veri ve Wi-Fi üzerinden indirilebilir (~30 MB)"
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
                            text = if (isActivePair) "${lang.displayName} (Seçili)" else lang.displayName,
                            color = BasCevirColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when {
                                isDownloading -> "İndiriliyor..."
                                isDownloaded -> "Offline hazır · ~30 MB"
                                else -> "İndirilmedi · ~30 MB"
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
                                    contentDescription = "Paketi Sil",
                                    tint = BasCevirColors.ErrorRed
                                )
                            }
                        }

                        else -> {
                            IconButton(onClick = { onDownloadModel(lang.mlKitCode) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Paketi İndir",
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
            text = "İpucu: İnternetsiz ses tanıma için telefonun Ayarlar → Google Sesle Yazma → Çevrimdışı konuşma tanıma bölümünden de ilgili dilleri indirmeniz önerilir.",
            color = BasCevirColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

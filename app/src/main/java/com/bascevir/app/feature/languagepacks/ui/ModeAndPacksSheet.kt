package com.bascevir.app.feature.languagepacks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslatorUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeAndPacksSheet(
    uiState: TranslatorUiState,
    initialTab: Int = 0,
    onSelectMode: (TranslationMode) -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onDownloadModel: (String) -> Unit,
    onDeleteModel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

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
                    text = { Text("Mod & Ayarlar") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Offline Paketler") }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                ModeAndSettingsTab(
                    uiState = uiState,
                    onSelectMode = onSelectMode,
                    onToggleAutoSpeak = onToggleAutoSpeak,
                    onChangeSpeechRate = onChangeSpeechRate,
                    onSaveApiKey = onSaveApiKey
                )
            } else {
                OfflinePacksTab(
                    uiState = uiState,
                    onToggleWifiOnly = onToggleWifiOnly,
                    onDownloadModel = onDownloadModel,
                    onDeleteModel = onDeleteModel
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

        // Otomatik Seslendirme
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
                    text = "Otomatik Seslendirme",
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = "Çeviri tamamlanınca hedef dilde hemen oku",
                    color = BasCevirColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = uiState.autoSpeak,
                onCheckedChange = onToggleAutoSpeak,
                colors = SwitchDefaults.colors(checkedTrackColor = BasCevirColors.LeftSpeakerAccent)
            )
        }

        // Konusma Hizi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val formattedRate = ((uiState.speechRate * 100).roundToInt() / 100f)
            Text(
                text = "Seslendirme Hızı: ${formattedRate}x",
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Slider(
                value = uiState.speechRate,
                onValueChange = onChangeSpeechRate,
                valueRange = 0.75f..1.25f,
                steps = 4,
                colors = SliderDefaults.colors(
                    thumbColor = BasCevirColors.RightSpeakerAccent,
                    activeTrackColor = BasCevirColors.RightSpeakerAccent
                )
            )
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
                    contentColor = Color(0xFF0B1520)
                ),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Kaydet", fontWeight = FontWeight.Bold)
            }
        }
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
                    text = "Yalnızca Wi-Fi ile indir",
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = "Her offline dil paketi yaklaşık ~30 MB yer kaplar",
                    color = BasCevirColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = uiState.wifiOnlyDownload,
                onCheckedChange = onToggleWifiOnly,
                colors = SwitchDefaults.colors(checkedTrackColor = BasCevirColors.OnlineGreen)
            )
        }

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
    }
}

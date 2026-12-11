package com.bascevir.app.feature.translator.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.languagepacks.ui.ModeAndPacksSheet
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.ui.components.ConversationFeed
import com.bascevir.app.feature.translator.ui.components.DualMicDock
import com.bascevir.app.feature.translator.ui.components.LanguagePickerSheet
import com.bascevir.app.feature.translator.ui.components.LanguageSelectorBar
import com.bascevir.app.feature.translator.ui.components.TopHeaderBar

@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentView = LocalView.current

    // Dinleme veya seslendirme sirasinda ekran kararmasin
    val keepScreenOn = uiState.phase is SessionPhase.Listening ||
        uiState.phase is SessionPhase.Translating ||
        uiState.phase is SessionPhase.Speaking
    DisposableEffect(currentView, keepScreenOn) {
        currentView.keepScreenOn = keepScreenOn
        onDispose {
            currentView.keepScreenOn = false
        }
    }

    var pickerSide by remember { mutableStateOf<SpeakerSide?>(null) }
    var showModeSheet by remember { mutableStateOf(false) }
    var modeSheetInitialTab by remember { mutableIntStateOf(0) }
    var showKeyboardDialog by remember { mutableStateOf(false) }
    var pendingMicSideAfterPermission by remember { mutableStateOf<SpeakerSide?>(null) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        val side = pendingMicSideAfterPermission
        pendingMicSideAfterPermission = null
        if (granted && side != null) {
            viewModel.onMicPressStart(side)
        } else if (!granted) {
            Toast.makeText(
                context,
                "Sesli çeviri için mikrofon izni gereklidir.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun requestMicPermission(side: SpeakerSide) {
        pendingMicSideAfterPermission = side
        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasCevirColors.Background)
            .safeDrawingPadding()
    ) {
        TopHeaderBar(
            translationMode = uiState.translationMode,
            isOnline = uiState.isOnline,
            hasOnlineApiKey = uiState.hasEffectiveOnlineKey,
            hasMessages = uiState.messages.isNotEmpty(),
            faceToFaceMode = uiState.faceToFaceMode,
            onClearMessages = viewModel::clearMessages,
            onToggleFaceToFace = viewModel::toggleFaceToFaceMode,
            onOpenModeAndPacks = {
                viewModel.refreshDownloadedModels()
                modeSheetInitialTab = 0
                showModeSheet = true
            }
        )

        LanguageSelectorBar(
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            downloadedMlKitCodes = uiState.downloadedMlKitCodes,
            onLeftClick = { pickerSide = SpeakerSide.LEFT },
            onRightClick = { pickerSide = SpeakerSide.RIGHT },
            onSwapClick = viewModel::swapLanguages
        )

        if (uiState.faceToFaceMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BasCevirColors.RightSpeakerAccent.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Yüz Yüze Mod açık · Sol kartlar karşı taraf için 180° çevrili",
                    color = BasCevirColors.RightSpeakerAccent,
                    fontSize = 11.sp
                )
                Text(
                    text = "Kapat",
                    color = BasCevirColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = viewModel::toggleFaceToFaceMode)
                )
            }
        }

        ConversationFeed(
            messages = uiState.messages,
            phase = uiState.phase,
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            faceToFaceMode = uiState.faceToFaceMode,
            onReplayMessage = viewModel::speakMessage,
            onCopyText = { text ->
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("BasÇevir", text))
                Toast.makeText(context, "Çeviri kopyalandı", Toast.LENGTH_SHORT).show()
            },
            onDeleteMessage = viewModel::deleteMessage,
            onCancelListening = viewModel::cancelListening,
            modifier = Modifier.weight(1f)
        )

        val errorPhase = uiState.phase as? SessionPhase.Error
        if (errorPhase != null) {
            ErrorBanner(
                errorPhase = errorPhase,
                onDownloadMissingModels = {
                    viewModel.downloadOfflineModels(errorPhase.missingModelCodes)
                    modeSheetInitialTab = 1
                    showModeSheet = true
                },
                onDismiss = viewModel::dismissError
            )
        }

        DualMicDock(
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            phase = uiState.phase,
            hasMicPermission = hasMicPermission,
            onRequestMicPermission = ::requestMicPermission,
            onMicPressStart = viewModel::onMicPressStart,
            onMicEnterPushToTalk = viewModel::markPushToTalkActive,
            onMicStopAndTranslate = viewModel::stopListeningAndTranslate,
            onOpenKeyboardInput = { showKeyboardDialog = true }
        )
    }

    pickerSide?.let { side ->
        LanguagePickerSheet(
            side = side,
            selectedLanguage = if (side == SpeakerSide.LEFT) uiState.leftLanguage else uiState.rightLanguage,
            downloadedMlKitCodes = uiState.downloadedMlKitCodes,
            onSelect = { lang -> viewModel.selectLanguage(side, lang) },
            onDismiss = { pickerSide = null }
        )
    }

    if (showModeSheet) {
        ModeAndPacksSheet(
            uiState = uiState,
            initialTab = modeSheetInitialTab,
            onSelectMode = viewModel::setTranslationMode,
            onToggleAutoSpeak = viewModel::setAutoSpeak,
            onChangeSpeechRate = viewModel::setSpeechRate,
            onSelectVoiceGender = viewModel::setVoiceGender,
            onPreviewVoice = viewModel::previewVoice,
            onSaveApiKey = { key ->
                viewModel.setGeminiApiKey(key)
                Toast.makeText(context, "API anahtarı kaydedildi", Toast.LENGTH_SHORT).show()
            },
            onToggleWifiOnly = viewModel::setWifiOnlyDownload,
            onDownloadModel = { code -> viewModel.downloadOfflineModels(listOf(code)) },
            onDeleteModel = viewModel::deleteOfflineModel,
            onDismiss = { showModeSheet = false }
        )
    }

    if (showKeyboardDialog) {
        KeyboardTranslateDialog(
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            onTranslate = { side, text ->
                viewModel.translateTypedText(side, text)
                showKeyboardDialog = false
            },
            onDismiss = { showKeyboardDialog = false }
        )
    }
}

@Composable
private fun ErrorBanner(
    errorPhase: SessionPhase.Error,
    onDownloadMissingModels: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(BasCevirColors.ErrorRed.copy(alpha = 0.14f))
            .border(1.dp, BasCevirColors.ErrorRed.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = errorPhase.message,
                color = BasCevirColors.TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Kapat",
                    tint = BasCevirColors.TextSecondary
                )
            }
        }
        if (errorPhase.missingModelCodes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onDownloadMissingModels,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.OfflineOrange,
                    contentColor = Color(0xFF0D0F14)
                )
            ) {
                Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Offline Paketleri İndir", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KeyboardTranslateDialog(
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    onTranslate: (SpeakerSide, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSide by remember { mutableStateOf(SpeakerSide.LEFT) }
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BasCevirColors.Surface,
        title = {
            Text(
                text = "Yazarak Çevir",
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedSide == SpeakerSide.LEFT,
                        onClick = { selectedSide = SpeakerSide.LEFT },
                        label = { Text(leftLanguage.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.25f),
                            selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                        )
                    )
                    FilterChip(
                        selected = selectedSide == SpeakerSide.RIGHT,
                        onClick = { selectedSide = SpeakerSide.RIGHT },
                        label = { Text(rightLanguage.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BasCevirColors.RightSpeakerAccent.copy(alpha = 0.25f),
                            selectedLabelColor = BasCevirColors.RightSpeakerAccent
                        )
                    )
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Çevrilecek cümleyi yazın...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BasCevirColors.RightSpeakerAccent,
                        unfocusedBorderColor = BasCevirColors.Border,
                        focusedTextColor = BasCevirColors.TextPrimary,
                        unfocusedTextColor = BasCevirColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onTranslate(selectedSide, text) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.RightSpeakerAccent,
                    contentColor = Color(0xFF0B1520)
                )
            ) {
                Text("Çevir", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal", color = BasCevirColors.TextSecondary)
            }
        }
    )
}

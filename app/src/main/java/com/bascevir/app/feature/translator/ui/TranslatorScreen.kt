package com.bascevir.app.feature.translator.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.i18n.stringsFor
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.ocr.OcrManager
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.core.update.UpdateCheckState
import com.bascevir.app.feature.languagepacks.ui.ModeAndPacksSheet
import com.bascevir.app.feature.ocr.ui.OcrTranslateDialog
import com.bascevir.app.feature.phrasebook.ui.PhrasebookSheet
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.ui.components.ConversationFeed
import com.bascevir.app.feature.translator.ui.components.DualMicDock
import com.bascevir.app.feature.translator.ui.components.LanguagePickerSheet
import com.bascevir.app.feature.translator.ui.components.LanguageSelectorBar
import com.bascevir.app.feature.translator.ui.components.OnboardingDialog
import com.bascevir.app.feature.translator.ui.components.SplitFaceToFaceView
import com.bascevir.app.feature.translator.ui.components.TopHeaderBar
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel,
    ocrManager: OcrManager
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.appUiLanguage) { stringsFor(uiState.appUiLanguage) }
    val context = LocalContext.current
    val currentView = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = viewModel.buildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                Toast.makeText(context, strings.backupDone, Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, strings.backupFailed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }.getOrDefault("")
                viewModel.restoreFromBackupJson(json).onSuccess {
                    Toast.makeText(context, strings.backupRestored, Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, strings.backupFailed, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val keepScreenOn = uiState.keepScreenOnEnabled && (
        uiState.phase is SessionPhase.Listening ||
            uiState.phase is SessionPhase.Translating ||
            uiState.phase is SessionPhase.Speaking ||
            uiState.faceToFaceMode
        )
    DisposableEffect(currentView, keepScreenOn) {
        currentView.keepScreenOn = keepScreenOn
        onDispose {
            currentView.keepScreenOn = false
        }
    }

    var pickerSide by remember { mutableStateOf<SpeakerSide?>(null) }
    var showModeSheet by remember { mutableStateOf(false) }
    var modeSheetInitialTab by remember { mutableIntStateOf(0) }
    var showPhrasebook by remember { mutableStateOf(false) }
    var showOcrDialog by remember { mutableStateOf(false) }
    var showKeyboardDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var fullscreenMessage by remember { mutableStateOf<TranslationMessage?>(null) }
    var editingMessage by remember { mutableStateOf<TranslationMessage?>(null) }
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
            Toast.makeText(context, strings.micPermissionNeeded, Toast.LENGTH_LONG).show()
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
        if (uiState.faceToFaceMode) {
            SplitFaceToFaceView(
                leftLanguage = uiState.leftLanguage,
                rightLanguage = uiState.rightLanguage,
                messages = uiState.messages,
                phase = uiState.phase,
                strings = strings,
                hasMicPermission = hasMicPermission,
                onRequestMicPermission = ::requestMicPermission,
                onMicPressStart = viewModel::onMicPressStart,
                onMicStopAndTranslate = viewModel::stopListeningAndTranslate,
                onSwapLanguages = viewModel::swapLanguages,
                onReplayMessage = { msg -> viewModel.speakMessage(msg) },
                onExitFaceToFace = viewModel::toggleFaceToFaceMode,
                modifier = Modifier.weight(1f)
            )
        } else {
            val hasUpdateAvailable = uiState.updateState is UpdateCheckState.Available ||
                uiState.updateState is UpdateCheckState.Downloading ||
                uiState.updateState is UpdateCheckState.ReadyToInstall

            TopHeaderBar(
                translationMode = uiState.translationMode,
                isOnline = uiState.isOnline,
                hasOnlineApiKey = uiState.hasEffectiveOnlineKey,
                hasMessages = uiState.messages.isNotEmpty(),
                faceToFaceMode = uiState.faceToFaceMode,
                hasUpdateAvailable = hasUpdateAvailable,
                isSearchOpen = isSearchOpen,
                strings = strings,
                onToggleSearch = {
                    isSearchOpen = !isSearchOpen
                    if (!isSearchOpen) viewModel.setSearchQuery("")
                },
                onRequestClearMessages = { showClearConfirmDialog = true },
                onToggleFaceToFace = viewModel::toggleFaceToFaceMode,
                onOpenPhrasebook = { showPhrasebook = true },
                onOpenModeAndPacks = {
                    viewModel.refreshDownloadedModels()
                    viewModel.refreshTtsAvailability()
                    modeSheetInitialTab = 0
                    showModeSheet = true
                },
                onOpenGeneralSettings = {
                    viewModel.refreshDownloadedModels()
                    viewModel.refreshTtsAvailability()
                    modeSheetInitialTab = 2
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

            // Hizli Dil Cifti Kisayol Cipleri
            if (uiState.recentLanguagePairs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.recentLanguagePairs.forEach { pair ->
                        val lLang = SupportedLanguages.findById(pair.leftLanguageId)
                        val rLang = SupportedLanguages.findById(pair.rightLanguageId)
                        if (lLang != null && rLang != null) {
                            val isActive =
                                (uiState.leftLanguage.id == lLang.id && uiState.rightLanguage.id == rLang.id) ||
                                    (uiState.leftLanguage.id == rLang.id && uiState.rightLanguage.id == lLang.id)
                            val label = "${lLang.bcp47Tag.substringBefore("-").uppercase()} ⇄ ${
                                rLang.bcp47Tag.substringBefore("-").uppercase()
                            }"
                            Text(
                                text = label,
                                color = if (isActive) BasCevirColors.RightSpeakerAccent else BasCevirColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isActive) BasCevirColors.RightSpeakerAccent.copy(alpha = 0.16f)
                                        else BasCevirColors.Surface
                                    )
                                    .border(
                                        1.dp,
                                        if (isActive) BasCevirColors.RightSpeakerAccent.copy(alpha = 0.5f)
                                        else BasCevirColors.Border,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.applyLanguagePairShortcut(pair) }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Gecmiste Arama & Sohbeti Disa Aktarma Cubugu
            if (isSearchOpen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::setSearchQuery,
                        placeholder = { Text(strings.searchHistoryHint, fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BasCevirColors.RightSpeakerAccent,
                            unfocusedBorderColor = BasCevirColors.Border,
                            focusedTextColor = BasCevirColors.TextPrimary,
                            unfocusedTextColor = BasCevirColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val exportText = viewModel.exportConversationAsText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, exportText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.exportChat))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = strings.exportChat,
                            tint = BasCevirColors.LeftSpeakerAccent
                        )
                    }
                }
            }

            if (!uiState.updateBannerDismissed) {
                val availableRelease = when (val st = uiState.updateState) {
                    is UpdateCheckState.Available -> st.release
                    is UpdateCheckState.Downloading -> st.release
                    is UpdateCheckState.ReadyToInstall -> st.release
                    else -> null
                }
                if (availableRelease != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.14f))
                            .border(
                                1.dp,
                                BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.45f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { showUpdateDialog = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = BasCevirColors.LeftSpeakerAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (val st = uiState.updateState) {
                                    is UpdateCheckState.Downloading ->
                                        "${strings.downloading} (${availableRelease.tagName}): %${(st.progress * 100).toInt()}"
                                    is UpdateCheckState.ReadyToInstall ->
                                        strings.updateReadyBanner.format(availableRelease.tagName)
                                    else ->
                                        strings.updateAvailableBanner.format(availableRelease.tagName)
                                },
                                color = BasCevirColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = BasCevirColors.TextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(onClick = viewModel::dismissUpdateBanner)
                        )
                    }
                }
            }

            if (uiState.handsFreeMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BasCevirColors.OnlineGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = null,
                            tint = BasCevirColors.OnlineGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.handsFreeBanner,
                            color = BasCevirColors.OnlineGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = strings.close,
                        color = BasCevirColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = viewModel::toggleHandsFreeMode)
                    )
                }
            }

            val displayedMessages = remember(uiState.messages, uiState.searchQuery) {
                val q = uiState.searchQuery.trim().lowercase()
                if (q.isEmpty()) uiState.messages
                else uiState.messages.filter {
                    it.originalText.lowercase().contains(q) ||
                        it.translatedText.lowercase().contains(q) ||
                        it.transliteration.lowercase().contains(q)
                }
            }

            ConversationFeed(
                messages = displayedMessages,
                phase = uiState.phase,
                leftLanguage = uiState.leftLanguage,
                rightLanguage = uiState.rightLanguage,
                fontScale = uiState.fontScale,
                strings = strings,
                onReplayMessage = { msg -> viewModel.speakMessage(msg) },
                onToggleFavorite = viewModel::toggleFavorite,
                onEditMessage = { editingMessage = it },
                onOpenFullscreen = { fullscreenMessage = it },
                onCopyText = { text ->
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("BasÇevir", text))
                    Toast.makeText(context, strings.copied, Toast.LENGTH_SHORT).show()
                },
                onShareMessage = { msg ->
                    val shareText = buildString {
                        append(msg.originalText)
                        append("\n→ ")
                        append(msg.translatedText)
                        if (msg.transliteration.isNotBlank()) {
                            append("\n(")
                            append(msg.transliteration)
                            append(")")
                        }
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, strings.shareTitle))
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
            } else {
                val willUseOffline = uiState.translationMode == TranslationMode.OFFLINE_ONLY ||
                    !uiState.isOnline ||
                    (uiState.translationMode == TranslationMode.AUTO && !uiState.hasEffectiveOnlineKey)

                val missingActivePacks = buildList {
                    if (uiState.leftLanguage.mlKitCode !in uiState.downloadedMlKitCodes) {
                        add(uiState.leftLanguage)
                    }
                    if (uiState.rightLanguage.mlKitCode != uiState.leftLanguage.mlKitCode &&
                        uiState.rightLanguage.mlKitCode !in uiState.downloadedMlKitCodes
                    ) {
                        add(uiState.rightLanguage)
                    }
                }
                val anyDownloading = missingActivePacks.any { it.mlKitCode in uiState.downloadingMlKitCodes }

                if (willUseOffline && missingActivePacks.isNotEmpty()) {
                    val names = missingActivePacks.joinToString(" & ") { it.displayName }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BasCevirColors.OfflineOrange.copy(alpha = 0.14f))
                            .border(
                                1.dp,
                                BasCevirColors.OfflineOrange.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (!anyDownloading) {
                                    viewModel.downloadOfflineModels(missingActivePacks.map { it.mlKitCode })
                                }
                                modeSheetInitialTab = 1
                                showModeSheet = true
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (anyDownloading) {
                                "${strings.downloading} ($names)..."
                            } else {
                                strings.offlinePackMissing.format(names)
                            },
                            color = BasCevirColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download",
                            tint = BasCevirColors.OfflineOrange,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            DualMicDock(
                leftLanguage = uiState.leftLanguage,
                rightLanguage = uiState.rightLanguage,
                phase = uiState.phase,
                hasMicPermission = hasMicPermission,
                hapticEnabled = uiState.hapticEnabled,
                handsFreeMode = uiState.handsFreeMode,
                strings = strings,
                onRequestMicPermission = ::requestMicPermission,
                onMicPressStart = viewModel::onMicPressStart,
                onMicEnterPushToTalk = viewModel::markPushToTalkActive,
                onMicStopAndTranslate = viewModel::stopListeningAndTranslate,
                onOpenKeyboardInput = { showKeyboardDialog = true },
                onOpenCameraOcr = { showOcrDialog = true },
                onToggleHandsFree = viewModel::toggleHandsFreeMode
            )
        }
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

    if (showPhrasebook) {
        PhrasebookSheet(
            favorites = uiState.favorites,
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            strings = strings,
            onSpeakPhrase = viewModel::speakFavorite,
            onAddToChat = { viewModel.addPhraseToConversation(it) },
            onAddCustomPhrase = viewModel::addCustomPhrase,
            onDeleteFavorite = viewModel::deleteFavorite,
            onDismiss = { showPhrasebook = false }
        )
    }

    if (showOcrDialog) {
        OcrTranslateDialog(
            ocrManager = ocrManager,
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            strings = strings,
            onTranslate = { side, text ->
                viewModel.translateTypedText(side, text)
                showOcrDialog = false
            },
            onDismiss = { showOcrDialog = false }
        )
    }

    if (showModeSheet) {
        ModeAndPacksSheet(
            uiState = uiState,
            strings = strings,
            initialTab = modeSheetInitialTab,
            onSelectMode = viewModel::setTranslationMode,
            onSelectTone = viewModel::setTranslationTone,
            onSelectAppUiLanguage = viewModel::setAppUiLanguage,
            onToggleAutoSpeak = viewModel::setAutoSpeak,
            onChangeSpeechRate = viewModel::setSpeechRate,
            onSelectVoiceGender = viewModel::setVoiceGender,
            onPreviewVoice = viewModel::previewVoice,
            onSaveApiKey = { key ->
                viewModel.setGeminiApiKey(key)
                Toast.makeText(context, strings.apiKeySaved, Toast.LENGTH_SHORT).show()
            },
            onToggleWifiOnly = viewModel::setWifiOnlyDownload,
            onDownloadModel = { code -> viewModel.downloadOfflineModels(listOf(code)) },
            onDeleteModel = viewModel::deleteOfflineModel,
            onSelectThemeMode = viewModel::setThemeMode,
            onSelectFontScale = viewModel::setFontScale,
            onToggleHaptic = viewModel::setHapticEnabled,
            onToggleKeepScreenOn = viewModel::setKeepScreenOnEnabled,
            onToggleSaveHistory = viewModel::setSaveHistoryEnabled,
            onToggleVolumePtt = viewModel::setVolumeButtonPttEnabled,
            onBackupExport = { backupExportLauncher.launch("bascevir-backup.json") },
            onBackupImport = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
            onReplayOnboarding = {
                showModeSheet = false
                viewModel.showOnboardingAgain()
            },
            onResetSettings = {
                viewModel.resetSettingsToDefaults()
                Toast.makeText(context, strings.settingsReset, Toast.LENGTH_SHORT).show()
            },
            onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
            onStartUpdate = {
                showModeSheet = false
                showUpdateDialog = true
            },
            onDismiss = { showModeSheet = false }
        )
    }

    if (showUpdateDialog) {
        AppUpdateDialog(
            updateState = uiState.updateState,
            strings = strings,
            onDownloadOrInstall = viewModel::downloadAndInstallUpdate,
            onOpenInBrowser = { url ->
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showKeyboardDialog) {
        KeyboardTranslateDialog(
            leftLanguage = uiState.leftLanguage,
            rightLanguage = uiState.rightLanguage,
            strings = strings,
            onTranslate = { side, text ->
                viewModel.translateTypedText(side, text)
                showKeyboardDialog = false
            },
            onDismiss = { showKeyboardDialog = false }
        )
    }

    editingMessage?.let { msg ->
        EditMessageDialog(
            message = msg,
            strings = strings,
            onRetranslate = { newText ->
                viewModel.editAndRetranslateMessage(msg.id, newText)
                editingMessage = null
            },
            onDismiss = { editingMessage = null }
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = BasCevirColors.Surface,
            title = {
                Text(
                    text = strings.clearTitle,
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.clearMessage,
                    color = BasCevirColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearMessages()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BasCevirColors.ErrorRed,
                        contentColor = BasCevirColors.OnAccent
                    )
                ) {
                    Text(strings.clear, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(strings.cancel, color = BasCevirColors.TextSecondary)
                }
            }
        )
    }

    if (!uiState.hasCompletedOnboarding) {
        OnboardingDialog(
            language = uiState.appUiLanguage,
            strings = strings,
            onDismiss = viewModel::completeOnboarding
        )
    }

    fullscreenMessage?.let { msg ->
        val isSpeaking = uiState.phase is SessionPhase.Speaking &&
            (uiState.phase as SessionPhase.Speaking).messageId == msg.id
        FullscreenTranslationDialog(
            message = msg,
            isSpeaking = isSpeaking,
            onReplay = { viewModel.speakMessage(msg) },
            onDismiss = { fullscreenMessage = null }
        )
    }
}

@Composable
private fun EditMessageDialog(
    message: TranslationMessage,
    strings: UiStrings,
    onRetranslate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(message.id) { mutableStateOf(message.originalText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BasCevirColors.Surface,
        title = {
            Text(
                text = strings.editTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                minLines = 2,
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BasCevirColors.LeftSpeakerAccent,
                    unfocusedBorderColor = BasCevirColors.Border,
                    focusedTextColor = BasCevirColors.TextPrimary,
                    unfocusedTextColor = BasCevirColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onRetranslate(text) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.LeftSpeakerAccent,
                    contentColor = BasCevirColors.OnAccent
                )
            ) {
                Text(strings.retranslate, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = BasCevirColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun FullscreenTranslationDialog(
    message: TranslationMessage,
    isSpeaking: Boolean,
    onReplay: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (message.side == SpeakerSide.LEFT) {
        BasCevirColors.LeftSpeakerAccent
    } else {
        BasCevirColors.RightSpeakerAccent
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BasCevirColors.Background)
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${message.sourceLanguage.displayName} → ${message.targetLanguage.displayName}",
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = BasCevirColors.TextPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = message.translatedText,
                    color = BasCevirColors.TextPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 46.sp,
                    textAlign = TextAlign.Center
                )
                if (message.transliteration.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = message.transliteration,
                        color = accent,
                        fontSize = 20.sp,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = message.originalText,
                    color = BasCevirColors.TextSecondary,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(if (isSpeaking) accent else accent.copy(alpha = 0.18f))
                    .border(2.dp, accent, CircleShape)
                    .clickable(onClick = onReplay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = if (isSpeaking) BasCevirColors.OnAccent else accent,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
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
                    contentDescription = null,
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
                    contentColor = BasCevirColors.OnAccent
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
    strings: UiStrings,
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
                text = strings.typeTitle,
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
                    placeholder = { Text(strings.typePlaceholder) },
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
                    contentColor = BasCevirColors.OnAccent
                )
            ) {
                Text(strings.translate, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = BasCevirColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun AppUpdateDialog(
    updateState: UpdateCheckState,
    strings: UiStrings,
    onDownloadOrInstall: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val release = when (updateState) {
        is UpdateCheckState.Available -> updateState.release
        is UpdateCheckState.Downloading -> updateState.release
        is UpdateCheckState.ReadyToInstall -> updateState.release
        else -> null
    } ?: return

    val sizeMb = if (release.apkSizeBytes > 0L) {
        String.format(Locale.getDefault(), "%.1f MB", release.apkSizeBytes / (1024f * 1024f))
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = {
            if (updateState !is UpdateCheckState.Downloading) onDismiss()
        },
        containerColor = BasCevirColors.Surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = BasCevirColors.LeftSpeakerAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = release.tagName,
                    color = BasCevirColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (sizeMb != null) {
                    Text(
                        text = "APK: $sizeMb",
                        color = BasCevirColors.RightSpeakerAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = release.releaseNotes.take(600),
                        color = BasCevirColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                if (updateState is UpdateCheckState.Downloading) {
                    val percent = (updateState.progress * 100).toInt()
                    Text(
                        text = "${strings.downloading} %$percent",
                        color = BasCevirColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    LinearProgressIndicator(
                        progress = { updateState.progress },
                        color = BasCevirColors.LeftSpeakerAccent,
                        trackColor = BasCevirColors.SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownloadOrInstall,
                enabled = updateState !is UpdateCheckState.Downloading && release.apkDownloadUrl != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.LeftSpeakerAccent,
                    contentColor = BasCevirColors.OnAccent
                )
            ) {
                Text(
                    text = when (updateState) {
                        is UpdateCheckState.Downloading -> strings.downloading
                        is UpdateCheckState.ReadyToInstall -> strings.startInstall
                        else -> strings.downloadAndInstall
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onOpenInBrowser(release.htmlUrl) }) {
                    Text("GitHub", color = BasCevirColors.RightSpeakerAccent)
                }
                if (updateState !is UpdateCheckState.Downloading) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel, color = BasCevirColors.TextSecondary)
                    }
                }
            }
        }
    )
}

package com.bascevir.app.feature.translator.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.core.theme.BasCevirLogoMark
import com.bascevir.app.feature.translator.domain.FontScaleOption
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConversationFeed(
    messages: List<TranslationMessage>,
    phase: SessionPhase,
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    fontScale: FontScaleOption,
    strings: UiStrings,
    onReplayMessage: (TranslationMessage) -> Unit,
    onToggleFavorite: (TranslationMessage) -> Unit,
    onEditMessage: (TranslationMessage) -> Unit,
    onOpenFullscreen: (TranslationMessage) -> Unit,
    onCopyText: (String) -> Unit,
    onShareMessage: (TranslationMessage) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onCancelListening: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val hasLiveCard = phase is SessionPhase.Listening || phase is SessionPhase.Translating
    val totalItemCount = messages.size + if (hasLiveCard) 1 else 0

    LaunchedEffect(totalItemCount) {
        if (totalItemCount > 0) {
            listState.animateScrollToItem(totalItemCount - 1)
        }
    }

    if (messages.isEmpty() && !hasLiveCard) {
        EmptyConversationState(
            leftLanguage = leftLanguage,
            rightLanguage = rightLanguage,
            strings = strings,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(messages, key = { it.id }) { msg ->
            val isSpeaking = phase is SessionPhase.Speaking && phase.messageId == msg.id
            Box(
                modifier = Modifier.animateItem(
                    fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    placementSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                TranslationMessageCard(
                    message = msg,
                    isSpeaking = isSpeaking,
                    fontScale = fontScale,
                    onReplayClick = { onReplayMessage(msg) },
                    onToggleFavoriteClick = { onToggleFavorite(msg) },
                    onEditClick = { onEditMessage(msg) },
                    onFullscreenClick = { onOpenFullscreen(msg) },
                    onCopyClick = { onCopyText(msg.translatedText) },
                    onShareClick = { onShareMessage(msg) },
                    onDeleteClick = { onDeleteMessage(msg.id) }
                )
            }
        }

        if (phase is SessionPhase.Listening) {
            item(key = "live_listening") {
                LiveListeningCard(
                    phase = phase,
                    language = if (phase.side == SpeakerSide.LEFT) leftLanguage else rightLanguage,
                    strings = strings,
                    onCancel = onCancelListening
                )
            }
        }

        if (phase is SessionPhase.Translating) {
            item(key = "live_translating") {
                LiveTranslatingCard(
                    side = phase.side,
                    sourceText = phase.sourceText,
                    strings = strings
                )
            }
        }
    }
}

@Composable
private fun TranslationMessageCard(
    message: TranslationMessage,
    isSpeaking: Boolean,
    fontScale: FontScaleOption,
    onReplayClick: () -> Unit,
    onToggleFavoriteClick: () -> Unit,
    onEditClick: () -> Unit,
    onFullscreenClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isLeft = message.side == SpeakerSide.LEFT
    val accentColor = if (isLeft) BasCevirColors.LeftSpeakerAccent else BasCevirColors.RightSpeakerAccent
    val cardBg = if (isLeft) BasCevirColors.LeftCardBackground else BasCevirColors.RightCardBackground

    val startPadding = if (isLeft) 0.dp else 16.dp
    val endPadding = if (isLeft) 16.dp else 0.dp

    val timeLabel = remember(message.timestampMillis) {
        if (message.timestampMillis > 0L) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestampMillis))
        } else {
            ""
        }
    }

    val originalSize = (14f * fontScale.multiplier).sp
    val originalLineHeight = (19f * fontScale.multiplier).sp
    val translatedSize = (19f * fontScale.multiplier).sp
    val translatedLineHeight = (25f * fontScale.multiplier).sp
    val translitSize = (13f * fontScale.multiplier).sp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPadding, end = endPadding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(
                    width = if (isSpeaking) 1.5.dp else 1.dp,
                    color = if (isSpeaking) accentColor else accentColor.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Ust meta satiri: Dil yonu + AI/Offline + Saat + Favori/Edit/Tam ekran/Kopyala/Paylas/Sil
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${message.sourceLanguage.displayName} → ${message.targetLanguage.displayName}",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    SourceChip(source = message.translationSource)
                    if (timeLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = timeLabel,
                            color = BasCevirColors.TextSecondary.copy(alpha = 0.75f),
                            fontSize = 10.sp
                        )
                    }
                }

                Icon(
                    imageVector = if (message.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Favorite",
                    tint = if (message.isFavorite) BasCevirColors.LeftSpeakerAccent else BasCevirColors.TextSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onToggleFavoriteClick)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ana icerik + Sagda Hoparlor butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message.originalText,
                        color = BasCevirColors.TextSecondary,
                        fontSize = originalSize,
                        lineHeight = originalLineHeight,
                        modifier = Modifier.clickable(onClick = onEditClick)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.translatedText,
                        color = BasCevirColors.TextPrimary,
                        fontSize = translatedSize,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = translatedLineHeight,
                        modifier = Modifier.clickable(onClick = onFullscreenClick)
                    )
                    if (message.transliteration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = message.transliteration,
                            color = accentColor.copy(alpha = 0.90f),
                            fontSize = translitSize,
                            fontStyle = FontStyle.Italic,
                            lineHeight = (18f * fontScale.multiplier).sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSpeaking) accentColor else accentColor.copy(alpha = 0.16f)
                        )
                        .clickable(onClick = onReplayClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSpeaking) {
                            Icons.Rounded.Stop
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (isSpeaking) "Stop" else "Replay",
                        tint = if (isSpeaking) BasCevirColors.OnAccent else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Alt hizli aksiyon satiri (Duzenle · Tam ekran · Kopyala · Paylas · Sil)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(17.dp)
                            .clickable(onClick = onEditClick)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onFullscreenClick)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onCopyClick)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onShareClick)
                    )
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.70f),
                        modifier = Modifier
                            .size(17.dp)
                            .clickable(onClick = onDeleteClick)
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceChip(source: TranslationSource) {
    val (label, color) = when (source) {
        TranslationSource.ONLINE -> "AI" to BasCevirColors.OnlineGreen
        TranslationSource.OFFLINE -> "Offline" to BasCevirColors.OfflineOrange
    }
    Text(
        text = label,
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    )
}

@Composable
private fun LiveListeningCard(
    phase: SessionPhase.Listening,
    language: SupportedLanguage,
    strings: UiStrings,
    onCancel: () -> Unit
) {
    val accent = if (phase.side == SpeakerSide.LEFT) {
        BasCevirColors.LeftSpeakerAccent
    } else {
        BasCevirColors.RightSpeakerAccent
    }
    val hint = when (phase.triggerMode) {
        MicTriggerMode.PUSH_TO_TALK -> strings.listeningPtt
        MicTriggerMode.TOGGLE -> strings.listeningToggle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BasCevirColors.SurfaceElevated)
            .border(1.5.dp, accent, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WaveformEqualizer(
            rmsDb = phase.rmsDb,
            color = accent,
            barCount = 5,
            maxHeight = 28.dp,
            barWidth = 3.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${language.displayName} · $hint",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phase.partialText.ifBlank { strings.startSpeaking },
                color = BasCevirColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        IconButton(onClick = onCancel) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.cancel,
                tint = BasCevirColors.TextSecondary
            )
        }
    }
}

@Composable
private fun LiveTranslatingCard(
    side: SpeakerSide,
    sourceText: String,
    strings: UiStrings
) {
    val accent = if (side == SpeakerSide.LEFT) {
        BasCevirColors.LeftSpeakerAccent
    } else {
        BasCevirColors.RightSpeakerAccent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BasCevirColors.SurfaceElevated)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            color = accent,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.translating,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = sourceText,
                color = BasCevirColors.TextPrimary,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun EmptyConversationState(
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    strings: UiStrings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasCevirLogoMark(size = 76.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = strings.readyToTalk,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        val description = if (strings.emptyHint.startsWith("—")) {
            "${leftLanguage.displayName} & ${rightLanguage.displayName} ${
                strings.emptyHint.format(leftLanguage.displayName, rightLanguage.displayName)
            }"
        } else {
            "${leftLanguage.displayName} ${strings.emptyHint.format(rightLanguage.displayName)}"
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = BasCevirColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = strings.emptySubHint,
            fontSize = 12.sp,
            color = BasCevirColors.TextSecondary.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
    }
}

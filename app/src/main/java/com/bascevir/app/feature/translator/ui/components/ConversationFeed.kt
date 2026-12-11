package com.bascevir.app.feature.translator.ui.components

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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationSource

@Composable
fun ConversationFeed(
    messages: List<TranslationMessage>,
    phase: SessionPhase,
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    faceToFaceMode: Boolean,
    onReplayMessage: (TranslationMessage) -> Unit,
    onCopyText: (String) -> Unit,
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
            TranslationMessageCard(
                message = msg,
                isSpeaking = isSpeaking,
                flipUpsideDown = faceToFaceMode && msg.side == SpeakerSide.LEFT,
                onReplayClick = { onReplayMessage(msg) },
                onCopyClick = { onCopyText(msg.translatedText) },
                onDeleteClick = { onDeleteMessage(msg.id) }
            )
        }

        if (phase is SessionPhase.Listening) {
            item(key = "live_listening") {
                LiveListeningCard(
                    phase = phase,
                    language = if (phase.side == SpeakerSide.LEFT) leftLanguage else rightLanguage,
                    onCancel = onCancelListening
                )
            }
        }

        if (phase is SessionPhase.Translating) {
            item(key = "live_translating") {
                LiveTranslatingCard(
                    side = phase.side,
                    sourceText = phase.sourceText
                )
            }
        }
    }
}

@Composable
private fun TranslationMessageCard(
    message: TranslationMessage,
    isSpeaking: Boolean,
    flipUpsideDown: Boolean,
    onReplayClick: () -> Unit,
    onCopyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isLeft = message.side == SpeakerSide.LEFT
    val accentColor = if (isLeft) BasCevirColors.LeftSpeakerAccent else BasCevirColors.RightSpeakerAccent
    val cardBg = if (isLeft) Color(0xFF1A1916) else Color(0xFF131B24)

    val startPadding = if (isLeft) 0.dp else 18.dp
    val endPadding = if (isLeft) 18.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startPadding, end = endPadding)
            .graphicsLayer {
                if (flipUpsideDown) {
                    rotationZ = 180f
                }
            }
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
            // Ust meta satiri: Dil yonu + Online/Offline rozeti + Kopyala/Sil
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    SourceChip(source = message.translationSource)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Kopyala",
                        tint = BasCevirColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onCopyClick)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Sil",
                        tint = BasCevirColors.TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onDeleteClick)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ana icerik + Sagda belirgin Tekrar Seslendir (Hoparlor) butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message.originalText,
                        color = BasCevirColors.TextSecondary,
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.translatedText,
                        color = BasCevirColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 25.sp
                    )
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
                        contentDescription = if (isSpeaking) "Durdur" else "Tekrar Dinle",
                        tint = if (isSpeaking) Color(0xFF0D0F14) else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceChip(source: TranslationSource) {
    val (label, color) = when (source) {
        TranslationSource.ONLINE -> "AI Online" to BasCevirColors.OnlineGreen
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
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun LiveListeningCard(
    phase: SessionPhase.Listening,
    language: SupportedLanguage,
    onCancel: () -> Unit
) {
    val accent = if (phase.side == SpeakerSide.LEFT) {
        BasCevirColors.LeftSpeakerAccent
    } else {
        BasCevirColors.RightSpeakerAccent
    }
    val hint = when (phase.triggerMode) {
        MicTriggerMode.PUSH_TO_TALK -> "Basılı tutuyorsun · Bırakınca çevrilecek"
        MicTriggerMode.TOGGLE -> "Dinleniyor · Bitince dokun veya sus"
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
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${language.displayName} · $hint",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phase.partialText.ifBlank { "Konuşmaya başlayın..." },
                color = BasCevirColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
        IconButton(onClick = onCancel) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "İptal",
                tint = BasCevirColors.TextSecondary
            )
        }
    }
}

@Composable
private fun LiveTranslatingCard(
    side: SpeakerSide,
    sourceText: String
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
                text = "Çevriliyor...",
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(BasCevirColors.SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = BasCevirColors.LeftSpeakerAccent,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Konuşmaya Hazır",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BasCevirColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${leftLanguage.displayName} için sol mikrofona, ${rightLanguage.displayName} için sağ mikrofona dokun veya basılı tut.",
            style = MaterialTheme.typography.bodyMedium,
            color = BasCevirColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Kısa dokunuş = Aç/Kapat · Basılı tut = Bırakınca çevir",
            fontSize = 12.sp,
            color = BasCevirColors.TextSecondary.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
    }
}

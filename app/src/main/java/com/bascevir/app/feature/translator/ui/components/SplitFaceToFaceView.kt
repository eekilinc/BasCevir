package com.bascevir.app.feature.translator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage

/**
 * Gercek Split-Screen Yuz Yuze Mod:
 * Ust yari (180° donmus) karsi tarafin dili + metni + mikrofonu;
 * Alt yari kullanicinin dili + metni + mikrofonu.
 */
@Composable
fun SplitFaceToFaceView(
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    messages: List<TranslationMessage>,
    phase: SessionPhase,
    strings: UiStrings,
    hasMicPermission: Boolean,
    onRequestMicPermission: (SpeakerSide) -> Unit,
    onMicPressStart: (SpeakerSide) -> Unit,
    onMicStopAndTranslate: (SpeakerSide) -> Unit,
    onSwapLanguages: () -> Unit,
    onReplayMessage: (TranslationMessage) -> Unit,
    onExitFaceToFace: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Sol konusmaciya gosterilecek en son ceviri = sag tarafin soyledigi mesaj (veya son mesaj)
    val latestForLeft = messages.lastOrNull { it.side == SpeakerSide.RIGHT }
    // Sag konusmaciya gosterilecek en son ceviri = sol tarafin soyledigi mesaj
    val latestForRight = messages.lastOrNull { it.side == SpeakerSide.LEFT }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // UST YARI (180° ters -> masanin karsisindaki kisi icin)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { rotationZ = 180f }
        ) {
            FaceHalfPanel(
                side = SpeakerSide.LEFT,
                language = leftLanguage,
                accentColor = BasCevirColors.LeftSpeakerAccent,
                backgroundColor = BasCevirColors.LeftCardBackground,
                messageToDisplay = latestForLeft,
                phase = phase,
                strings = strings,
                hasMicPermission = hasMicPermission,
                onRequestMicPermission = onRequestMicPermission,
                onMicPressStart = onMicPressStart,
                onMicStopAndTranslate = onMicStopAndTranslate,
                onReplayMessage = onReplayMessage
            )
        }

        // ORTA INCE AYIRAC: Dil takasi + Yuz yuze mod cikisi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BasCevirColors.SurfaceElevated)
                .border(1.dp, BasCevirColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSwapLanguages, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Swap",
                        tint = BasCevirColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${leftLanguage.displayName} ⇄ ${rightLanguage.displayName}",
                    color = BasCevirColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(BasCevirColors.Border.copy(alpha = 0.5f))
                    .clickable(onClick = onExitFaceToFace)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = strings.close,
                    tint = BasCevirColors.TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.close,
                    color = BasCevirColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ALT YARI (normal yon -> kullanici icin)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            FaceHalfPanel(
                side = SpeakerSide.RIGHT,
                language = rightLanguage,
                accentColor = BasCevirColors.RightSpeakerAccent,
                backgroundColor = BasCevirColors.RightCardBackground,
                messageToDisplay = latestForRight,
                phase = phase,
                strings = strings,
                hasMicPermission = hasMicPermission,
                onRequestMicPermission = onRequestMicPermission,
                onMicPressStart = onMicPressStart,
                onMicStopAndTranslate = onMicStopAndTranslate,
                onReplayMessage = onReplayMessage
            )
        }
    }
}

@Composable
private fun FaceHalfPanel(
    side: SpeakerSide,
    language: SupportedLanguage,
    accentColor: Color,
    backgroundColor: Color,
    messageToDisplay: TranslationMessage?,
    phase: SessionPhase,
    strings: UiStrings,
    hasMicPermission: Boolean,
    onRequestMicPermission: (SpeakerSide) -> Unit,
    onMicPressStart: (SpeakerSide) -> Unit,
    onMicStopAndTranslate: (SpeakerSide) -> Unit,
    onReplayMessage: (TranslationMessage) -> Unit
) {
    val isListeningThisSide = phase is SessionPhase.Listening && phase.side == side
    val isTranslatingThisSide = phase is SessionPhase.Translating && phase.side == side
    val isSpeakingMsg = messageToDisplay != null &&
        phase is SessionPhase.Speaking &&
        phase.messageId == messageToDisplay.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(backgroundColor)
            .border(
                width = if (isListeningThisSide) 2.dp else 1.dp,
                color = if (isListeningThisSide) accentColor else accentColor.copy(alpha = 0.4f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Ust dil etiketi
        Text(
            text = "${language.displayName} · ${language.regionLabel}",
            color = accentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        // Orta buyuk okunabilir alan
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                isListeningThisSide -> {
                    val listening = phase
                    WaveformEqualizer(
                        rmsDb = listening.rmsDb,
                        color = accentColor,
                        maxHeight = 32.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = listening.partialText.ifBlank { strings.startSpeaking },
                        color = BasCevirColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                isTranslatingThisSide -> {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.translating,
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                messageToDisplay != null -> {
                    Text(
                        text = messageToDisplay.translatedText,
                        color = BasCevirColors.TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp,
                        textAlign = TextAlign.Center
                    )
                    if (messageToDisplay.transliteration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = messageToDisplay.transliteration,
                            color = accentColor.copy(alpha = 0.9f),
                            fontSize = 15.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = messageToDisplay.originalText,
                        color = BasCevirColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    Text(
                        text = strings.startSpeaking,
                        color = BasCevirColors.TextSecondary,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Alt satir: Mikrofon + Tekrar Dinle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (messageToDisplay != null) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSpeakingMsg) accentColor else accentColor.copy(alpha = 0.16f)
                        )
                        .clickable { onReplayMessage(messageToDisplay) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSpeakingMsg) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (isSpeakingMsg) BasCevirColors.OnAccent else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(if (isListeningThisSide) accentColor else accentColor.copy(alpha = 0.18f))
                    .border(2.dp, accentColor, CircleShape)
                    .clickable {
                        if (!hasMicPermission) {
                            onRequestMicPermission(side)
                        } else if (isListeningThisSide) {
                            onMicStopAndTranslate(side)
                        } else {
                            onMicPressStart(side)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListeningThisSide) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = language.displayName,
                    tint = if (isListeningThisSide) BasCevirColors.OnAccent else accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

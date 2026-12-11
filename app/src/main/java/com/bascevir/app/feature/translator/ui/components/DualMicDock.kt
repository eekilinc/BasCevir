package com.bascevir.app.feature.translator.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide

private const val HOLD_THRESHOLD_MS = 400L

@Composable
fun DualMicDock(
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    phase: SessionPhase,
    hasMicPermission: Boolean,
    hapticEnabled: Boolean,
    onRequestMicPermission: (SpeakerSide) -> Unit,
    onMicPressStart: (SpeakerSide) -> Unit,
    onMicEnterPushToTalk: (SpeakerSide) -> Unit,
    onMicStopAndTranslate: (SpeakerSide) -> Unit,
    onOpenKeyboardInput: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listening = phase as? SessionPhase.Listening
    val isTranslating = phase is SessionPhase.Translating

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(BasCevirColors.Surface)
            .border(
                width = 1.dp,
                color = BasCevirColors.Border.copy(alpha = 0.7f),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SmartHybridMicButton(
                side = SpeakerSide.LEFT,
                languageName = leftLanguage.displayName,
                accentColor = BasCevirColors.LeftSpeakerAccent,
                onAccentColor = BasCevirColors.OnAccent,
                isListeningThisSide = listening?.side == SpeakerSide.LEFT,
                triggerMode = if (listening?.side == SpeakerSide.LEFT) listening.triggerMode else null,
                rmsDb = if (listening?.side == SpeakerSide.LEFT) listening.rmsDb else 0f,
                enabled = !isTranslating,
                hasMicPermission = hasMicPermission,
                hapticEnabled = hapticEnabled,
                onRequestPermission = { onRequestMicPermission(SpeakerSide.LEFT) },
                onPressStart = { onMicPressStart(SpeakerSide.LEFT) },
                onEnterPushToTalk = { onMicEnterPushToTalk(SpeakerSide.LEFT) },
                onStopAndTranslate = { onMicStopAndTranslate(SpeakerSide.LEFT) }
            )

            // Orta yardimci buton: Klavye ile metin cevirisi (gurultulu ortam yedegi)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BasCevirColors.SurfaceElevated)
                        .border(1.dp, BasCevirColors.Border, CircleShape)
                        .clickable(enabled = !isTranslating, onClick = onOpenKeyboardInput),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = "Yazarak Çevir",
                        tint = BasCevirColors.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Yaz",
                    color = BasCevirColors.TextSecondary,
                    fontSize = 11.sp
                )
            }

            SmartHybridMicButton(
                side = SpeakerSide.RIGHT,
                languageName = rightLanguage.displayName,
                accentColor = BasCevirColors.RightSpeakerAccent,
                onAccentColor = BasCevirColors.OnAccent,
                isListeningThisSide = listening?.side == SpeakerSide.RIGHT,
                triggerMode = if (listening?.side == SpeakerSide.RIGHT) listening.triggerMode else null,
                rmsDb = if (listening?.side == SpeakerSide.RIGHT) listening.rmsDb else 0f,
                enabled = !isTranslating,
                hasMicPermission = hasMicPermission,
                hapticEnabled = hapticEnabled,
                onRequestPermission = { onRequestMicPermission(SpeakerSide.RIGHT) },
                onPressStart = { onMicPressStart(SpeakerSide.RIGHT) },
                onEnterPushToTalk = { onMicEnterPushToTalk(SpeakerSide.RIGHT) },
                onStopAndTranslate = { onMicStopAndTranslate(SpeakerSide.RIGHT) }
            )
        }
    }
}

@Composable
private fun SmartHybridMicButton(
    side: SpeakerSide,
    languageName: String,
    accentColor: Color,
    onAccentColor: Color,
    isListeningThisSide: Boolean,
    triggerMode: MicTriggerMode?,
    rmsDb: Float,
    enabled: Boolean,
    hasMicPermission: Boolean,
    hapticEnabled: Boolean,
    onRequestPermission: () -> Unit,
    onPressStart: () -> Unit,
    onEnterPushToTalk: () -> Unit,
    onStopAndTranslate: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val currentIsListening by rememberUpdatedState(isListeningThisSide)
    val currentTriggerMode by rememberUpdatedState(triggerMode)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentHasPermission by rememberUpdatedState(hasMicPermission)
    val currentHapticEnabled by rememberUpdatedState(hapticEnabled)
    val currentOnRequestPermission by rememberUpdatedState(onRequestPermission)
    val currentOnPressStart by rememberUpdatedState(onPressStart)
    val currentOnEnterPtt by rememberUpdatedState(onEnterPushToTalk)
    val currentOnStop by rememberUpdatedState(onStopAndTranslate)

    val normalizedRms = (rmsDb / 10f).coerceIn(0f, 1f)
    val pulseScale by animateFloatAsState(
        targetValue = if (isListeningThisSide) 1.08f + (normalizedRms * 0.24f) else 1f,
        label = "mic_pulse_$side"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(88.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isListeningThisSide) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                )
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        if (isListeningThisSide) accentColor
                        else accentColor.copy(alpha = 0.14f)
                    )
                    .border(
                        width = 2.dp,
                        color = if (enabled) accentColor else accentColor.copy(alpha = 0.35f),
                        shape = CircleShape
                    )
                    .pointerInput(side) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            if (!currentEnabled) {
                                waitForUpOrCancellation()
                                return@awaitEachGesture
                            }

                            if (!currentHasPermission) {
                                waitForUpOrCancellation()
                                currentOnRequestPermission()
                                return@awaitEachGesture
                            }

                            if (currentIsListening && currentTriggerMode == MicTriggerMode.TOGGLE) {
                                if (currentHapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                currentOnStop()
                                waitForUpOrCancellation()
                                return@awaitEachGesture
                            }

                            if (currentHapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            currentOnPressStart()

                            val upBeforeThreshold = withTimeoutOrNull(HOLD_THRESHOLD_MS) {
                                waitForUpOrCancellation()
                            }

                            if (upBeforeThreshold != null) {
                                return@awaitEachGesture
                            }

                            currentOnEnterPtt()
                            waitForUpOrCancellation()
                            if (currentHapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            currentOnStop()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListeningThisSide && triggerMode == MicTriggerMode.TOGGLE) {
                        Icons.Rounded.Stop
                    } else {
                        Icons.Rounded.Mic
                    },
                    contentDescription = "$languageName Mikrofon",
                    tint = if (isListeningThisSide) onAccentColor else accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = languageName,
            color = if (isListeningThisSide) accentColor else BasCevirColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (isListeningThisSide) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

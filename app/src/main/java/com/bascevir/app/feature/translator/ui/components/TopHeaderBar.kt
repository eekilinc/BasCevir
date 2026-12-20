package com.bascevir.app.feature.translator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.core.theme.BasCevirLogoMark
import com.bascevir.app.feature.translator.domain.TranslationMode

@Composable
fun TopHeaderBar(
    translationMode: TranslationMode,
    isOnline: Boolean,
    hasOnlineApiKey: Boolean,
    hasMessages: Boolean,
    faceToFaceMode: Boolean,
    hasUpdateAvailable: Boolean,
    isSearchOpen: Boolean,
    strings: UiStrings,
    onToggleSearch: () -> Unit,
    onRequestClearMessages: () -> Unit,
    onToggleFaceToFace: () -> Unit,
    onOpenPhrasebook: () -> Unit,
    onOpenModeAndPacks: () -> Unit,
    onOpenGeneralSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEffectivelyOnline = when (translationMode) {
        TranslationMode.OFFLINE_ONLY -> false
        TranslationMode.ONLINE_ONLY -> isOnline && hasOnlineApiKey
        TranslationMode.AUTO -> isOnline && hasOnlineApiKey
    }

    val statusDotColor = if (isEffectivelyOnline) {
        BasCevirColors.OnlineGreen
    } else {
        BasCevirColors.OfflineOrange
    }

    val modeLabel = when (translationMode) {
        TranslationMode.OFFLINE_ONLY -> strings.modeOffline
        TranslationMode.ONLINE_ONLY -> if (isOnline) strings.modeOnlineOnly else strings.modeNoNetwork
        TranslationMode.AUTO -> if (isEffectivelyOnline) strings.modeHybridOnline else strings.modeHybridOffline
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Sol aksiyonlar: Yuz yuze 180° mod + Favoriler + Temizle
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleFaceToFace,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ScreenRotation,
                    contentDescription = "Face-to-Face",
                    tint = if (faceToFaceMode) {
                        BasCevirColors.RightSpeakerAccent
                    } else {
                        BasCevirColors.TextSecondary
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onOpenPhrasebook,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = strings.favoritesTitle,
                    tint = BasCevirColors.LeftSpeakerAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (hasMessages) {
                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = strings.searchHistoryHint,
                        tint = if (isSearchOpen) {
                            BasCevirColors.RightSpeakerAccent
                        } else {
                            BasCevirColors.TextSecondary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRequestClearMessages,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = strings.clear,
                        tint = BasCevirColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Orta Baslik & Canli Mod Rozeti
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasCevirLogoMark(size = 22.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BasCevirColors.TextPrimary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusDotColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = modeLabel,
                    fontSize = 10.sp,
                    color = BasCevirColors.TextSecondary
                )
            }
        }

        // Sag aksiyonlar: Kure (Mod & Offline Paketler) + Ayarlar (Genel & Hakkinda)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(BasCevirColors.Surface)
                    .border(1.dp, BasCevirColors.Border, RoundedCornerShape(11.dp))
                    .clickable(onClick = onOpenModeAndPacks)
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = strings.tabPacks,
                        tint = BasCevirColors.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(statusDotColor)
                            .border(1.2.dp, BasCevirColors.Surface, CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(BasCevirColors.Surface)
                    .border(1.dp, BasCevirColors.Border, RoundedCornerShape(11.dp))
                    .clickable(onClick = onOpenGeneralSettings)
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.tabGeneralAbout,
                        tint = BasCevirColors.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                    if (hasUpdateAvailable) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(BasCevirColors.LeftSpeakerAccent)
                                .border(1.2.dp, BasCevirColors.Surface, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

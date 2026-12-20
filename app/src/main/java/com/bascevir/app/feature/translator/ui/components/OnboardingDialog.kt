package com.bascevir.app.feature.translator.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.bascevir.app.core.i18n.AppUiLanguage
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.theme.BasCevirColors

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val description: String
)

@Composable
fun OnboardingDialog(
    language: AppUiLanguage,
    strings: UiStrings,
    onDismiss: () -> Unit
) {
    val pages = remember(language) {
        if (language == AppUiLanguage.TR) {
            listOf(
                OnboardingPage(
                    icon = Icons.Rounded.Mic,
                    title = "Dokun veya Basılı Tut",
                    description = "Sol taraf için sol mikrofona, sağ taraf için sağ mikrofona kısa dokun (aç/kapat) veya basılı tut (bırakınca çevir)."
                ),
                OnboardingPage(
                    icon = Icons.Rounded.Public,
                    title = "İnternetsiz de Çalışır",
                    description = "Sağ üstteki Küre (🌐) menüsünden ~30 MB'lık offline dil paketlerini indirerek uçak modunda bile çeviri yapabilirsin."
                ),
                OnboardingPage(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Yüz Yüze Mod & Kamera OCR",
                    description = "Ekranı ikiye bölüp üst yarıyı 180° döndür veya kamera ikonuyla menü/tabela okuyup anında çevir."
                )
            )
        } else {
            listOf(
                OnboardingPage(
                    icon = Icons.Rounded.Mic,
                    title = "Tap or Hold to Speak",
                    description = "Tap the left or right mic to toggle listening, or hold it like a walkie-talkie and release to translate."
                ),
                OnboardingPage(
                    icon = Icons.Rounded.Public,
                    title = "Works Fully Offline",
                    description = "Open the Globe (🌐) menu to download ~30 MB ML Kit language packs for instant offline translation anywhere."
                ),
                OnboardingPage(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Split 180° & Camera OCR",
                    description = "Flip the top half 180° for face-to-face chats, or snap menus and signs with the camera icon."
                )
            )
        }
    }

    var pageIndex by remember { mutableIntStateOf(0) }
    val page = pages[pageIndex]
    val accent = when (pageIndex) {
        0 -> BasCevirColors.LeftSpeakerAccent
        1 -> BasCevirColors.OnlineGreen
        else -> BasCevirColors.RightSpeakerAccent
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BasCevirColors.Surface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = page.title,
                color = BasCevirColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = page.description,
                color = BasCevirColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Sayfa noktalari
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pages.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == pageIndex) 18.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == pageIndex) accent else BasCevirColors.Border
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(strings.onboardingSkip, color = BasCevirColors.TextSecondary)
                }

                Button(
                    onClick = {
                        if (pageIndex < pages.lastIndex) {
                            pageIndex++
                        } else {
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = BasCevirColors.OnAccent
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (pageIndex < pages.lastIndex) {
                            strings.onboardingNext
                        } else {
                            strings.onboardingStart
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

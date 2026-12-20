package com.bascevir.app.feature.phrasebook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.data.local.BuiltInTravelPhrases
import com.bascevir.app.feature.translator.domain.FavoritePhrase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhrasebookSheet(
    favorites: List<FavoritePhrase>,
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    strings: UiStrings,
    onSpeakPhrase: (FavoritePhrase) -> Unit,
    onAddToChat: (FavoritePhrase) -> Unit,
    onAddCustomPhrase: (
        category: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        original: String,
        translation: String
    ) -> Unit,
    onDeleteFavorite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(if (favorites.isNotEmpty()) 0 else 1) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val activeList = remember(selectedTab, favorites, searchQuery) {
        val base = if (selectedTab == 0) favorites else BuiltInTravelPhrases.all
        if (searchQuery.isBlank()) base
        else {
            val q = searchQuery.trim().lowercase()
            base.filter {
                it.originalText.lowercase().contains(q) ||
                    it.translatedText.lowercase().contains(q) ||
                    it.transliteration.lowercase().contains(q) ||
                    it.category.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BasCevirColors.Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = BasCevirColors.LeftSpeakerAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.favoritesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BasCevirColors.TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = BasCevirColors.LeftSpeakerAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.addPhrase,
                        color = BasCevirColors.LeftSpeakerAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = BasCevirColors.Surface,
                contentColor = BasCevirColors.LeftSpeakerAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${strings.savedTab} (${favorites.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.quickPhrasesTab} (${BuiltInTravelPhrases.all.size})") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BasCevirColors.TextSecondary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BasCevirColors.LeftSpeakerAccent,
                    unfocusedBorderColor = BasCevirColors.Border,
                    focusedTextColor = BasCevirColors.TextPrimary,
                    unfocusedTextColor = BasCevirColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (activeList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.favoritesEmpty,
                        color = BasCevirColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeList, key = { it.id }) { phrase ->
                        PhraseCard(
                            phrase = phrase,
                            onSpeak = { onSpeakPhrase(phrase) },
                            onAddToChat = {
                                onAddToChat(phrase)
                                onDismiss()
                            },
                            onDelete = if (!phrase.isBuiltIn) {
                                { onDeleteFavorite(phrase.id) }
                            } else null
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomPhraseDialog(
            leftLanguage = leftLanguage,
            rightLanguage = rightLanguage,
            strings = strings,
            onAdd = { cat, original, manual ->
                onAddCustomPhrase(cat, leftLanguage, rightLanguage, original, manual)
                selectedTab = 0
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun PhraseCard(
    phrase: FavoritePhrase,
    onSpeak: () -> Unit,
    onAddToChat: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val srcLang = SupportedLanguages.findById(phrase.sourceLanguageId)?.displayName ?: ""
    val tgtLang = SupportedLanguages.findById(phrase.targetLanguageId)?.displayName ?: ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BasCevirColors.SurfaceElevated)
            .border(1.dp, BasCevirColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onSpeak)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${phrase.category} · $srcLang → $tgtLang",
                color = BasCevirColors.LeftSpeakerAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onAddToChat, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        tint = BasCevirColors.RightSpeakerAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = BasCevirColors.ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phrase.originalText,
                    color = BasCevirColors.TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = phrase.translatedText,
                    color = BasCevirColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (phrase.transliteration.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = phrase.transliteration,
                        color = BasCevirColors.RightSpeakerAccent,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.16f))
                    .clickable(onClick = onSpeak),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = BasCevirColors.LeftSpeakerAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AddCustomPhraseDialog(
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    strings: UiStrings,
    onAdd: (category: String, original: String, manualTranslation: String) -> Unit,
    onDismiss: () -> Unit
) {
    val categories = listOf("Genel", "Ulaşım", "Restoran", "Alışveriş", "Otel", "Acil")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var originalText by remember { mutableStateOf("") }
    var translationText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BasCevirColors.Surface,
        title = {
            Text(
                text = strings.addPhraseTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${leftLanguage.displayName} → ${rightLanguage.displayName}",
                    color = BasCevirColors.LeftSpeakerAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.22f),
                                selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.drop(3).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BasCevirColors.LeftSpeakerAccent.copy(alpha = 0.22f),
                                selectedLabelColor = BasCevirColors.LeftSpeakerAccent
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = originalText,
                    onValueChange = { originalText = it },
                    placeholder = { Text(strings.typePlaceholder) },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BasCevirColors.LeftSpeakerAccent,
                        unfocusedBorderColor = BasCevirColors.Border,
                        focusedTextColor = BasCevirColors.TextPrimary,
                        unfocusedTextColor = BasCevirColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = translationText,
                    onValueChange = { translationText = it },
                    placeholder = { Text(strings.translationOptionalHint, fontSize = 12.sp) },
                    minLines = 1,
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
                onClick = { onAdd(selectedCategory, originalText, translationText) },
                enabled = originalText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BasCevirColors.LeftSpeakerAccent,
                    contentColor = BasCevirColors.OnAccent
                )
            ) {
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = BasCevirColors.TextSecondary)
            }
        }
    )
}

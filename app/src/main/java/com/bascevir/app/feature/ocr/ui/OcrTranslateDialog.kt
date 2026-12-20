package com.bascevir.app.feature.ocr.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bascevir.app.core.i18n.UiStrings
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.ocr.OcrManager
import com.bascevir.app.core.theme.BasCevirColors
import com.bascevir.app.feature.translator.domain.SpeakerSide
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun OcrTranslateDialog(
    ocrManager: OcrManager,
    leftLanguage: SupportedLanguage,
    rightLanguage: SupportedLanguage,
    strings: UiStrings,
    onTranslate: (SpeakerSide, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSide by remember { mutableStateOf(SpeakerSide.RIGHT) }
    var recognizedText by remember { mutableStateOf("") }
    var isScanning by remember { mutableStateOf(false) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }

    fun runOcr(uri: Uri) {
        val srcLang = if (selectedSide == SpeakerSide.LEFT) leftLanguage else rightLanguage
        isScanning = true
        scope.launch {
            val result = ocrManager.recognizeText(uri, srcLang.bcp47Tag)
            isScanning = false
            result.fold(
                onSuccess = { text ->
                    if (text.isBlank()) {
                        Toast.makeText(context, strings.ocrEmpty, Toast.LENGTH_SHORT).show()
                    } else {
                        recognizedText = text
                    }
                },
                onFailure = { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: strings.ocrEmpty,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempPhotoUri
        if (success && uri != null) {
            runOcr(uri)
        }
    }

    fun launchCamera() {
        val dir = File(context.cacheDir, "ocr").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        tempPhotoUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(context, strings.ocrPermissionNeeded, Toast.LENGTH_LONG).show()
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runOcr(uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BasCevirColors.Surface,
        title = {
            Text(
                text = strings.ocrTitle,
                color = BasCevirColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.ocrHint,
                    color = BasCevirColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                // Kaynak dil secimi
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

                // Kamera & Galeri butonlari
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) launchCamera()
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        enabled = !isScanning,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = BasCevirColors.LeftSpeakerAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.takePhoto,
                            color = BasCevirColors.TextPrimary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            galleryPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isScanning,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = BasCevirColors.RightSpeakerAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.pickFromGallery,
                            color = BasCevirColors.TextPrimary,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                if (isScanning) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = BasCevirColors.RightSpeakerAccent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.ocrScanning,
                            color = BasCevirColors.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }

                if (recognizedText.isNotEmpty() || !isScanning) {
                    OutlinedTextField(
                        value = recognizedText,
                        onValueChange = { recognizedText = it },
                        placeholder = { Text(strings.typePlaceholder) },
                        minLines = 3,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BasCevirColors.RightSpeakerAccent,
                            unfocusedBorderColor = BasCevirColors.Border,
                            focusedTextColor = BasCevirColors.TextPrimary,
                            unfocusedTextColor = BasCevirColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onTranslate(selectedSide, recognizedText) },
                enabled = recognizedText.isNotBlank() && !isScanning,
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

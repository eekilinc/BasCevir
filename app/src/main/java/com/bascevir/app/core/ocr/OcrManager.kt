package com.bascevir.app.core.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class OcrManager(
    private val context: Context
) {
    /**
     * Goruntudeki metni okur. Kaynak dil Cince ise (veya script Cince icerebiliyorsa)
     * Chinese + Latin OCR motorunu, diger dillerde hafif Latin OCR motorunu kullanir.
     */
    suspend fun recognizeText(
        imageUri: Uri,
        sourceBcp47Tag: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val image = InputImage.fromFilePath(context, imageUri)
            val useChinese = sourceBcp47Tag.startsWith("zh", ignoreCase = true)
            val recognizer = if (useChinese) {
                TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
            } else {
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            }
            try {
                val result = recognizer.process(image).await()
                val text = result.text.trim()
                // Eger kaynak dil Cince degildi ama metin cikmadiysa bir de Chinese+Latin motorunu dene
                if (text.isBlank() && !useChinese) {
                    val zhRecognizer =
                        TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                    try {
                        zhRecognizer.process(image).await().text.trim()
                    } finally {
                        zhRecognizer.close()
                    }
                } else {
                    text
                }
            } finally {
                recognizer.close()
            }
        }
    }
}

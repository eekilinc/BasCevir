package com.bascevir.app

import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.bascevir.app.core.theme.BasCevirTheme
import com.bascevir.app.feature.translator.ui.TranslatorScreen
import com.bascevir.app.feature.translator.ui.TranslatorViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TranslatorViewModel by viewModels {
        (application as BasCevirApp).container.createTranslatorViewModelFactory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fiziksel ses tuslari dogrudan ceviri seslendirme (medya) sesini ayarlasin
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            BasCevirTheme {
                TranslatorScreen(viewModel = viewModel)
            }
        }
    }
}

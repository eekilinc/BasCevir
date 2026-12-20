package com.bascevir.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bascevir.app.core.theme.BasCevirTheme
import com.bascevir.app.feature.translator.domain.AppThemeMode
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.ui.TranslatorScreen
import com.bascevir.app.feature.translator.ui.TranslatorViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TranslatorViewModel by viewModels {
        (application as BasCevirApp).container.createTranslatorViewModelFactory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
            }

            BasCevirTheme(themeMode = uiState.themeMode) {
                TranslatorScreen(
                    viewModel = viewModel,
                    ocrManager = (application as BasCevirApp).container.ocrManager
                )
            }
        }
    }

    /**
     * Opsiyonel Fiziksel Ses Tusuyla Bas-Konus (Walkie-Talkie Modu):
     * Ses Acma = Sol dil, Ses Kisma = Sag dil.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val state = viewModel.uiState.value
        val isVolumeKey = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

        if (state.volumeButtonPttEnabled && isVolumeKey) {
            val hasMicPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasMicPermission) {
                return super.dispatchKeyEvent(event)
            }

            val side = if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                SpeakerSide.LEFT
            } else {
                SpeakerSide.RIGHT
            }

            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) {
                        viewModel.onMicPressStart(side)
                        viewModel.markPushToTalkActive(side)
                    }
                    return true
                }

                KeyEvent.ACTION_UP -> {
                    viewModel.stopListeningAndTranslate(side)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

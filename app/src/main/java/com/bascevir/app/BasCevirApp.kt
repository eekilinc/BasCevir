package com.bascevir.app

import android.app.Application
import com.bascevir.app.core.audio.AndroidSpeechRecognitionManager
import com.bascevir.app.core.audio.AndroidTtsManager
import com.bascevir.app.core.network.NetworkMonitor
import com.bascevir.app.core.ocr.OcrManager
import com.bascevir.app.core.update.GitHubAppUpdateManager
import com.bascevir.app.data.local.JsonConversationHistoryRepository
import com.bascevir.app.data.local.JsonPhrasebookRepository
import com.bascevir.app.data.local.UserPreferencesRepository
import com.bascevir.app.feature.translator.data.HybridTranslationCoordinator
import com.bascevir.app.feature.translator.data.OfflineTranslationEngine
import com.bascevir.app.feature.translator.data.OnlineTranslationEngine
import com.bascevir.app.feature.translator.ui.TranslatorViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class BasCevirApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, appScope)
    }
}

class AppContainer(
    private val app: Application,
    appScope: CoroutineScope
) {
    val networkMonitor = NetworkMonitor(app)
    val preferencesRepository = UserPreferencesRepository(app)
    val historyRepository = JsonConversationHistoryRepository(app)
    val phrasebookRepository = JsonPhrasebookRepository(app)
    val ocrManager = OcrManager(app)
    val updateManager = GitHubAppUpdateManager(app)
    val offlineEngine = OfflineTranslationEngine()

    private val cachedUserApiKey = MutableStateFlow("")

    init {
        appScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                cachedUserApiKey.value = prefs.geminiApiKey
            }
        }
    }

    private fun resolveApiKey(): String =
        cachedUserApiKey.value.ifBlank { BuildConfig.GEMINI_API_KEY }

    val onlineEngine = OnlineTranslationEngine(
        apiKeyProvider = ::resolveApiKey
    )

    val hybridCoordinator = HybridTranslationCoordinator(
        onlineEngine = onlineEngine,
        offlineEngine = offlineEngine,
        isOnlineProvider = { networkMonitor.isOnline.value },
        hasOnlineApiKeyProvider = { resolveApiKey().isNotBlank() }
    )

    fun createTranslatorViewModelFactory(): TranslatorViewModel.Factory {
        return TranslatorViewModel.Factory(
            speechController = AndroidSpeechRecognitionManager(app),
            ttsController = AndroidTtsManager(app),
            coordinator = hybridCoordinator,
            offlineModelManager = offlineEngine,
            preferencesStore = preferencesRepository,
            historyStore = historyRepository,
            phrasebookStore = phrasebookRepository,
            updateService = updateManager,
            isOnlineFlow = networkMonitor.isOnline,
            buildConfigApiKey = BuildConfig.GEMINI_API_KEY,
            currentVersionName = BuildConfig.VERSION_NAME,
            selfUpdateEnabled = BuildConfig.SELF_UPDATE_ENABLED
        )
    }
}

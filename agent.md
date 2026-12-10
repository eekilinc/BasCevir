# BasÇevir — AI Agent & Geliştirme Rehberi (`agent.md`)

Bu dosya, **BasÇevir** Android mobil uygulamasını geliştirirken tüm yapay zekâ ajanlarının ve geliştiricilerin uyması gereken mimari kuralları, tasarım ilkelerini, ortam detaylarını ve çalışma protokolünü tanımlar.

---

## 1. Proje Özeti

**BasÇevir**, iki farklı dil konuşan kişinin tek bir Android cihaz üzerinden anlık, çift yönlü ve sesli iletişim kurmasını sağlayan bir çeviri uygulamasıdır (Çin menşeli fiziksel cep çeviri cihazlarının ergonomisini modern mobil UX ve hibrit Online/Offline yapay zekâ altyapısıyla birleştirir).

### Temel Kullanım Akışı
1. Kullanıcı **Sol Dil** (Kişi A) ve **Sağ Dil** (Kişi B) seçimini yapar (ör. Sol: İngilizce, Sağ: Türkçe).
2. Sol taraftaki kişi **Sol Mikrofon** butonunu kullanarak konuşur; ses anlık metne dönüştürülür (STT), hedef dile çevrilir ve otomatik olarak seslendirilir (TTS).
3. Sağ taraftaki kişi **Sağ Mikrofon** butonunu kullanarak kendi dilinde yanıt verir; aynı akış ters yönde işler.
4. Her konuşma ekranda bir kart olarak listelenir ve kart üzerindeki **Hoparlör (🔊)** ikonu ile istendiğinde tekrar seslendirilebilir.
5. İnternet olmadığında uygulama kesintisiz şekilde **Offline Mod** ile çalışmaya devam eder.

---

## 2. Teknoloji Yığını ve Geliştirme Ortamı

### Teknoloji Yığını (Native Android)
- **Dil:** Kotlin
- **UI:** Jetpack Compose + Material 3 (Dark-First, OLED dostu)
- **Mimari:** MVVM + Unidirectional Data Flow (UDF) + Clean Architecture (Feature-First)
- **Asenkron & Durum Yönetimi:** Kotlin Coroutines + `StateFlow` / `SharedFlow`
- **STT (Ses -> Metin):** Android Native `SpeechRecognizer` (`onPartialResults`, `onRmsChanged`, offline paket için `EXTRA_PREFER_OFFLINE`)
- **TTS (Metin -> Ses):** Android Native `TextToSpeech` (`UtteranceProgressListener` ile kesin konuşma takibi)
- **Online Çeviri:** Gemini REST API (OkHttp + JSON) — bağlama duyarlı, doğal konuşma dili çevirisi (arayüz arkasına soyutlanmış, değiştirilebilir sağlayıcı)
- **Offline Çeviri:** Google ML Kit On-Device Translation (`com.google.mlkit:translate`) — cihaz içi indirilebilir dil paketleri
- **Ağ İzleme:** Android `ConnectivityManager` (`NetworkCallback`)
- **Yerel Depolama:** `DataStore Preferences` (tercihler) + `Room` (sohbet geçmişi)
- **Derleme:** Gradle Kotlin DSL (`*.kts`) + Version Catalog (`gradle/libs.versions.toml`)

### Yerel Makine Ortamı (Windows)
- **Android Studio:** `C:\Program Files\Android\Android Studio`
- **Android SDK & ADB:** `C:\Users\Ekrem\AppData\Local\Android\Sdk` (Platformlar: API 34–37, Build Tools: 34–36)
- **JDK:** Java 21 LTS (Studio JBR 25)
- **Git:** `git 2.56.1` (`main` ana dalı)
- **Minimum SDK:** API 26 (Android 8.0) · **Target/Compile SDK:** API 36

---

## 3. Paket ve Klasör Yapısı

```text
app/src/main/java/com/bascevir/app/
├── BasCevirApp.kt                  # Application sınıfı ve basit DI konteyneri
├── MainActivity.kt                 # Edge-to-edge Compose giriş noktası
├── core/
│   ├── theme/                      # Renk tokenları, tipografi, Dark tema
│   ├── model/                      # SupportedLanguage (BCP-47 + ML Kit eşleştirmesi)
│   ├── network/                    # NetworkMonitor (ConnectivityManager StateFlow)
│   └── audio/                      # SpeechRecognitionManager & TtsManager
├── feature/
│   ├── translator/
│   │   ├── domain/                 # TranslationMessage, TranslatorUiState, TranslationEngine
│   │   ├── data/                   # OnlineTranslationEngine, OfflineTranslationEngine, HybridTranslationCoordinator
│   │   └── ui/                     # TranslatorViewModel, TranslatorScreen, bileşenler
│   ├── languagepacks/              # Offline dil paketi indirme/silme yönetimi (Küre 🌐 menüsü)
│   └── settings/                   # Mod seçimi (Otomatik/Online/Offline), TTS hızı, API anahtarı
└── data/
    └── local/                      # DataStore tercihleri & Room geçmiş veritabanı
```

### Zorunlu Mimari Kurallar
1. **Tek Doğruluk Kaynağı — Durum Makinesi (State Machine):**
   Sesli çeviri oturumu yalnızca aşağıdaki kapalı (`sealed interface`) durumlarda bulunabilir:
   - `SessionPhase.Idle`
   - `SessionPhase.Listening(side: SpeakerSide, partialText: String, rmsDb: Float, mode: MicTriggerMode)`
   - `SessionPhase.Translating(side: SpeakerSide, sourceText: String)`
   - `SessionPhase.Speaking(messageId: String)`
   - `SessionPhase.Error(message: String)`
2. **Ses Çakışma Koruması (Echo / Barge-in Guard):**
   - TTS seslendirme yaparken mikrofon kesinlikle aktif olamaz.
   - Kullanıcı TTS konuşurken herhangi bir mikrofon butonuna basarsa, aktif TTS **anında durdurulur** (`tts.stop()`) ve dinleme başlar.
   - `SpeechRecognizer` yalnızca Android Main Thread üzerinde oluşturulur ve yönetilir.
3. **Strategy Pattern ile Hibrit Çeviri:**
   - Tüm çeviri motorları `TranslationEngine` arayüzünü uygular.
   - `HybridTranslationCoordinator`, kullanıcının seçtiği moda (`AUTO`, `ONLINE_ONLY`, `OFFLINE_ONLY`) ve anlık ağ durumuna göre uygun motoru seçer.
   - `AUTO` modunda online istek başarısız olursa veya zaman aşımına uğrarsa (> 4 sn), ilgili offline ML Kit paketi yüklüyse kullanıcıyı kesmeden otomatik olarak offline motora düşer ve kart üzerinde `Offline` / `Online` rozetiyle gösterir.
4. **Composable Saflığı:**
   - Composable fonksiyonlar doğrudan ağ isteği, ML Kit, `SpeechRecognizer` veya `TextToSpeech` çağırmaz; tüm aksiyonlar `TranslatorViewModel` üzerinden event olarak gönderilir.

---

## 4. UX ve Arayüz Kuralları

Referans cihaz analizinden çıkarılan zorunlu UX standartları:

1. **Tutarlı Konuşmacı Renk Kodlaması & Kontrast:**
   - **Sol Konuşmacı (Taraf A):** Sabit sıcak vurgu rengi (Kehribar/Mercan `#F59E0B`). Sol dil seçici, sol mikrofon butonu ve sol konuşmacı kartları bu rengi taşır.
   - **Sağ Konuşmacı (Taraf B):** Sabit soğuk vurgu rengi (Turkuaz/Mavi `#38BDF8`). Sağ dil seçici, sağ mikrofon butonu ve sağ konuşmacı kartları bu rengi taşır.
   - Koyu yüzeylerde metin kontrastı en az **WCAG AA** (tercihen AAA) olmalıdır; açık gri üzerine soluk mavi gibi okunması zor kombinasyonlar yasaktır.
2. **Akıllı Hibrit Mikrofon Jesti (Smart Hybrid Interaction):**
   - **Kısa Dokunuş (< 350 ms):** Dinlemeyi başlatır (Toggle). Kullanıcı tekrar dokunduğunda veya sessizlik algılandığında (`SpeechRecognizer` otomatik bitiş) dinleme biter ve çeviri başlar.
   - **Basılı Tutma (≥ 350 ms):** Push-to-Talk (Walkie-Talkie) gibi çalışır; parmak basılı tutulduğu sürece dinler, parmak kaldırıldığı an çeviri ve seslendirme başlar.
   - Dinleme sırasında buton etrafında canlı ses seviyesi halkası (`rmsDb`) ve ekranda anlık konuşma dökümü (`partialText`) gösterilir.
   - Dokunsal geri bildirim (`HapticFeedback`): Dinleme başlarken ve biterken hafif titreşim verilir.
3. **Konuşma Akışı:**
   - Yeni mesajlar **alta** eklenir ve `LazyColumn` otomatik olarak en son mesaja kayar.
   - Her kartta: Üstte konuşulan metin (ikincil ton), altta çevrilmiş metin (büyük ve belirgin), sağda **Tekrar Seslendir (🔊)** butonu.
4. **Üst Bar & Küre (🌐) İkonu:**
   - Sağ üstteki **Küre / Ağ** ikonu aktif çalışma modunu (Online / Offline / Oto) renkli küçük bir gösterge noktasıyla yansıtır ve dokunulduğunda **Mod & Offline Dil Paketleri** ekranını açar.

---

## 5. Güvenlik, Gizlilik ve Git Kuralları

- **Gizli Anahtarlar:** API anahtarları (Gemini vb.) asla Git deposuna commit edilmez. Yerel geliştirmede `local.properties` (`.gitignore` içinde) üzerinden `BuildConfig` alanına aktarılır; kullanıcı ayarlarında şifrelenmiş depolama kullanılır.
- **İzin Yönetimi:** `RECORD_AUDIO` izni ilk mikrofon dokunuşunda açıklayıcı diyalogla istenir; kalıcı red durumunda uygulama ayarlarına yönlendirme sunulur.
- **Offline Paket İndirme:** Her ML Kit dil paketi ~30 MB civarındadır; kullanıcıya boyut bilgisi ve mobil veri uyarısı gösterilmeden indirme yapılmaz.
- **Git Pratiği:**
  - `local.properties`, `*.jks`, `*.keystore`, `.gradle/`, `build/`, `.idea/` (paylaşılmayan dosyalar) daima `.gitignore` içindedir.
  - Her tamamlanan faz veya anlamlı özellik sonrası temiz, açıklayıcı commit mesajlarıyla kayıt alınır.

---

## 6. Ajan Çalışma Protokolü

Bu projede çalışan her ajan şu sırayı izler:
1. İşe başlamadan önce `plan.md` dosyasını oku ve aktif faz/görevi belirle.
2. Kod değişikliklerini küçük, test edilebilir ve derlenebilir adımlar halinde yap.
3. Her görev tamamlandığında:
   - `./gradlew :app:compileDebugKotlin` veya `./gradlew :app:assembleDebug` hatasız geçmelidir.
   - İlgili birim testleri (`./gradlew :app:testDebugUnitTest`) çalıştırılmalıdır.
   - `plan.md` içindeki ilgili görev `[x]` olarak güncellenmelidir.
4. Kullanıcıdan onay almadan teknoloji yığınını değiştirme veya kapsam dışı büyük yeniden yazımlar yapma.

# BasÇevir — Proje Geliştirme Planı (`plan.md`)

> **Durum:** v0.4.0 Yayında (Pinyin/Okunuş, Gerçek 180° Split Mod, Waveform, Hands-Free, Kamera OCR, Favoriler, Düzenle/Yeniden Çevir, Hitap Tonu, TR/EN UI, Quick Settings Tile, Splash Screen, R8 + ABI Split APK!)
> **Platform & Teknoloji:** Native Android (**Kotlin + Jetpack Compose + Material 3**)
> **Çalışma Modu:** Hibrit (**Online AI Çeviri + Offline ML Kit Çeviri**), Akıllı Hibrit Mikrofon (**Basılı Tut + Bas-Başlat/Durdur**)

---

## 1. Ürün Vizyonu ve Referans Tasarım Özeti

BasÇevir, Çin menşeli çift butonlu cep çeviri cihazlarının hızlı ve sezgisel kullanımını akıllı telefona taşır:
- **Üst Bar:** Uygulama başlığı, sohbet temizleme/geçmiş ve sağda **Küre (🌐) / Mod & Offline Paket Yöneticisi** butonu.
- **Dil Seçim Çubuğu:** `[Sol Dil]` `⇄` `[Sağ Dil]` — sabit renk kodlamalı ve tek dokunuşla takas edilebilir.
- **Konuşma Akışı:** Koyu tema üzerinde yüksek kontrastlı kartlar; her kartta orijinal metin, çeviri metni, Online/Offline rozeti ve **🔊 Tekrar Seslendir** butonu.
- **Alt Çift Mikrofon Dock'u:** Sol konuşmacı için Sol Mikrofon (sıcak renk), sağ konuşmacı için Sağ Mikrofon (soğuk renk), ortada yardımcı aksiyon (Klavye / Yüz Yüze 180° Modu).

### Çekirdek Durum Makinesi (State Machine)

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Listening : Sol/Sağ Mikrofon (Tap veya Hold)
    Listening --> Translating : Bırakma / Tekrar Dokunma / Sessizlik (VAD)
    Listening --> Idle : İptal veya Boş Ses
    Translating --> Speaking : Çeviri Hazır (Online veya Offline)
    Translating --> Error : Ağ + Offline Paket Yok
    Speaking --> Idle : Seslendirme Bitti
    Speaking --> Listening : Kullanıcı Diğer Mikrofona Bastı (Barge-in)
    Error --> Idle : Hata Kapatıldı / Yeni Deneme
```

---

## 2. Faz Bazlı Geliştirme Yol Haritası

### Faz 0: Git Kurulumu ve Android (Kotlin + Compose) Proje İskeleti
- [x] **0.1** Yerel ortam doğrulaması (Git 2.56, JDK 21 LTS, Android SDK 34–37, Gradle 9.6.0)
- [x] **0.2** Git deposunu başlat (`git init -b main`), Android + güvenlik odaklı `.gitignore` oluştur (remote repo kullanıcı tarafından sonradan eklenecek)
- [x] **0.3** Kotlin + Jetpack Compose + Material 3 Gradle projesini (`settings.gradle.kts`, `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `gradlew`) oluştur
- [x] **0.4** Clean Architecture / Feature-First klasör yapısını ve temel bağımlılıkları (Compose BOM, Material3, Icons Extended, Coroutines, ViewModel, DataStore, ML Kit Translate, OkHttp) yapılandır
- [x] **0.5** `local.properties` (SDK yolu + opsiyonel `GEMINI_API_KEY` şablonu) ve `BuildConfig` bağlantısını kur
- [x] **0.6** `./gradlew :app:assembleDebug` ile ilk derlemenin hatasız geçtiğini doğrula ve ilk Git commit'ini al

---

### Faz 1: Tasarım Sistemi ve Ana Ekran Arayüzü (UI)
- [x] **1.1** Koyu tema tasarım sistemini (`core/theme/`) oluştur:
  - Arka plan (`#0D0F14`), kart yüzeyi (`#171B24`), yüksek kontrast metin (`#F8FAFC`)
  - Sol Konuşmacı vurgu rengi (Kehribar `#F59E0B`), Sağ Konuşmacı vurgu rengi (Turkuaz/Mavi `#38BDF8`)
- [x] **1.2** **Üst Bar (Header):** Başlık, sohbeti temizle butonu ve sağda aktif mod göstergeli (yeşil=Online, turuncu=Offline) **Küre (🌐)** butonu
- [x] **1.3** **Dil Seçim Çubuğu:** `[Sol Dil]` `⇄` `[Sağ Dil]` bileşeni + animasyonlu dil takas (`swap`) + arama destekli dil/lehçe seçici `ModalBottomSheet` (TR, EN-US, EN-GB, ZH-CN, DE, FR, ES, AR, JA, KO, RU vb.)
- [x] **1.4** **Konuşma Akışı (`ConversationFeed`):**
  - Konuşmacı tarafına göre renk kodlu ve hizalı çeviri kartları (`LazyColumn`)
  - Kart içinde: kaynak metin, belirgin çeviri metni, **🔊 Tekrar Seslendir** butonu, kopyala aksiyonu, Online/Offline mini rozeti
  - Dinleme sırasında en altta beliren canlı döküm (**Live Transcript**) kartı
  - Boş sohbet ekranı için sade kullanım ipucu
- [x] **1.5** **Alt Çift Mikrofon Dock'u & Akıllı Hibrit Jest:**
  - Sol ve Sağ büyük başparmak dostu mikrofon butonları (`pointerInput` ile kesin süre ölçümü)
  - `< 350 ms` dokunuş = **Toggle** (başlat/durdur), `≥ 350 ms` basılı tutma = **Push-to-Talk** (bırakınca çevir)
  - Dinlerken canlı ses seviyesi (`rmsDb`) pulse animasyonu + haptic feedback
  - Ortada yardımcı buton (Klavye girişi / Yüz Yüze Mod kısayolu)

---

### Faz 2: Native Android Ses Tanıma (STT) ve Seslendirme (TTS) Motoru
- [x] **2.1** `RECORD_AUDIO` çalışma zamanı izin akışını (`ActivityResultContracts.RequestPermission`) ve açıklayıcı izin uyarılarını ekle
- [x] **2.2** `SpeechRecognitionManager` implementasyonu (`android.speech.SpeechRecognizer`):
  - Seçili dilin BCP-47 locale koduna göre (ör. `tr-TR`, `en-US`, `zh-CN`) dinleme
  - Canlı `onPartialResults` ve `onRmsChanged` akışı
  - Offline modda `RecognizerIntent.EXTRA_PREFER_OFFLINE = true` desteği
  - Main thread yaşam döngüsü güvenliği ve temiz `destroy()` yönetimi
- [x] **2.3** `TtsManager` implementasyonu (`android.speech.tts.TextToSpeech`):
  - Hedef dilin locale'ine göre otomatik seslendirme
  - `UtteranceProgressListener` ile seslendirme başlangıç/bitiş durumlarının anlık takibi
  - Konuşma hızı (0.75x – 1.25x) ve otomatik seslendirme aç/kapa ayarı
  - Kart üzerindeki 🔊 butonuna basınca ilgili kartın çevirisini tekrar oynatma (aktif oynatılan kartta animasyonlu hoparlör ikonu)
- [x] **2.4** **Barge-in / Çakışma Koruması:** TTS oynarken mikrofona basılırsa TTS anında durur (`stop()`) ve dinlemeye geçer; dinlerken diğer mikrofona basılırsa mevcut oturum güvenli şekilde kapatılır

---

### Faz 3: Hibrit Çeviri Motoru (Online + Offline Mod)
- [x] **3.1** `TranslationEngine` arayüzünü ve dil kodu eşleştiriciyi (`BCP-47` ↔ `MLKit TranslateLanguage`) oluştur
- [x] **3.2** **Online Çeviri Motoru (`OnlineTranslationEngine`):**
  - Gemini REST API (OkHttp) ile konuşma diline uygun, doğal ve düşük gecikmeli çeviri
  - İsteğe bağlı son 2 mesajlık kısa bağlam desteği (zamirlerin ve konuşma akışının doğru çevrilmesi için)
  - Zaman aşımı ve hata yönetimi
- [x] **3.3** **Offline Çeviri Motoru (`OfflineTranslationEngine`):**
  - Google ML Kit On-Device Translation (`com.google.mlkit:translate`) entegrasyonu
  - Dil paketlerinin cihazda yüklü olup olmadığını kontrol etme (`RemoteModelManager`)
  - İnternetsiz ortamda < 300 ms çeviri akışı
- [x] **3.4** **Hibrit Koordinatör (`HybridTranslationCoordinator`):**
  - 3 çalışma modu: `Otomatik (Hibrit)`, `Sadece Online`, `Sadece Offline`
  - `ConnectivityManager` (`NetworkCallback`) ile anlık ağ değişimi izleme
  - Otomatik modda internet yoksa veya online servis hata verirse kesintisiz offline fallback + paket eksikse kullanıcıya tek dokunuşla "Offline paketi indir" önerisi
- [x] **3.5** **Offline Dil Paketi Yöneticisi (Küre 🌐 Menüsü):**
  - Seçili dil çifti ve diğer diller için paket durumu (Yüklü / İndir / Sil)
  - İndirme ilerleme göstergesi ve depolama boyutu bilgisi (~30 MB)
  - Mobil veri uyarısı (`DownloadConditions`)

---

### Faz 4: Kalıcılık ve Gelişmiş Kullanıcı Deneyimi
- [x] **4.1** `DataStore Preferences` ile kullanıcı tercihlerinin kaydedilmesi (Sol/Sağ dil, Online/Offline modu, otomatik seslendirme, konuşma hızı `0.50x–1.50x`, Kadın/Erkek ses, Açık/Koyu/Sistem tema, yazı boyutu, titreşim, ekranı açık tut, API anahtarı)
- [x] **4.2** Kalıcı yerel sohbet geçmişi (`ConversationHistoryRepository`, son 200 mesaj), onaylı temizleme ve paylaşma (`Share`)
- [x] **4.3** **Klavye ile Metin Çevirisi:** Gürültülü ortamlarda konuşmak yerine yazıp çevirtme ve seslendirme
- [x] **4.4** **Yüz Yüze Mod (Split / Flip 180°):** Telefon iki kişi arasına masaya konduğunda karşı tarafın metnini 180° döndürerek okunabilir kılma
- [x] **4.5** Çeviri metnini tam ekran büyük puntoyla gösterme (karşı tarafa ekranı uzatıp okutmak + seslendirmek için) ve **Genel Ayarlar & Hakkında** ekranı

---

### Faz 5: Test, Optimizasyon ve Yayın Hazırlığı
- [x] **5.1** Birim testleri (`./gradlew :app:testDebugUnitTest`):
  - `TranslatorViewModel` durum makinesi geçişleri ve barge-in koruması
  - `HybridTranslationCoordinator` Online -> Offline fallback senaryoları
  - Akıllı hibrit mikrofon jestinin `< 350 ms` (Toggle) vs `≥ 350 ms` (Hold) ayrımı
- [ ] **5.2** Compose UI testleri: Dil takası, kart oluşturma, offline/online rozet gösterimi
- [ ] **5.3** Gerçek Android cihazda (`adb`) uçtan uca test:
  - Uçak modunda (Offline) Türkçe ↔ İngilizce tam sesli çeviri testi
  - Online modda uzun cümle ve deyim çevirisi gecikme ölçümü
  - Farklı ekran boyutlarında taşma/klavye uyumu kontrolü
- [ ] **5.4** Uygulama ikonu, Splash Screen ve imzalı Release APK / AAB üretimi

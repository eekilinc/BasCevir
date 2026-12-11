<div align="center">

<img src="docs/logo.svg" alt="BasÇevir Logo" width="116" height="116" />

# BasÇevir

**Tek telefonda, iki kişi arasında anlık, çift yönlü, Online AI + Offline sesli çeviri uygulaması**

<p>
  <a href="https://github.com/eekilinc/BasCevir/releases/latest">
    <img src="https://img.shields.io/github/v/release/eekilinc/BasCevir?style=for-the-badge&logo=github&color=F59E0B&label=S%C3%BCr%C3%BCm" alt="Son Sürüm" />
  </a>
  <a href="https://github.com/eekilinc/BasCevir/actions/workflows/android-release.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/eekilinc/BasCevir/android-release.yml?branch=main&style=for-the-badge&logo=githubactions&label=CI%20Build" alt="CI Durumu" />
  </a>
  <a href="https://github.com/eekilinc/BasCevir/releases">
    <img src="https://img.shields.io/github/downloads/eekilinc/BasCevir/total?style=for-the-badge&logo=android&color=38BDF8&label=%C4%B0ndirme" alt="Toplam İndirme" />
  </a>
  <a href="https://github.com/eekilinc/BasCevir/releases/latest">
    <img src="https://img.shields.io/github/release-date/eekilinc/BasCevir?style=for-the-badge&color=22C55E&label=Son%20Yay%C4%B1n" alt="Son Yayın Tarihi" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Offline-Google%20ML%20Kit-F97316?style=flat-square&logo=google&logoColor=white" alt="Google ML Kit" />
  <img src="https://img.shields.io/badge/Online-Gemini%20AI-8E75B2?style=flat-square&logo=googlegemini&logoColor=white" alt="Gemini AI" />
</p>

<br />

<a href="https://github.com/eekilinc/BasCevir/releases/latest">
  <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20En%20Son%20APK'y%C4%B1%20%C4%B0ndir-GitHub%20Releases-F59E0B?style=for-the-badge&labelColor=0D0F14" alt="En Son APK İndir" />
</a>

</div>

---

## ✨ Neden BasÇevir?

Çin'de yaygın olarak kullanılan fiziksel çift butonlu cep çeviri cihazlarının hızını ve sadeliğini, modern **Native Android (Kotlin + Jetpack Compose)** deneyimiyle cebine getirir. İki kişi aynı telefonu paylaşırken kimin konuştuğunu seçmeye gerek kalmaz: **Sol taraf kendi dilini, sağ taraf kendi dilini konuşur — anında çevrilir ve seslendirilir.**

---

## 🚀 Öne Çıkan Özellikler

| Özellik | Açıklama |
| :--- | :--- |
| 🎙️ **Akıllı Hibrit Çift Mikrofon** | **Kısa dokunuş** ile aç/kapat (Toggle) ya da **basılı tut** ile telsiz (Push-to-Talk) gibi kullan. Anlık ses dalgası ve canlı döküm (*live transcript*) destekli. |
| 🌐 **Hibrit Online + Offline Motor** | İnternet ve API anahtarı varsa **Gemini AI** ile doğal deyim/konuşma çevirisi; internet yoksa veya uçak modundaysa **Google ML Kit** ile tamamen cihaz içi (<300 ms) çeviri. |
| 📦 **Offline Dil Paketi Yöneticisi** | Üst sağdaki **🌐 Küre** menüsünden ~30 MB'lık çevrimdışı dil paketlerini tek dokunuşla indir/sil, Wi-Fi kısıtlamasını yönet. |
| 🔊 **Kadın / Erkek Ses & Hız Ayarı** | `0.50x – 1.50x` aralığında hassas hız kaydırıcısı + **Çok Yavaş / Yavaş / Normal / Hızlı** ön ayarları, **Kadın / Erkek / Varsayılan** ses seçimi ve canlı **"Sesi Dene"** önizlemesi. |
| 🌓 **Açık / Koyu / Sistem Teması** | Gece OLED dostu koyu tema, gün ışığında yüksek kontrastlı açık tema ve **Küçük / Normal / Büyük** yazı boyutu seçenekleri. |
| 📺 **Tam Ekran Büyük Punto & 180° Yüz Yüze Mod** | Gürültülü sokakta/takside çeviri kartına dokunarak karşı tarafa dev puntoyla göster; masada otururken sol kartları 180° döndür. |
| 💾 **Kalıcı Geçmiş & Paylaşım** | Son 200 çeviri cihazda güvenle saklanır; her kartta saat damgası, tekrar seslendirme (🔊), kopyalama ve paylaşma (WhatsApp/WeChat) bulunur. |
| ⬆️ **Uygulama İçi Otomatik Güncelleme** | GitHub Releases üzerinden yeni sürümü otomatik algılar, ilerleme çubuğuyla APK'yı indirip kurulumu doğrudan başlatır. |

---

## 🌍 Desteklenen Diller (12 Dil / Lehçe)

`Türkçe (TR)` · `İngilizce (ABD & Birleşik Krallık)` · `Çince (Mandarin)` · `Almanca` · `Fransızca` · `İspanyolca` · `Arapça` · `Rusça` · `Japonca` · `Korece` · `İtalyanca`

---

## 📲 Hızlı Kurulum (Android)

1. **[En Son Sürüm (GitHub Releases)](https://github.com/eekilinc/BasCevir/releases/latest)** sayfasından güncel `BasCevir-vX.Y.Z.apk` dosyasını indir ve kur.
2. İlk açılışta sağ üstteki **🌐 Küre** menüsünden **Paketler** sekmesine girip çevrimdışı kullanacağın dilleri (ör. **Türkçe**, **İngilizce**, **Çince**) indir.
3. *(İsteğe bağlı)* Daha doğal deyim ve bağlam çevirisi için **Ses & Mod** sekmesinden kendi **Gemini API** anahtarını ekleyebilirsin.
4. Bundan sonraki güncellemeleri uygulama içinden **⚙️ Ayarlar → Genel & Hakkında → Güncellemeleri Denetle** ile tek dokunuşla alabilirsin.

---

## 🏗️ Mimari & Çekirdek Akış

BasÇevir, **MVVM + UDF (Unidirectional Data Flow)** ve **Feature-First Clean Architecture** prensipleriyle geliştirilmiştir. Ses çakışmasını (echo) önlemek için **Barge-in** korumalı tek bir durum makinesi kullanır:

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Listening : Sol/Sağ Mikrofon (Kısa Dokunuş veya Basılı Tut)
    Listening --> Translating : Bırakma / Tekrar Dokunma / Sessizlik
    Listening --> Idle : İptal
    Translating --> Speaking : Online (Gemini) veya Offline (ML Kit)
    Translating --> Error : Ağ + Offline Paket Yok
    Speaking --> Idle : Seslendirme Bitti
    Speaking --> Listening : Diğer Mikrofona Basıldı (Anında Barge-in)
    Error --> Idle : Hata Kapatıldı
```

### Klasör Yapısı

```text
app/src/main/java/com/bascevir/app/
├── core/
│   ├── audio/          # AndroidSpeechRecognitionManager (cold-start retry) & TtsManager (VoiceGenderSelector)
│   ├── model/          # SupportedLanguage (BCP-47 ↔ ML Kit eşleştirmesi)
│   ├── network/        # ConnectivityManager StateFlow izleyici
│   ├── theme/          # Dinamik Açık/Koyu paletler & BasCevirLogoMark
│   └── update/         # GitHubAppUpdateManager (SemVer + APK indirme + FileProvider kurulum)
├── data/local/         # DataStore Preferences & JSON ConversationHistoryRepository
└── feature/
    ├── translator/     # HybridTranslationCoordinator, Online/Offline motorlar, ViewModel & UI
    └── languagepacks/  # Ses & Mod · Offline Paketler · Genel & Hakkında bottom sheet
```

---

## 🛠️ Geliştiriciler İçin Yerel Derleme

```bash
# 1. Depoyu klonla
git clone https://github.com/eekilinc/BasCevir.git
cd BasCevir

# 2. Yerel ayar dosyasını oluştur (local.properties Git'e eklenmez)
cp local.properties.example local.properties
# local.properties içinde sdk.dir (ve isteğe bağlı GEMINI_API_KEY) alanlarını doldur

# 3. Birim testlerini çalıştır ve APK derle
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

### Otomatik GitHub Releases (CI/CD) & Sabit Keystore
Her `v*` etiketi (ör. `git tag -a v0.3.0 -m "v0.3.0" && git push origin v0.3.0`) push edildiğinde [android-release.yml](.github/workflows/android-release.yml) otomatik olarak birim testlerini çalıştırır, imzalı APK üretir ve **GitHub Releases**'te yayınlar.

> **💡 Uygulama içi güncellemenin eski sürümü silmeden üstüne kurulabilmesi için** GitHub repo ayarlarında (`Settings → Secrets and variables → Actions`) şu 4 secret tanımlanabilir:
> `KEYSTORE_BASE64` · `KEYSTORE_PASSWORD` · `KEY_ALIAS` · `KEY_PASSWORD`
> *(İsteğe bağlı olarak `GEMINI_API_KEY` de eklenebilir.)*

---

<div align="center">
  <sub>Kotlin & Jetpack Compose ile geliştirildi · <a href="https://github.com/eekilinc/BasCevir/releases/latest">Son Sürümü İndir</a></sub>
</div>

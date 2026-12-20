<div align="center">

<img src="docs/logo.svg" alt="BasÇevir Logo" width="116" height="116" />

# BasÇevir

**Tek telefonda, iki kişi arasında anlık, çift yönlü, Online AI + Offline sesli ve kameralı çeviri uygulaması**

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
  <img src="https://img.shields.io/badge/Offline-ML%20Kit%20Translate%20%26%20OCR-F97316?style=flat-square&logo=google&logoColor=white" alt="Google ML Kit" />
  <img src="https://img.shields.io/badge/Online-Gemini%20AI-8E75B2?style=flat-square&logo=googlegemini&logoColor=white" alt="Gemini AI" />
</p>

<br />

<a href="https://github.com/eekilinc/BasCevir/releases/latest">
  <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20En%20Son%20APK'y%C4%B1%20%C4%B0ndir-GitHub%20Releases-F59E0B?style=for-the-badge&labelColor=0D0F14" alt="En Son APK İndir" />
</a>

</div>

---

## 📱 Arayüz Önizleme

<div align="center">
  <table>
    <tr>
      <td align="center"><strong>Koyu Tema &amp; Pinyin + Waveform</strong></td>
      <td align="center"><strong>Açık Tema &amp; Offline Mod</strong></td>
      <td align="center"><strong>180° Split Yüz Yüze Mod</strong></td>
    </tr>
    <tr>
      <td><img src="docs/preview-dark.svg" width="230" alt="Koyu Tema" /></td>
      <td><img src="docs/preview-light.svg" width="230" alt="Açık Tema" /></td>
      <td><img src="docs/preview-face-to-face.svg" width="230" alt="Yüz Yüze Mod" /></td>
    </tr>
  </table>
</div>

---

## ✨ Premium Özellikler

| Özellik | Açıklama |
| :--- | :--- |
| 🎙️ **Akıllı Hibrit Çift Mikrofon** | **Kısa dokunuş** ile aç/kapat (Toggle) ya da **basılı tut** ile telsiz (Push-to-Talk) gibi kullan. Anlık 7 çubuklu **Waveform Equalizer** ve canlı döküm destekli. |
| ∞ **Eller Serbest (Hands-Free) Sohbet** | Bir konuşmacı bitirip seslendirme tamamlandığında otomatik olarak karşı tarafın mikrofonu açılır. |
| 🔄 **Gerçek Split 180° Yüz Yüze Mod** | Ekranı ortadan ikiye bölüp üst yarıyı tamamen karşı tarafa (kendi dili, kartı ve mikrofonuyla 180° ters) döndürür. |
| 🈶 **Latin Okunuş / Telaffuz (Pinyin vb.)** | Çince, Japonca, Korece, Arapça ve Rusça çevirilerde hemen altında okunuş gösterir (Online'da Gemini AI, Offline'da yerleşik Android ICU motoru). |
| 📷 **Kamera & Galeri OCR Çeviri** | Menü, tabela veya ekran görüntüsünden ML Kit (Latin + Çince) ile metin okuyup düzenleyerek anında çevirir. |
| ⭐ **Favoriler & Hazır Seyahat İfadeleri** | Kartları yıldızla, Pinyin'li hazır Çince/İngilizce seyahat cümlelerini çevrimdışı tek dokunuşla seslendir. |
| ✏️ **Kart İçi Düzelt & Yeniden Çevir** | Mikrofon bir kelimeyi yanlış duyduğunda tüm cümleyi baştan söylemek yerine kartı düzenleyip anında tekrar çevirt. |
| 🎭 **Hitap Tonu (Samimi / Doğal / Resmi)** | Gemini AI çevirilerinde özellikle Asya ve Avrupa dilleri için konuşma nezaket tonunu tek dokunuşla ayarla. |
| 🔊 **Kadın / Erkek Ses & Yavaş/Hızlı Okuma** | `0.50x – 1.50x` hassas hız kaydırıcısı, 4 hazır ön ayar, **Kadın / Erkek / Varsayılan** ses seçimi ve **"Sesi Dene"** önizlemesi. |
| 🌐 **Hibrit Online + Offline Motor** | İnternet ve API anahtarı varsa **Gemini AI** (son 2 mesaj bağlamlı), yoksa **Google ML Kit** ile cihaz içi çeviri. |
| 🌍 **Türkçe / English Arayüz Dili** | Uygulama arayüzünü tek dokunuşla Türkçe veya İngilizce kullan. |
| ⚡ **Quick Settings Tile & Splash Screen** | Bildirim paneli kısayolu ile tek dokunuşta açılış + Android 12+ koyu açılış ekranı + **Spring** kart animasyonları. |
| ⬆️ **Akıllı Uygulama İçi Güncelleme** | GitHub Releases'ten cihazın işlemci mimarisine (`arm64-v8a` / `armeabi-v7a` / `universal`) uygun en küçük **R8 optimize** APK'yı otomatik seçip kurar. |
| 📻 **Ses Tuşlarıyla Bas-Konuş (Opsiyonel)** | *Ses Aç* = Sol dil, *Ses Kıs* = Sağ dil. Ekrana bakmadan fiziksel çeviri cihazı gibi kullan. |
| 🩺 **Offline Teşhis & JSON Yedekleme** | Seçili dillerin ML Kit + TTS kurulum durumunu gör, eksik ses paketleri için tek tıkla sistem ayarlarına git ve favori/geçmiş/ayarları JSON olarak yedekle. |
| 🔎 **Arama, Dışa Aktarma & Hızlı Çiftler** | Sohbette anlık arama (Pinyin dahil), `.txt` dışa aktarma, son dil çiftleri kısayolu ve özel favori cümle ekleme. |

---

## 🌍 Desteklenen Diller (12 Dil / Lehçe)

`Türkçe (TR)` · `İngilizce (ABD & Birleşik Krallık)` · `Çince (Mandarin + Pinyin)` · `Almanca` · `Fransızca` · `İspanyolca` · `Arapça` · `Rusça` · `Japonca` · `Korece` · `İtalyanca`

---

## 📲 Hızlı Kurulum (Android)

1. **[En Son Sürüm (GitHub Releases)](https://github.com/eekilinc/BasCevir/releases/latest)** sayfasından telefonuna uygun APK'yı indir ve kur:
   - **Modern telefonlar (en küçük boyut, önerilen):** `BasCevir-vX.Y.Z-arm64-v8a.apk`
   - **Eski 32-bit telefonlar:** `BasCevir-vX.Y.Z-armeabi-v7a.apk`
   - **Emin değilsen:** `BasCevir-vX.Y.Z-universal.apk`
2. İlk açılışta sağ üstteki **🌐 Küre → Paketler** sekmesinden çevrimdışı kullanacağın dilleri (ör. **Türkçe**, **İngilizce**, **Çince**) indir.
3. *(İsteğe bağlı)* **Ses & Mod** sekmesinden kendi **Gemini API** anahtarını ekleyerek AI çeviri, hitap tonu ve bağlam özelliklerini aktif et.
4. Sonraki tüm güncellemeleri uygulama içinden **⚙️ Ayarlar → Genel & Hakkında → Güncellemeleri Denetle** ile tek dokunuşla kur!

---

## 🏗️ Mimari

```text
app/src/main/java/com/bascevir/app/
├── core/
│   ├── audio/          # SpeechRecognizer (cold-start retry + warmUp) & TTS (VoiceGenderSelector)
│   ├── i18n/           # AppStrings (Türkçe / English anlık arayüz dili)
│   ├── model/          # SupportedLanguage & TransliterationHelper (Android ICU Pinyin/Latin)
│   ├── network/        # ConnectivityManager StateFlow izleyici
│   ├── ocr/            # ML Kit Text Recognition (Latin + Chinese)
│   ├── theme/          # Dinamik Açık/Koyu paletler & BasCevirLogoMark
│   ├── tile/           # Quick Settings TileService
│   └── update/         # GitHubAppUpdateManager (ABI-aware APK seçici + FileProvider)
├── data/local/         # DataStore Preferences, History JSON & Phrasebook JSON
└── feature/
    ├── translator/     # HybridTranslationCoordinator, SplitFaceToFaceView, WaveformEqualizer, ViewModel
    ├── phrasebook/     # Yıldızlı Favoriler & Hazır Seyahat İfadeleri sheet'i
    ├── ocr/            # Kamera & Galeri OCR diyalogu
    └── languagepacks/  # Ses & Mod · Paketler · Genel & Hakkında sheet'i
```

---

## 🛠️ Geliştiriciler İçin Yerel Derleme

```bash
git clone https://github.com/eekilinc/BasCevir.git
cd BasCevir
cp local.properties.example local.properties
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

---

<div align="center">
  <sub>MIT Lisansı · Kotlin &amp; Jetpack Compose ile geliştirildi · <a href="https://github.com/eekilinc/BasCevir/releases/latest">Son Sürümü İndir</a></sub>
</div>

# BasÇevir — Gizlilik Politikası / Privacy Policy

**Son güncelleme / Last updated:** 2026-12-24  
**Uygulama / Application:** BasÇevir (`com.bascevir.app`)  
**Geliştirici / Developer:** eekilinc (`https://github.com/eekilinc/BasCevir`)

---

## Türkçe

BasÇevir, kullanıcı gizliliğini öncelikli kabul eder. Uygulama kendi sunucusunu barındırmaz, hesap/üyelik gerektirmez ve kişisel verilerinizi geliştiriciye veya reklam ağlarına göndermez.

### 1. İzinler ve Kullanım Amaçları
- **Mikrofon (`RECORD_AUDIO`):** Yalnızca kullanıcı mikrofon butonuna (veya ayarlardan etkinleştirildiyse fiziksel ses tuşuna) bastığında konuşmayı metne dönüştürmek (Android `SpeechRecognizer`) için kullanılır. Ses kayıtları uygulama tarafından saklanmaz veya geliştiriciye gönderilmez.
- **Kamera (`CAMERA`):** Yalnızca kullanıcı Kamera/OCR özelliğini seçtiğinde menü, tabela veya belge metnini okumak (Google ML Kit On-Device OCR) için kullanılır. Fotoğraflar cihaz içi önbellekte geçici olarak işlenir ve geliştirici sunucularına yüklenmez.
- **İnternet ve Ağ Durumu (`INTERNET`, `ACCESS_NETWORK_STATE`):** Çevrimiçi mod seçiliyse çeviri isteklerini ve offline dil paketi indirmelerini gerçekleştirmek için kullanılır.

### 2. Veri Depolama
- **Cihaz İçi Veriler:** Sohbet geçmişi (son 200 mesaj), favori ifadeler ve uygulama ayarları yalnızca kullanıcının cihazında saklanır. Kullanıcı istediği zaman sohbeti temizleyebilir, geçmiş kaydını kapatabilir veya ayarları sıfırlayabilir.
- **API Anahtarı:** Kullanıcının isteğe bağlı olarak girdiği Gemini API anahtarı yalnızca cihazdaki uygulama depolama alanında tutulur ve Android bulut yedeğine (`cloud-backup` / `device-transfer`) **dahil edilmez**.

### 3. Üçüncü Taraf Hizmetler
- **Google ML Kit (Çevrimdışı Çeviri & OCR):** Dil paketleri Google'dan indirilir; çeviri ve metin tanıma işlemleri cihaz üzerinde gerçekleşir.
- **Google Android Speech Services / TTS:** Konuşma tanıma ve seslendirme cihazın varsayılan Android servisleri tarafından işlenir.
- **Google Gemini API (İsteğe Bağlı):** Yalnızca kullanıcı kendi API anahtarını girip çevrimiçi modu kullandığında, çevrilecek metin doğrudan Google Gemini API'ye HTTPS üzerinden iletilir.

### 4. Çocukların Gizliliği
BasÇevir 13 yaş altı çocuklara özel olarak tasarlanmamıştır ve bilerek kişisel veri toplamaz.

### 5. İletişim
Gizlilik politikasıyla ilgili sorularınız için: https://github.com/eekilinc/BasCevir/issues

---

## English

BasÇevir prioritizes user privacy. The app does not operate its own backend server, does not require user accounts, and does not sell or send personal data to developers or advertising networks.

### 1. Permissions & Purposes
- **Microphone (`RECORD_AUDIO`):** Used solely when the user presses a microphone button (or volume-button push-to-talk if enabled) to convert speech to text via Android `SpeechRecognizer`. Audio is not recorded or stored by the app.
- **Camera (`CAMERA`):** Used solely when the user launches Camera/OCR translation to read text from menus, signs, or documents via Google ML Kit on-device OCR. Photos are processed temporarily in local cache and never uploaded to developer servers.
- **Internet & Network State (`INTERNET`, `ACCESS_NETWORK_STATE`):** Used for optional online translations and downloading ML Kit offline language packs.

### 2. Data Storage
- **Local Storage:** Conversation history (last 200 messages), favorite phrases, and preferences are stored strictly on-device. Users can clear history, disable saving, or reset settings at any time.
- **API Key Protection:** An optional user-supplied Gemini API key is stored only locally and is **excluded** from Android cloud backups and device transfers.

### 3. Third-Party Services
- **Google ML Kit (On-Device Translate & OCR):** Language models are downloaded from Google; translation and OCR run locally on-device.
- **Android SpeechRecognizer & TextToSpeech:** Handled by the device's configured system speech services.
- **Google Gemini API (Optional):** Only used when the user provides their own API key and selects Online/Auto mode; text to translate is sent directly to Google Gemini API over HTTPS.

### 4. Children's Privacy
BasÇevir is not directed at children under 13 and does not knowingly collect personal information.

### 5. Contact
For privacy questions, open an issue at: https://github.com/eekilinc/BasCevir/issues

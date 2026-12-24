# BasÇevir — Google Play Store Yayınlama Rehberi & Hazır Metinler

Bu dosya, BasÇevir **`play`** flavor'ını (`com.bascevir.app`) Google Play Console'a yüklerken kullanacağın tüm hazır metinleri ve form cevaplarını içerir.

---

## 1. Mağaza Girişi Metinleri (Türkçe — Varsayılan)

- **Uygulama Adı (≤ 30 karakter):**  
  `BasÇevir: Sesli & OCR Çeviri` *(28 karakter)*

- **Kısa Açıklama (≤ 80 karakter):**  
  `Çift butonlu anlık sesli ve kameralı çeviri. Offline ML Kit ve AI destekli!` *(75 karakter)*

- **Tam Açıklama (≤ 4000 karakter):**
  ```text
  BasÇevir, iki farklı dil konuşan kişinin tek bir telefon üzerinden anlık, çift yönlü, hızlı ve doğal iletişim kurmasını sağlayan sesli ve kameralı (OCR) çeviri uygulamasıdır.

  Fiziksel cep çeviri cihazlarının ergonomisini modern Android deneyimiyle birleştirir: Sol taraf kendi dilini konuşur, sağ taraf kendi dilini konuşur — çeviri anında ekrana düşer ve seslendirilir.

  ÖNE ÇIKAN ÖZELLİKLER
  • Akıllı Hibrit Çift Mikrofon: Kısa dokunuşla aç/kapat (Toggle) ya da basılı tutarak telsiz (Push-to-Talk) gibi kullanın. Anlık ses dalgası ve canlı döküm destekli.
  • Gerçek 180° Split Yüz Yüze Mod: Masada karşılıklı otururken ekranı ortadan ikiye bölüp üst yarıyı karşı taraf için döndürün.
  • Çevrimdışı (Offline) Çalışma: Google ML Kit dil paketlerini (~30 MB) bir kez indirerek internet olmadan, uçak modunda bile hızlı çeviri yapın.
  • İsteğe Bağlı Yapay Zeka (Online AI): Kendi Gemini API anahtarınızı ekleyerek bağlama duyarlı, doğal deyim çevirisi ve Samimi / Doğal / Resmi hitap tonu kullanın.
  • Pinyin & Latin Okunuş: Çince, Japonca, Korece, Arapça ve Rusça çevirilerde hemen altında okunuş/telaffuz gösterimi.
  • Kamera & Galeri OCR Çeviri: Menü, tabela veya ekran görüntüsündeki yazıları okuyup düzenleyerek anında çevirin.
  • Favoriler & Seyahat Sözlüğü: Sık kullanılan cümleleri yıldızlayın, kendi ifadelerinizi ekleyin veya hazır Çince/İngilizce seyahat cümlelerini tek dokunuşla seslendirin.
  • Ses Özelleştirme: 0.50x – 1.50x konuşma hızı, Kadın / Erkek / Varsayılan ses seçimi ve canlı ses önizlemesi.
  • Eller Serbest Mod & Ses Tuşu Bas-Konuş: İsterseniz eller serbest sürekli sohbet ya da fiziksel ses aç/kıs tuşlarıyla telsiz kullanımı.
  • Tam Gizlilik: Hesap gerekmez, reklam yoktur. Sohbet geçmişi ve ayarlar yalnızca cihazınızda saklanır; JSON olarak yedekleyip geri yükleyebilirsiniz.

  DESTEKLENEN DİLLER
  Türkçe, İngilizce (ABD & BK), Çince (Mandarin + Pinyin), Almanca, Fransızca, İspanyolca, Arapça, Rusça, Japonca, Korece, İtalyanca.
  ```

---

## 2. Mağaza Girişi Metinleri (English — İkincil Dil)

- **App Name (≤ 30 chars):**  
  `BasÇevir: Voice & OCR`

- **Short Description (≤ 80 chars):**  
  `Dual-button real-time voice & camera translator. Offline ML Kit & AI ready.`

---

## 3. Zorunlu Bağlantılar & Kategori
- **Kategori:** Araçlar (`Tools`) veya Seyahat ve Yerel (`Travel & Local`)
- **Ücretsiz / Ücretli:** Ücretsiz (Reklam içermez / Uygulama içi satın alma yok)
- **Gizlilik Politikası URL'si:**  
  `https://github.com/eekilinc/BasCevir/blob/main/docs/privacy-policy.md`  
  *(Not: Depo herkese açık (public) ise bu URL doğrudan HTTPS üzerinden erişilebilir; istersen GitHub Pages açarak HTML olarak da yayınlayabilirsin.)*
- **İletişim E-posta:** Kendi geliştirici e-postanı gir
- **Web Sitesi:** `https://github.com/eekilinc/BasCevir`

---

## 4. Veri Güvenliği (Data Safety) Formu Cevapları
1. **Uygulama kullanıcı verisi topluyor veya paylaşıyor mu?**
   - **Geliştiriciye veri toplama:** Hayır (kendi sunucumuz yok, hesap yok, reklam/analitik SDK yok).
   - **İsteğe bağlı çevrimiçi çeviri / ML Kit notu:** Google Play rehberine göre cihaz içi ML Kit indirmeleri veri toplama sayılmaz. Kullanıcı kendi Gemini API anahtarını girerse çevrilmek istenen metin HTTPS üzerinden Google'a gider (uygulama bunu *isteğe bağlı / şifreli aktarım* olarak belirt).
2. **Tüm veriler aktarım sırasında şifreleniyor mu?** **Evet** (HTTPS/TLS).
3. **Kullanıcı verilerinin silinmesini talep etme yolu var mı?** Uygulama hesap oluşturmadığı ve veriler yalnızca cihazda tutulduğu için kullanıcı uygulama içinden ("Sohbeti Temizle" / "Ayarları Sıfırla") veya uygulamayı kaldırarak tüm verilerini anında silebilir.

---

## 5. Uygulama Erişimi, Reklamlar & İçerik Derecelendirmesi (IARC)
- **Uygulama Erişimi:** *Tüm işlevler özel erişim/giriş olmadan kullanılabilir.*
- **Reklamlar:** *Hayır, uygulamamda reklam yok.*
- **Hedef Kitle:** *13+ / 18+ (çocuklara özel değil; 13–15 seçmezsen Aileler Politikası ek incelemesine girmezsin).*
- **İçerik Derecelendirmesi (IARC):** *Yardımcı Uygulama / Verimlilik (Utility)* — Şiddet, cinsellik, kumar, kullanıcılar arası açık sosyal paylaşım **Hayır**.
- **Haber Uygulaması / Finans / Sağlık / Devlet:** Tümü **Hayır**.

---

## 6. Hazır Görseller (`docs/play-store/`)
- **Uygulama İkonu:** `docs/play-store/icon-512.png` (**512×512 PNG**)
- **Özellik Grafiği (Feature Graphic):** `docs/play-store/feature-graphic-1024x500.png` (**1024×500 PNG**)
- **Telefon Ekran Görüntüleri (2–8 adet zorunlu!):** Kendi telefonundan en az **2–4 gerçek ekran görüntüsü** alman yeterli (1080×2400 veya benzeri dikey PNG/JPEG):
  1. Ana ekran (Türkçe ↔ Çince, Pinyin + Waveform)
  2. Açık tema görünümü
  3. 180° Split Yüz Yüze Mod
  4. Kamera OCR veya Favori Seyahat İfadeleri sheet'i

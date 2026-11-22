# Renk Tüpleri – Android (v1.3.2)

Kotlin + Jetpack Compose + Material 3 + Hilt + DataStore ile geliştirilmiş modern, çevrimdışı ve LAN destekli Android bulmaca oyunu.

## Özellikler

- **Royal Pacing & Saraylar Sistemi (Sonsuz Ölçeklenebilir):** 
  - Her 10 bölümde bir dinamik ritim: 5. Bölüm Zor 🟣, 9. Bölüm Süper Zor 🔴, 10. Bölüm Hükümdar / Vezir Boss Düellosu 👑.
  - Her 100 bölümde bir Çağ değişimi: 1–100 Şah Sarayı, 101–200 Sultan Divanı, 201–300 Han Otağı, 301–400 Halife Köşkü (binlerce bölüme uzanan algoritmik yapı).
  - **Süre Baskısız Saf Bulmaca (v1.3.1):** Boss seviyelerinde geri sayım stresi yerine stratejik hamle sayacı odaklı saf bulmaca deneyimi.
- **Top Takası Güçlendiricisi (Swap Booster - v1.3.0):**
  - Tıkandığınız anlarda iki tüpün en üst toplarını kavisli animasyonla çapraz yer değiştiren sihirli güçlendirici.
  - Alt araç çubuğuna entegre; altın veya takas jetonuyla kullanılabilir.
- **%100 Çözülebilir Seviye Motoru:** `LevelGenerator` ve `Solver` ile matematiksel olarak doğrulanmış, ek tüp almadan tamamen çözülebilir tahtalar.
- **Altın & Büyük Hazine Sandığı Ödül Ekonomisi:**
  - Yıldızlara göre altın kazanımı (10 / 20 / 30 Altın) ve çarpanlar (Zor 2x, Süper Zor 3x).
  - Boss geçildiğinde patlayan Büyük Hazine Sandığı (Altın + Ek Tüp + Geri Alma + Takas Jetonu).
  - Eski oyuncular için geriye dönük hoş geldin altın bonusu (Sıfır veri kaybı).
- **Taktiksel Dengeleme & Hak Sınırları:**
  - Bölüm başı 3 adet ücretsiz Geri Alma hakkı; tüp ekleme, takas ve fazladan geri alma için taktiksel altın/jeton kullanımı.
- **Wi-Fi Düello (LAN) + Kesintisiz Rövanş (Rematch):**
  - Aynı yerel ağda QR kodla anında eşleşme.
  - Maç bittiğinde bağlantı kopmaz; tek tuşla sıfırdan QR okutmadan sınırsız rövanş oynanabilir.
- **Juicy Animasyon & Geri Bildirim Şöleni (v1.3.2):**
  - Menüde nefes alan "Başla" butonu ve hafif salınan cam tüpler.
  - Seviye seçiminde kademeli yumuşak geçişler ve ışıltılı Boss kartları.
  - Top inişinde yaylanma/esneme (Squash & Bounce), tüpler arası yay (arc) uçuşu.
  - Tüp tamamlandığında çok renkli ışıltı partikülleri, tebrikler şeridinin yaylanarak inmesi ve kutlama podyumu.
  - Geçersiz hamle sallanması, konfeti, yenilenen net sesler (`SoundPlayer`) ve titreşim (`Haptics`).
- **Erişilebilirlik & Çoklu Dil:** Renk körlüğü sembol modu, TalkBack açıklamaları, Türkçe ve İngilizce dil desteği.
- **Uygulama İçi Otomatik Güncelleme:** GitHub Releases üzerinden APK indirme ve kurulum desteği.

## Android Studio'da Çalıştırma

1. Android Studio (Ladybug veya üstü) ile bu klasörü (`BallSortPuzzle`) açın.
2. Gradle senkronizasyonunun tamamlanmasını bekleyin.
3. Bir Android emülatör veya USB hata ayıklaması açık cihaz seçip **Run (`app`)** tuşuna basın.

## Testleri Çalıştırma

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Ücretsiz Güncelleme Nasıl Yayınlanır? (GitHub Releases)

1. `app/build.gradle.kts` içinde `versionCode` ve `versionName` artırılır (örn: v1.3.2, versionCode 11).
2. `version.json` dosyasında `latestVersionCode`, `versionName` ve güncelleme notları güncellenir.
3. APK derlenip GitHub Releases bölümüne `app-release.apk` adıyla yüklenir.
4. Kodlar GitHub reposuna push edilir (`git push`).
5. Kullanıcılar oyunu açtığında güncelleme penceresiyle karşılaşır ve tek dokunuşla yeni sürüme geçer.

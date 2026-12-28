# Google Giriş & Bulut Yedekleme Kurulum Rehberi

Oyundaki **Google ile Giriş (Credential Manager + Firebase Auth)** ve **Cloud Firestore yedekleme** altyapısı hazırlandı. Özelliği aktif etmek için aşağıdaki adımları tamamlayın:

1. [Firebase Console](https://console.firebase.google.com/) üzerinde yeni bir proje oluşturun (veya mevcut bir projeyi seçin).
2. **Android Uygulaması Ekle** diyerek paket adını girin:
   - Package name: `com.renktupleri.app`
   - **SHA-1** parmak izini almak için terminalde çalıştırın:
     ```powershell
     keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
     ```
     *(Ayrı bir release keystore kullanıyorsanız onun SHA-1 değerini de ekleyin.)*
3. İndirdiğiniz `google-services.json` dosyasını **`app/google-services.json`** yoluna kopyalayın.
   - `app/build.gradle.kts`, bu dosya bulunduğunda `com.google.gms.google-services` eklentisini otomatik olarak uygular.
4. Firebase Console'da **Authentication → Sign-in method → Google** seçeneğini aktif edin.
5. Firebase Console'da **Firestore Database** oluşturun ve repodaki [`firestore.rules`](./firestore.rules) kurallarını yayınlayın:
   ```powershell
   npx.cmd -y firebase-tools@latest deploy --only firestore:rules
   ```
6. Uygulamayı yeniden derleyip yayınlayın. Ayarlar ekranındaki **Google Hesabı & Bulut Yedekleme** kartı otomatik olarak aktif olacaktır.

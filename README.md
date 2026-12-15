# 🌌 PrismPortal

**PrismPortal**, **Prism Crew** bünyesinde geliştirilen tüm yazılım ve servis ekosistemini (**Prism Files**, **Prism X**, **Prism Portal**, **Prism Translate** ve özellikle **Prism Engine** ile **Prism Net**) tek bir merkezi kimlik doğrulama, sistem hesabı ve iletişim hub'ı altında birleştiren Android tabanlı resmi portal uygulamasıdır.

*Bu platform, eski **PrismID** altyapısının yerini almak üzere daha güvenli, ölçeklenebilir ve modüler bir mimariyle sıfırdan tasarlanmıştır.*

---

## 📋 Genel Bakış ve Amaç

Prism Crew ekosisteminin büyümesiyle birlikte kullanıcıların tüm servislere tek bir hesap üzerinden erişebilmesi, cihaz ayarlarında resmi sistem hesabı olarak tanımlanabilmesi ve sistem duyurularını gerçek zamanlı takip edebilmesi amacıyla **PrismPortal** geliştirilmiştir. Uygulama, yerel XML arayüzleri yerine tamamen modern **Jetpack Compose** ve durum odaklı (State-Driven) mimari üzerine inşa edilmiştir.

---

## ✨ Temel Özellikler

- **Merkezi Kimlik Doğrulama ve Davet Kodu (`RegisterCode`):** Limitsiz kayıt altyapısı ve yönetici onayı gerektiren 6 haneli tek kullanımlık doğrulama kodu güvenliği.
- **Resmi Android Sistem Hesabı Entegrasyonu (`AccountManager` & `SyncAdapter`):** Oturum açan kullanıcıları cihazın **Ayarlar > Hesaplar** altyapısına resmi PrismPortal hesabı olarak kaydeder ve ekosistem uygulamaları arası ortak oturum (SSO) zemini sağlar.
- **Şifre Korumalı Gizli Admin Kontrol Merkezi (`AdminPanel`):** Sunucu taraflı şifreleme (`bcrypt`) ile korunan yönetici ekranı üzerinden bekleyen kayıt kodlarını görüntüleme, tek tıkla kopyalama, uzaktan onaylama ve canlı duyuru yayınlama.
- **Gerçek Zamanlı Duyuru Akışı ve Okundu Takibi:** Bulut veritabanı üzerinden beslenen, uygulama açıkken **her 20 saniyede bir** arka planda sessizce senkronize edilen ve kullanıcı bazlı **"✓ Gönderildi / ✓✓ Görüldü"** durumunu takip eden duyuru sistemi.
- **Ön ve Arka Plan Bildirim Servisi (`WorkManager`):** Uygulama kapalıyken dahi belirli aralıklarla bulut sunucusunu denetleyerek yeni duyuruları cihaz bildirim çubuğuna ileten arka plan işçisi.
- **Özel Tasarım Sistemi & Hareketli Grid Arayüzü:** Material 3 standartlarına uygun karanlık tema, çok katmanlı prizma gradyanları, GPU hızlandırmalı hareketli kareli ızgara (`PrismGridBackground`) ve canlı vektör açılış ekranı (`LoadingScreen`).

---

## 🛠️ Teknoloji Yığını (Tech Stack)

| Katman | Teknoloji / Kütüphane | Açıklama |
| :--- | :--- | :--- |
| **Programlama Dili** | Kotlin | Modern, güvenli ve asenkron destekli Android geliştirme dili |
| **Kullanıcı Arayüzü (UI)** | Jetpack Compose & Material 3 | Bildirimsel (Declarative) ve hareketli Canvas tabanlı arayüz mimarisi |
| **Backend & Veritabanı** | Supabase (PostgreSQL & RPC) | Kimlik doğrulama, şifreli yönetici fonksiyonları ve REST API servisleri |
| **Sistem & Arka Plan** | `AccountManager`, `SyncAdapter`, `WorkManager` | Android sistem hesap entegrasyonu ve periyodik arka plan senkronizasyonu |
| **Yerel Depolama** | Android `SharedPreferences` | Cihaz içi kalıcı oturum ve bildirim durumu yönetimi |
| **Derleme Sistemi** | Gradle (Kotlin DSL) | Modüler bağımlılık ve sürüm yönetimi |

---

## 📂 Proje Mimarisi

Uygulama, sürdürülebilirlik ve kod okunabilirliği açısından katmanlı bir paket yapısına ayrılmıştır:

```text
com.prismcrew.prismPortal/
├── backend/
│   └── PrismBackend.kt            # Supabase Auth, RPC fonksiyonları ve canlı duyuru REST API istemcisi
├── core/
│   ├── service/
│   │   ├── PrismAccountService.kt # Android sistem hesabı (AccountAuthenticator) yöneticisi
│   │   ├── PrismSyncService.kt    # Sistem ayarları görünürlüğü için SyncAdapter ve ContentProvider
│   │   ├── NotificationHelper.kt  # Bildirim kanalı ve anlık duyuru bildirim yöneticisi
│   │   └── AnnouncementWorker.kt  # Uygulama kapalıyken çalışan WorkManager arka plan görevi
│   └── AppNavigator.kt            # Ekran yönlendirmeleri, animasyonlu geçişler ve oturum kontrolü
├── states/
│   └── ScreenState.kt             # Ekran durum tanımları (Screen) ve veri modelleri
├── ui/
│   ├── PrismTheme.kt              # Renk paleti, gradyan fırçaları ve tipografi standartları
│   ├── PrismGridBackground.kt     # Tüm ekranlarda çalışan hareketli kareli grid arka planı
│   ├── LoadingScreen.kt           # Çift halkalı ve prizma ikonlu animasyonlu yükleme ekranı
│   ├── Login.kt                   # Kayıt ve giriş ekranı bileşenleri
│   ├── RegisterCode.kt            # 6 haneli davet/onay kodu doğrulama ekranı
│   ├── Dashboard.kt               # Kişiselleştirilmiş karşılama, canlı duyuru akışı ve Görüldü sayacı
│   └── AdminPanel.kt              # Şifre korumalı yönetici kontrol merkezi
└── MainActivity.kt                # Uygulama ana giriş noktası ve WorkManager zamanlayıcısı
```

---

## 🚀 Kurulum ve Geliştirme Ortamı

Projeyi yerel ortamınızda derlemek için aşağıdaki adımları izleyin:

1. **Depoyu Klonlayın:**
   ```bash
   git clone https://github.com
   cd PrismPortal
   ```

2. **Android SDK Yolunu Tanımlayın:**
   Proje ana dizininde `local.properties` dosyası oluşturun ve SDK dizininizi ekleyin:
   ```properties
   sdk.dir=C:\\Users\\KULLANICI_ADINIZ\\AppData\\Local\\Android\\Sdk
   ```

3. **API Yapılandırmasını Tamamlayın:**
   `PrismBackend.kt` dosyası içerisindeki `SUPABASE_URL` ve `SUPABASE_ANON_KEY` sabitlerini kendi proje anahtarlarınızla güncelleyin.

4. **APK Derlemesini Başlatın:**
   ```bash
   ./gradlew :app:assembleDebug
   ```
   *Derleme tamamlandığında çıktı dosyası `app/build/outputs/apk/debug/app-debug.apk` dizininde oluşturulacaktır.*

---

## 📄 Lisans ve Güvenlik Politikası

Bu yazılım ve tüm kaynak kodları **Prism Crew License (PCSL) v1.0** kapsamında **Prism Crew** bünyesinde geliştirilmiştir. Kaynak kodları yalnızca eğitim ve inceleme amacıyla görüntülenebilir; izinsiz kopyalanamaz veya ticari olarak kullanılamaz. Detaylı şartlar için [LICENSE.md](LICENSE.md) ve güvenlik bildirimleri için [SECURITY.md](SECURITY.md) dosyalarını inceleyebilirsiniz.

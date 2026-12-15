# 📋 Değişiklik Günlüğü (CHANGELOG) — PrismPortal

Bu belge, **Prism Crew** bünyesinde geliştirilen **PrismPortal** uygulamasının tüm sürüm geçmişini, mimari güncellemelerini ve güvenlik iyileştirmelerini kayıt altına alır.

---

## [v1.5.0] — 15 Aralık 2026
### ✨ Yeni Özellikler
- **Profil & Ayarlar Merkezi (`ProfileScreen`):** Kullanıcıların galeriden özel profil fotoğrafı seçebildiği, 140 karaktere kadar biyografi ekleyebildiği ve kullanıcı adını güncelleyebildiği tam kapsamlı profil ekranı eklendi.
- **Dinamik Üst Bar Avatarı:** Dashboard sağ üst köşesinde kullanıcının kendi profil fotoğrafını (veya baş harfini) gösteren neon çerçeveli yuvarlak avatar eklendi.
- **UID Bazlı Kalıcı Admin Yetkilendirmesi:** Yönetici kontrol merkezi erişimi, kullanıcı adı değişikliklerinden etkilenmeyen benzersiz sunucu `UID` kimliğine bağlandı.
- **Açılış Ekranı Marka İmzası:** Yükleme ekranının alt bölümüne `Powered by Prism Crew • v1.5.0` sürüm imzası yerleştirildi.

---

## [v1.4.0] — 15 Aralık 2026
### 🎨 Tasarım & Bildirim Geliştirmeleri
- **Hareketli Kareli Grid Arka Plan (`PrismGridBackground`):** Tüm ekranlarda GPU hızlandırmalı kayan siber ızgara animasyonu ve Profil ekranından açılıp kapatılabilme anahtarı eklendi.
- **Canlı Görüldü & Gönderildi Sistemi:** Duyuru kartlarının altına `✓ Gönderildi` ve kullanıcı bazlı `✓✓ Görüldü • X kişi` canlı okunma sayacı entegre edildi.
- **Ön & Arka Plan Bildirim Servisi (`WorkManager`):** Uygulama açıkken anlık, kapalıyken periyodik arka plan işçisi (`AnnouncementWorker`) ile yeni duyuru bildirimleri eklendi.

---

## [v1.3.0] — 15 Aralık 2026
### 🛡️ Güvenlik & Sistem Entegrasyonu
- **Şifre Korumalı Gizli Admin Paneli (`AdminPanel`):** Sunucu taraflı `bcrypt` şifre doğrulaması ile korunan kayıt kodu yönetimi, tek tıkla kopyalama, uzaktan onaylama ve canlı duyuru yayınlama ekranı eklendi.
- **Resmi Android Sistem Hesabı (`AccountManager` & `SyncAdapter`):** Oturum açan kullanıcıların cihazın **Ayarlar > Hesaplar** altyapısına resmi PrismPortal hesabı olarak tanımlanması sağlandı.
- **Özel Prizma Yükleme Ekranı (`LoadingScreen`):** Çift halkalı ve vektör prizma animasyonlu geçiş ekranı eklendi.

---

## [v1.2.0] — 15 Aralık 2026
### 🔐 Davet Kodu & Limitsiz Kayıt
- **6 Haneli `RegisterCode` Doğrulama Sistemi:** Yönetici onayı olmadan sisteme girişi engelleyen tek kullanımlık 6 haneli davet kodu ekranı eklendi.
- **Limitsiz Bulut Kayıt Altyapısı:** E-posta gönderim kota sınırlarına takılmayan özel Supabase RPC kayıt fonksiyonu entegre edildi.

---

## [v1.0.0] — İlk Sürüm
### 🚀 Temel Altyapı
- Eski **PrismID** altyapısının yerini alan **Jetpack Compose & Material 3** tabanlı PrismPortal çekirdek mimarisi, kalıcı oturum yönetimi ve canlı duyuru akışı yayınlandı.

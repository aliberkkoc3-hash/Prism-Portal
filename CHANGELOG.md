# 📋 Değişiklik Günlüğü (CHANGELOG) — PrismPortal

Bu belge, Prism Crew bünyesinde geliştirilen PrismPortal uygulamasının tüm sürüm geçmişini, mimari güncellemelerini ve güvenlik iyileştirmelerini kayıt altına alır.

---

## [v2.0.2] — 20 Aralık 2026
### 🔐 Güvenlik & Erişim Yönetimi
- 9 Haneli Benzersiz Prism Engine Code (ProfileScreen): Tüm üyelere otomatik tanımlanan, kişisel profil kartında görüntülenebilen ve tek dokunuşla panoya kopyalanabilen özel kimlik kodu eklendi.
- Şifremi Unuttum Sistemi (ForgotPasswordDialog): Giriş ekranına e-posta adresi ve 9 haneli Prism Engine Code doğrulamasıyla anında şifre sıfırlama altyapısı entegre edildi.
- Dashboard Erişimlerim Sekmesi (AccessStatusTab): Ana ekrana Duyurular ve Erişimlerim sekmeleri eklenerek kullanıcıların Prism Crew (has_crew_access), Prism Engine (has_engine_access) ve Prism Net (has_net_access) yetki durumlarını canlı görebilmesi sağlandı.

### ⚡ Otomatik OTA & Altyapı İyileştirmeleri
- 1–4 Gün Mühletli Otomatik OTA Güncelleme (OtaUpdateDialog & AdminOtaTab): Yönetici panelinden yeni sürümler için 1 ila 4 gün zorunlu geçiş süresi belirlenebilmesi ve süresi dolan cihazlarda indirme işleminin kullanıcı onayı beklemeden otomatik başlaması sağlandı.
- Sürüm Uyumluluk & Duyuru Tarih İyileştirmeleri: v2.x sürümleri arası kesintisiz DM uyumluluğu ve duyuru tarih formatı (date_str) kararlılık güncellemeleri yapıldı.

---

## [v2.0.1] — 17 Aralık 2026
### 🛠️ Bakım & Hata Düzeltmesi
- Bug Düzeltmesi (Mini Update): Hata raporlama ve arayüz kararlılığı üzerine küçük iyileştirmeler yapıldı.

---

## [v2.0.0] — 17 Aralık 2026
### 💬 Sosyal Ağ & Prism DM Sistemi
- Gelen Kutusu & Keşfet Sekmeli Prism DM (MessagesScreen): Okunmamış mesaj sayaçlı Gelen Kutusu ve tüm ekip üyelerini arama/takip etme imkânı sunan Keşfet sekmeleri eklendi.
- Siber-Neon Özel Sohbet Odası (ChatRoomView): Gradyan giden mesaj balonları, çift tikli okundu bilgisi (✓✓), hızlı emoji tepki çubuğu ve canlı yazıyor... göstergesi entegre edildi.
- Herkesten Sil & Benden Sil (DeleteMessageDialog): Mesaj balonlarına uzun basılarak gönderilen mesajların hem karşı taraftan hem de kendi ekranından kalıcı olarak silinebilmesi sağlandı.
- Canlı Durum ve Sürüm Uyarı Rozetleri: Üyelerin anlık aktiflik durumu (Çevrimiçi, Boşta, Son görülme Bugün/Dün) ve eski sürümde kalanlar için Güncel Sürümde Değil uyarı kilidi eklendi.
- Etkileşimli Üye Profil Kartları & Takip Sayaçları: Keşfet ve sohbet ekranlarından üye profillerini görüntüleme modalı (MemberProfileDialog) ile profil ekranında canlı Takipçi / Takip Edilen sayaçları eklendi.
- Anlık & Kaydırılabilir DM Bildirimleri (PrismLiveService): Uygulama kapalıyken bile yeni özel mesaj geldiğinde bildirim çubuğuna anında düşen ve kaydırılarak kapatılabilen bildirim altyapısı kuruldu.

### ⚖️ Kurumsal Anayasa & Güncelleme Notları
- 7 Bölüm • 27 Madde Sohbet & Topluluk Kanunları (LawsScreen): JSON tabanlı (prism_laws.json), resmi yaptırımlar tablosu içeren, okuma süresi ve en alta kaydırma kilitli zorunlu anayasa onay ekranı eklendi.
- Yenilikler & Güncelleme Notları (UpdateNotesScreen): Sürüm geçişlerinden ve kanun onayından hemen sonra kullanıcıları karşılayan tanıtım ekranı eklendi.

### 🛡️ Gelişmiş Admin Kontrol Merkezi & Kimlik Senkronizasyonu
- Admin Üye & Yaptırım Yönetimi (AdminUsersTab): Uygulama içinden tüm üyelerin sürüm ve kanun durumlarını görüntüleme, uzaktan kullanıcı adı/biyografi değiştirme ve 24 Saat / 7 Gün / 30 Gün / Süresiz Ban uygulama özellikleri eklendi.
- Canlı Kimlik & Biyografi Değişikliği Bildirimleri: Yönetim tarafından kullanıcı adı veya biyografi güncellendiğinde kullanıcının ekranında anında açılan uyarı diyalogları (UsernameChangedDialog, BioChangedDialog) entegre edildi.

---

## [v1.7.0] — 16 Aralık 2026
### 🏗️ Tam Modüler Mimari & Akıllı OTA Güncelleme
- %100 Modüler UI & Backend Yapısı: Tüm ekranlar (dashboard, admin, auth, loading, messages, profile, register) ve sunucu katmanı (AuthApi, ProfileApi, ContentApi, AdminApi, SocialApi) bağımsız modüllere ayrıldı.
- Uygulama İçi OTA Güncelleme Sistemi (OtaUpdateDialog & OtaUpdateHelper): Yeni sürümleri harici indirmeye gerek kalmadan uygulama içinden indirip kuran akıllı güncelleme penceresi eklendi.
- Global Hata Yakalayıcı (CrashActivity): Beklenmedik çökmelerde teknik dökümü doğrudan Supabase sunucusuna ileten kurtarma ekranı entegre edildi.

---

## [v1.5.0] — 15 Aralık 2026
### ✨ Yeni Özellikler
- Profil & Ayarlar Merkezi (ProfileScreen): Kullanıcıların galeriden özel profil fotoğrafı seçebildiği, 140 karaktere kadar biyografi ekleyebildiği ve kullanıcı adını güncelleyebildiği tam kapsamlı profil ekranı eklendi.
- Dinamik Üst Bar Avatarı: Dashboard sağ üst köşesinde kullanıcının kendi profil fotoğrafını (veya baş harfini) gösteren neon çerçeveli yuvarlak avatar eklendi.
- UID Bazlı Kalıcı Admin Yetkilendirmesi: Yönetici kontrol merkezi erişimi, kullanıcı adı değişikliklerinden etkilenmeyen benzersiz sunucu UID kimliğine bağlandı.

---

## [v1.4.0] — 15 Aralık 2026
### 🎨 Tasarım & Bildirim Geliştirmeleri
- Hareketli Kareli Grid Arka Plan (PrismGridBackground): Tüm ekranlarda GPU hızlandırmalı kayan siber ızgara animasyonu ve Profil ekranından açılıp kapatılabilme anahtarı eklendi.
- Canlı Görüldü & Gönderildi Sistemi: Duyuru kartlarının altına ✓ Gönderildi ve kullanıcı bazlı ✓✓ Görüldü • X kişi canlı okunma sayacı entegre edildi.
- Ön & Arka Plan Canlı Bildirim Servisi (PrismLiveService): Uygulama açıkken veya kapalıyken yeni duyuruları anında yakalayan bildirim servisi kuruldu.

---

## [v1.3.0] — 15 Aralık 2026
### 🛡️ Güvenlik & Sistem Entegrasyonu
- Şifre Korumalı Gizli Admin Paneli (AdminPanel): Sunucu taraflı bcrypt şifre doğrulaması ile korunan kayıt kodu yönetimi, tek tıkla kopyalama, uzaktan onaylama ve canlı duyuru yayınlama ekranı eklendi.
- Resmi Android Sistem Hesabı (AccountManager & SyncAdapter): Oturum açan kullanıcıların cihazın Ayarlar > Hesaplar altyapısına resmi PrismPortal hesabı olarak tanımlanması sağlandı.
- Özel Prizma Yükleme Ekranı (LoadingScreen): Çift halkalı ve vektör prizma animasyonlu geçiş ekranı eklendi.

---

## [v1.2.0] — 15 Aralık 2026
### 🔐 Davet Kodu & Limitsiz Kayıt
- 6 Haneli RegisterCode Doğrulama Sistemi: Yönetici onayı olmadan sisteme girişi engelleyen tek kullanımlık 6 haneli davet kodu ekranı eklendi.
- Limitsiz Bulut Kayıt Altyapısı: E-posta gönderim kota sınırlarına takılmayan özel Supabase RPC kayıt fonksiyonu entegre edildi.

---

## [v1.0.0] — İlk Sürüm
### 🚀 Temel Altyapı
- Eski PrismID altyapısının yerini alan Jetpack Compose & Material 3 tabanlı PrismPortal çekirdek mimarisi, kalıcı oturum yönetimi ve canlı duyuru akışı yayınlandı.

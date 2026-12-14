# 🏢 Yurt Yönetim Sistemi

**Yurt Yönetim Sistemi**, öğrenci yurtlarındaki barınma, oda yerleştirme, öğrenci kayıt ve izin talep süreçlerini dijitalleştirmek amacıyla geliştirilmiş bir masaüstü uygulamasıdır.

---

## ✨ Özellikler

### 👨‍💼 Personel Paneli
* **Öğrenci Yönetimi:** Tüm öğrencileri listeleme, yeni öğrenci kaydı oluşturma, öğrenci satırına çift tıklayarak detay penceresinden bilgileri ve şifreyi güncelleme.
* **Dinamik Arama:** Öğrencileri **Ad/Soyad**, **Öğrenci No** veya **Oda No** kriterlerine göre, odaları ise **Oda No** kriterine göre anlık filtreleme.
* **Oda ve Yerleştirme Yönetimi:** Yeni oda ekleme, oda doluluk/kapasite takibi yapma, öğrencileri odalara yerleştirme veya oda değişikliği yapma.
* **İzin Yönetimi ve Raporlama:** Bekleyen ve geçmiş izin taleplerini görüntüleme, talepleri açıklama ekleyerek onaylama veya reddetme, öğrencinin izin geçmişini inceleme ve seçilen tarih aralığında izinli olan öğrencileri listeleme.

### 🎓 Öğrenci Paneli
* **Profil Yönetimi:** Kişisel bilgileri ve kullanıcı adını görüntüleme, iletişim bilgilerini güncelleme.
* **Oda Bilgisi:** Aktif olarak kalınan yurt, blok, oda numarası, kapasite ve oda arkadaşlarını görüntüleme.
* **İzin Talepleri:** Tarih doğrulamalı yeni izin talebi oluşturma ve mevcut taleplerin durumunu takip etme.
* **Bildirimler:** Oda atamaları ve izin sonuçları hakkında otomatik oluşturulan bildirimleri görüntüleme.

---

## 🛠️ Kullanılan Teknolojiler ve Mimari

| Kategori | Teknoloji / Yapı |
| :--- | :--- |
| **Programlama Dili** | Java (JDK 21) |
| **Arayüz (UI)** | JavaFX |
| **Veritabanı** | Microsoft SQL Server (Express) & JDBC |
| **Proje Yönetimi** | Apache Maven (`pom.xml`) |
| **Güvenlik** | SHA-256 Şifre Özetleme & `PreparedStatement` |

---

## 🚀 Kurulum ve Çalıştırma Adımları

### Ön Gereksinimler
* **JDK 21** veya üzeri
* **Apache Maven** (IntelliJ IDEA yerleşik Maven ile çalışır)
* **Microsoft SQL Server Express** ve **SQL Server Management Studio (SSMS)**

### 1. Projeyi Klonlayın
```bash
git clone [https://github.com/CandanOlanUgur/yurt-yonetim-sistemi.git](https://github.com/CandanOlanUgur/yurt-yonetim-sistemi.git)
cd yurt-yonetim-sistemi
```

### 2. Veritabanını Oluşturun
1. **SSMS**'i açın ve yerel SQL Server sunucunuza bağlanın.
2. Proje içerisindeki `database/yurt_yonetim_db.sql` dosyasını SSMS ile açın.
3. **Execute (F5)** butonuna basarak veritabanını, tabloları ve örnek verileri oluşturun.

### 3. SQL Server Bağlantı ve Port Ayarlarını Yapın
1. **Kimlik Doğrulama (Mixed Mode):** SSMS'te sunucuya sağ tıklayın → **Properties** → **Security** sekmesinden **SQL Server and Windows Authentication mode** seçeneğini aktif edin. Ardından **Security → Logins → `sa`** hesabına şifre tanımlayıp **Status** sekmesinden **Enabled** yapın.
2. **TCP/IP ve Port 1433:** **SQL Server Configuration Manager**'ı açın → **SQL Server Network Configuration** → **Protocols for SQLEXPRESS** altında **TCP/IP** protokolünü **Enabled** yapın. TCP/IP özelliklerinden **IP Addresses** sekmesinin en altındaki **IPAll → TCP Port** alanına `1433` yazın.
3. **Servisi Yeniden Başlatın:** **SQL Server Services** altından **SQL Server (SQLEXPRESS)** servisini yeniden başlatın (Restart).

### 4. Veritabanı Bilgilerini Güncelleyin
`src/main/java/org/yurt_yonetim/connections/DatabaseConnection.java` dosyasını açın ve bağlantı bilgilerini kendi yerel SQL Server ayarlarınıza göre düzenleyin:

```java
private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=yurt_yonetim_db;encrypt=true;trustServerCertificate=true;";
private static final String USER = "sa";
private static final String PASSWORD = "SIFRENIZ";
```

### 5. Uygulamayı Çalıştırın
1. Projeyi **IntelliJ IDEA** ile açın ve Maven bağımlılıklarının (`pom.xml`) yüklenmesini bekleyin.
2. `src/main/java/org/yurt_yonetim/Main.java` dosyasını açıp **Run** butonuna tıklayın (veya terminalden `mvn javafx:run` komutunu çalıştırın).

---

## 👥 Ekip Üyeleri

| İsim | GitHub Profili |
| :--- | :--- |
| **Uğur Can Ölmez** | [@CandanOlanUgur](https://github.com/CandanOlanUgur) |
| **Emre Çelik** | [@EmreCelik22](https://github.com/EmreCelik22) |
| **Hamza Kahraman** | [@hamzakahramn](https://github.com/hamzakahramn) |

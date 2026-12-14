
# 🏢 Yurt Yönetim Sistemi (PRJ-2)

## 1. Projenin Adı, Amacı ve Kapsamı

**Yurt Yönetim Sistemi**, öğrenci yurtlarındaki barınma, oda yerleştirme, öğrenci kayıt ve izin talep süreçlerini dijitalleştirmek amacıyla geliştirilmiş bir masaüstü uygulamasıdır.

Proje kapsamında öğrencilerin profil, oda ve izin süreçlerini kendi panelleri üzerinden takip edebilmesi; yurt personelinin ise öğrenci kayıtlarını, oda kapasitelerini, yerleştirmeleri ve izin onay/red işlemlerini iş kurallarına uygun ve kalıcı bir ilişkisel veritabanı üzerinde yönetebilmesi hedeflenmektedir.

### Temel Kapsam
* **Kalıcı Veri Saklama:** Tüm kayıtlar Microsoft SQL Server üzerinde ilişkisel tablolarla tutulur ve uygulama yeniden başlatıldığında korunur.
* **İş Kuralları:** Oda kapasitesi dolduğunda yeni yerleştirme engellenir, bir öğrencinin aynı anda birden fazla aktif odada bulunması önlenir ve izin taleplerinde başlangıç tarihinin bitiş tarihinden sonra olması engellenir.
* **Çoklu Tasarım Deseni ve OOP Mimarisi:** Projede 2 Abstract Class (`Kullanici`, `Bildirim`) ve 6 farklı tasarım deseni (`Singleton`, `Factory`, `State`, `Observer`, `Strategy`, `Facade`) aktif olarak uygulanmıştır.

---

## 2. Kullanıcı Rolleri ve Rol Tabanlı Yetkiler

Sistemde **Öğrenci** ve **Yurt Personeli** olmak üzere iki temel rol bulunur. Kullanıcılar yalnızca kendi rollerine tanımlı ekranlara ve verilere erişebilir:

### 🎓 Öğrenci Yetkileri (`OgrenciPaneli`)
* **Giriş ve Profil Yönetimi:** Kullanıcı adı, e-posta veya öğrenci numarası ile giriş yapma; kişisel bilgileri görüntüleme ve iletişim/adres bilgilerini güncelleme.
* **Oda Bilgisi:** Aktif olarak kalınan yurt, blok, oda numarası, kapasite ve yalnızca kendi odasındaki oda arkadaşlarının temel bilgilerini görüntüleme.
* **İzin Talepleri:** Tarih doğrulamalı yeni izin talebi oluşturma, bekleyen/onaylanan/reddedilen talepleri ve varsa personel açıklamasını takip etme.
* **Bildirimler:** Oda atamaları ve izin sonuçları hakkında sistem tarafından otomatik oluşturulan bildirimleri görüntüleme.

### 👨‍💼 Yurt Personeli Yetkileri (`PersonelPaneli`)
* **Öğrenci Yönetimi:** Tüm öğrencileri listeleme, yeni öğrenci kaydı oluşturma, öğrenci satırına çift tıklayarak detay penceresinden bilgileri ve şifreyi güncelleme.
* **Dinamik Arama:** Öğrencileri **Ad/Soyad**, **Öğrenci No** veya **Oda No** kriterlerine göre; odaları ise **Oda No** kriterine göre anlık filtreleme.
* **Oda ve Yerleştirme Yönetimi:** Yeni oda ekleme, oda doluluk/kapasite takibi yapma, öğrencileri odalara yerleştirme veya oda değişikliği yapma.
* **İzin Yönetimi ve Raporlama:** Bekleyen ve geçmiş izin taleplerini görüntüleme, talepleri açıklama ekleyerek onaylama veya reddetme, öğrencinin izin geçmişini inceleme ve seçilen tarih aralığında izinli olan öğrencileri listeleme.

---

## 3. Diyagramlar

### Use-Case Diyagramı
Öğrenci ve Yurt Personeli rollerinin sistem üzerinde gerçekleştirebildiği tüm işlevleri ve rol sınırlarını gösterir.
<img width="3415" height="8191" alt="UseCaseDiagram" src="https://github.com/user-attachments/assets/3f03433c-f058-4703-b22b-cd7458d103f4" />

[docs/UseCaseDiagram.jpg]

### ER Diyagramı (Veritabanı Modeli)
`KULLANICILAR`, `OGRENCILER`, `PERSONELLER`, `YURTLAR`, `ODALAR`, `ODA_YERLESIMLERI`, `IZIN_TALEPLERI` ve `BILDIRIMLER` tablolarını, birincil/yabancı anahtarları (PK/FK) ve aralarındaki bire-bir / bire-çok ilişkileri tanımlar.

<img width="5571" height="6257" alt="ERDiagram" src="https://github.com/user-attachments/assets/d41be70d-6281-4bdd-b814-013758ba007f" />

[docs/ERDiagram.jpg]

### Class Diyagramı
Projede kullanılan 2 Abstract Class (`Kullanici`, `Bildirim`), bunlardan türeyen somut sınıflar (`Ogrenci`, `YurtPersoneli`, `IzinSonucBildirimi`, `OdaAtamaBildirimi`) ile tasarım desenlerinin sınıf yapısını ve ilişkilerini gösterir.

<img width="4109" height="8192" alt="ClassDiagram" src="https://github.com/user-attachments/assets/92b31d0c-53b4-4bcd-8f58-b13ae74c7a8d" />

[docs/ClassDiagram.jpg]

### Sequence Diyagramı (İzin Onay ve Bildirim Akışı)
Yurt personelinin bir izin talebini onaylama/reddetme işlemi sırasında `PersonelPaneli`, `YurtYonetimFacade`, `IzinTalebi`, `IzinDurumuState`, veritabanı ve `YurtOlayYoneticisi` (Observer) arasındaki nesne etkileşimini adım adım gösterir.

<img width="8192" height="3231" alt="SequenceDiagram" src="https://github.com/user-attachments/assets/4ebacb9f-ef90-4317-bee8-e61559a6a630" />
[docs/SequenceDiagram.jpg]

---

## 4. Uygulama Mimarisi ve Kullanılan Teknolojiler

Uygulama, arayüz (`ui`), iş mantığı/servis (`services`), veri modelleri ve desenler (`models`, `state`) ile veritabanı bağlantısı (`connections`) katmanlarına ayrılmış modüler bir yapıya sahiptir.

| Kategori | Teknoloji / Yapı |
| :--- | :--- |
| **Programlama Dili** | Java (JDK 21) |
| **Arayüz (UI)** | JavaFX |
| **Veritabanı** | Microsoft SQL Server (Express) & JDBC (`mssql-jdbc`) |
| **Proje Yönetimi** | Apache Maven (`pom.xml`) |
| **Güvenlik** | SHA-256 Şifre Özetleme & `PreparedStatement` |

### Abstract Class Yapısı
* **`Kullanici` (`org.yurt_yonetim.models.individuals`):** `Ogrenci` ve `YurtPersoneli` sınıflarının ortak kimlik ve iletişim alanlarını (`id`, `kullaniciAdi`, `ad`, `soyad`, `email`, `telefon`, `rol`) ve ortak `getTamAd()` / `getRol()` davranışlarını tanımlar.
* **`Bildirim` (`org.yurt_yonetim.models.notification`):** `IzinSonucBildirimi` ve `OdaAtamaBildirimi` sınıflarının ortak özelliklerini (`kullaniciId`, `baslik`, `mesaj`) ve alt sınıflarca özelleştirilen `getBaslik()` / `getMesaj()` yapısını tanımlar.

---

## 5. Kullanılan Tasarım Desenleri, Amaçları ve Projedeki Uygulama Noktaları

| Tasarım Deseni | Projedeki Sınıflar | Projede Ne İşe Yarıyor? |
| :--- | :--- | :--- |
| **1. Singleton** | `DatabaseConnection` | Uygulama genelinde tek bir veritabanı bağlantısı örneği oluşturur. |
| **2. Factory** | `KullaniciFactory` | Giriş yapan veya listelenen kullanıcının rolüne göre `Ogrenci` veya `YurtPersoneli` nesnesi üretir. |
| **3. State** | `IzinDurumuState`, `BeklemedeState`, `OnaylandiState`, `ReddedildiState` | İzin taleplerinin durum geçişlerini (`onayla`, `reddet`) ve geçersiz işlem kurallarını yönetir. |
| **4. Observer** | `YurtOlayYoneticisi`, `YurtObserver`, `BildirimKayitObserver`, `EkranYenilemeObserver` | Oda atama veya izin kararı gibi olaylarda hem veritabanına bildirim kaydeder hem de arayüz tablolarını otomatik yeniler. |
| **5. Strategy** | `AramaStratejisi`, `OdaNoAramaStratejisi`, `OgrenciAdSoyadAramaStratejisi`, `OgrenciNoAramaStratejisi`, `OgrenciOdaNoAramaStratejisi` | Çalışma anında arama kriterini (Ad/Soyad, Öğrenci No, Oda No) dinamik olarak değiştirmeyi sağlar. |
| **6. Facade** | `YurtYonetimFacade` | Veritabanı, State, Factory ve Observer işlemlerini tek bir sade arayüz arkasında toplayarak UI (`PersonelPaneli`, `OgrenciPaneli`) katmanını karmaşıklıktan soyutlar. |

---

## 6. Kurulum, Yapılandırma ve Çalıştırma Yönergeleri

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
3. **Servisi Yeniden Başlatın:** **SQL Server Services** altından **SQL Server (SQLEXPRESS)** servisini yeniden başlatın (*Restart*).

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

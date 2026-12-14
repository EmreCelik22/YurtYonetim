-- =========================================================================
-- PRJ-2: YURT YÖNETİM SİSTEMİ - SQL SERVER (SSMS / T-SQL) ŞEMASI
-- =========================================================================

IF DB_ID('yurt_yonetim_db') IS NOT NULL
BEGIN
    ALTER DATABASE yurt_yonetim_db SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE yurt_yonetim_db;
E

CREATE DATABASE yurt_yonetim_db;
GO

USE yurt_yonetim_db;
GO

-- 1. YURTLAR TABLOSU
CREATE TABLE yurtlar (
    yurt_id INT IDENTITY(1,1) PRIMARY KEY,
    yurt_adi NVARCHAR(120) NOT NULL,
    adres NVARCHAR(255) NOT NULL,
    blok_bilgisi NVARCHAR(50) NULL
);

-- 2. ODALAR TABLOSU
CREATE TABLE odalar (
    oda_id INT IDENTITY(1,1) PRIMARY KEY,
    yurt_id INT NOT NULL,
    oda_no NVARCHAR(20) NOT NULL,
    kapasite INT NOT NULL,
    ozellikler NVARCHAR(MAX) NULL,
    CONSTRAINT fk_odalar_yurt FOREIGN KEY (yurt_id)
        REFERENCES yurtlar(yurt_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_yurt_oda_no UNIQUE (yurt_id, oda_no),
    CONSTRAINT chk_oda_kapasite CHECK (kapasite > 0)
);

-- 3. KULLANICILAR TABLOSU
CREATE TABLE kullanicilar (
    kullanici_id INT IDENTITY(1,1) PRIMARY KEY,
    kullanici_adi NVARCHAR(50) NOT NULL UNIQUE,
    email NVARCHAR(100) NOT NULL UNIQUE,
    sifre_hash NVARCHAR(255) NOT NULL,
    ad NVARCHAR(60) NOT NULL,
    soyad NVARCHAR(60) NOT NULL,
    telefon NVARCHAR(20) NULL,
    rol NVARCHAR(20) NOT NULL CHECK (rol IN ('OGRENCI', 'PERSONEL')),
    olusturma_tarihi DATETIME2 NOT NULL DEFAULT GETDATE()
);

-- 4. OGRENCILER TABLOSU
CREATE TABLE ogrenciler (
    ogrenci_id INT PRIMARY KEY,
    ogrenci_no NVARCHAR(30) NOT NULL UNIQUE,
    adres NVARCHAR(MAX) NULL,
    bolum NVARCHAR(100) NULL,
    CONSTRAINT fk_ogrenciler_kullanici FOREIGN KEY (ogrenci_id)
        REFERENCES kullanicilar(kullanici_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- 5. PERSONELLER TABLOSU
CREATE TABLE personeller (
    personel_id INT PRIMARY KEY,
    sicil_no NVARCHAR(30) NOT NULL UNIQUE,
    unvan NVARCHAR(80) NULL,
    CONSTRAINT fk_personeller_kullanici FOREIGN KEY (personel_id)
        REFERENCES kullanicilar(kullanici_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- 6. ODA YERLESIMLERI TABLOSU
CREATE TABLE oda_yerlesimleri (
    yerlesim_id INT IDENTITY(1,1) PRIMARY KEY,
    ogrenci_id INT NOT NULL,
    oda_id INT NOT NULL,
    baslangic_tarihi DATE NOT NULL,
    bitis_tarihi DATE NULL,
    aktif_mi BIT NOT NULL DEFAULT 1,
    CONSTRAINT fk_yerlesim_ogrenci FOREIGN KEY (ogrenci_id)
        REFERENCES ogrenciler(ogrenci_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_yerlesim_oda FOREIGN KEY (oda_id)
        REFERENCES odalar(oda_id) ON DELETE NO ACTION ON UPDATE CASCADE,
    CONSTRAINT chk_yerlesim_tarih CHECK (bitis_tarihi IS NULL OR bitis_tarihi >= baslangic_tarihi)
);

-- 7. IZIN TALEPLERI TABLOSU
CREATE TABLE izin_talepleri (
    talep_id INT IDENTITY(1,1) PRIMARY KEY,
    ogrenci_id INT NOT NULL,
    personel_id INT NULL,
    baslangic_tarihi DATE NOT NULL,
    bitis_tarihi DATE NOT NULL,
    izin_nedeni NVARCHAR(MAX) NOT NULL,
    durum NVARCHAR(20) NOT NULL DEFAULT 'BEKLEMEDE' CHECK (durum IN ('BEKLEMEDE', 'ONAYLANDI', 'REDDEDILDI')),
    personel_aciklamasi NVARCHAR(MAX) NULL,
    olusturma_tarihi DATETIME2 NOT NULL DEFAULT GETDATE(),
    karar_tarihi DATETIME2 NULL,
    CONSTRAINT fk_izin_ogrenci FOREIGN KEY (ogrenci_id)
        REFERENCES ogrenciler(ogrenci_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_izin_personel FOREIGN KEY (personel_id)
        REFERENCES personeller(personel_id) ON DELETE NO ACTION ON UPDATE NO ACTION,
    CONSTRAINT chk_izin_tarih CHECK (bitis_tarihi >= baslangic_tarihi)
);

-- 8. BILDIRIMLER TABLOSU
CREATE TABLE bildirimler (
    bildirim_id INT IDENTITY(1,1) PRIMARY KEY,
    kullanici_id INT NOT NULL,
    baslik NVARCHAR(120) NOT NULL,
    mesaj NVARCHAR(MAX) NOT NULL,
    bildirim_tipi NVARCHAR(40) NOT NULL,
    okundu_mu BIT NOT NULL DEFAULT 0,
    olusturma_tarihi DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT fk_bildirim_kullanici FOREIGN KEY (kullanici_id)
        REFERENCES kullanicilar(kullanici_id) ON DELETE CASCADE ON UPDATE CASCADE
);
GO

-- PERFORMANS INDEKSLERI
CREATE INDEX idx_yerlesim_aktif ON oda_yerlesimleri(ogrenci_id, aktif_mi);
CREATE INDEX idx_yerlesim_oda_aktif ON oda_yerlesimleri(oda_id, aktif_mi);
CREATE INDEX idx_izin_durum ON izin_talepleri(durum);
CREATE INDEX idx_izin_tarih ON izin_talepleri(baslangic_tarihi, bitis_tarihi);
GO

-- =========================================================================
-- ÖRNEK TEST VERİLERİ (Şifre: "123456" SHA-256 hash)
-- =========================================================================

INSERT INTO yurtlar (yurt_adi, adres, blok_bilgisi) VALUES
(N'Kırklareli Merkez Öğrenci Yurdu', N'Kayalı Kampüsü Yanı, Kırklareli', N'A Blok');

INSERT INTO odalar (yurt_id, oda_no, kapasite, ozellikler) VALUES
(1, N'101', 2, N'Balkonlu, Çalışma Masalı, Wi-Fi'),
(1, N'102', 3, N'Mini Buzdolabı, Çift Banyo'),
(1, N'201', 4, N'Standart 4 Kişilik Oda');

INSERT INTO kullanicilar (kullanici_adi, email, sifre_hash, ad, soyad, telefon, rol) VALUES
(N'personel1', N'personel@yurt.edu.tr', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Ahmet', N'Yılmaz', N'05321112233', N'PERSONEL'),
(N'ogr1', N'ahmet.demir@ogr.klu.edu.tr', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Emre', N'Demir', N'05441112233', N'OGRENCI'),
(N'ogr2', N'mehmet.kaya@ogr.klu.edu.tr', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Mehmet', N'Kaya', N'05452223344', N'OGRENCI'),
(N'ogr3', N'ayse.celik@ogr.klu.edu.tr', N'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Ayşe', N'Çelik', N'05463334455', N'OGRENCI');

INSERT INTO personeller (personel_id, sicil_no, unvan) VALUES
(1, N'PRS-1001', N'Yurt Yönetim Memuru');

INSERT INTO ogrenciler (ogrenci_id, ogrenci_no, adres, bolum) VALUES
(2, N'202401001', N'İstanbul / Kadıköy', N'Yazılım Mühendisliği'),
(3, N'202401002', N'Bursa / Nilüfer', N'Yazılım Mühendisliği'),
(4, N'202401003', N'İzmir / Bornova', N'Bilgisayar Mühendisliği');

INSERT INTO oda_yerlesimleri (ogrenci_id, oda_id, baslangic_tarihi, aktif_mi) VALUES
(2, 1, '2026-09-15', 1),
(3, 1, '2026-09-15', 1),
(4, 2, '2026-09-16', 1);

INSERT INTO izin_talepleri (ogrenci_id, personel_id, baslangic_tarihi, bitis_tarihi, izin_nedeni, durum, personel_aciklamasi, karar_tarihi) VALUES
(2, NULL, '2026-12-18', '2026-12-21', N'Aile ziyareti için İstanbul''a gideceğim.', N'BEKLEMEDE', NULL, NULL),
(3, 1, '2026-11-10', '2026-11-12', N'Sağlık kontrolü.', N'ONAYLANDI', N'İzin talebiniz uygun görülmüştür.', '2026-11-09 14:30:00');
GO
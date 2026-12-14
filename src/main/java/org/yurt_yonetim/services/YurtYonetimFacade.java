package org.yurt_yonetim.services;

import org.yurt_yonetim.connections.DatabaseConnection;
import org.yurt_yonetim.models.*;
import org.yurt_yonetim.models.individuals.Kullanici;
import org.yurt_yonetim.models.individuals.Ogrenci;
import org.yurt_yonetim.models.individuals.YurtPersoneli;
import org.yurt_yonetim.models.notification.OdaAtamaBildirimi;
import org.yurt_yonetim.models.observer.BildirimKayitObserver;
import org.yurt_yonetim.models.search.AramaStratejisi;
import org.yurt_yonetim.state.BeklemedeState;
import org.yurt_yonetim.state.IzinDurumuState;
import org.yurt_yonetim.state.OnaylandiState;
import org.yurt_yonetim.state.ReddedildiState;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class YurtYonetimFacade {
    private final DatabaseConnection db;
    private final YurtOlayYoneticisi olayYoneticisi;
    private Kullanici aktifKullanici;

    //constructor
    public YurtYonetimFacade() throws SQLException {
        this.db = DatabaseConnection.getInstance();
        this.olayYoneticisi = new YurtOlayYoneticisi();
        this.olayYoneticisi.aboneEkle(new BildirimKayitObserver());
    }

    public Kullanici girisYap(String kimlik, String sifre) throws SQLException {
        if (kimlik == null || kimlik.isBlank() || sifre == null || sifre.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı bilgisi ve şifre boş bırakılamaz.");
        }

        String sifreHash = sha256(sifre);

        // """ -> Java'nın çok satırlı metin özelliği. SELECT -> kullanicilar tablosunu seç, email veya ogrenci veya kullanici adı tutup şifresi eşleşeni getir
        String sql = """ 
                SELECT k.*, o.ogrenci_no, o.adres, o.bolum, p.sicil_no, p.unvan
                FROM kullanicilar k
                LEFT JOIN ogrenciler o ON k.kullanici_id = o.ogrenci_id
                LEFT JOIN personeller p ON k.kullanici_id = p.personel_id
                WHERE (k.kullanici_adi = ? OR k.email = ? OR o.ogrenci_no = ?)
                  AND k.sifre_hash = ?
                """;

        Connection conn = db.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kimlik.trim());
            ps.setString(2, kimlik.trim());
            ps.setString(3, kimlik.trim());
            ps.setString(4, sifreHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String rol = rs.getString("rol");
                    this.aktifKullanici = KullaniciFactory.kullaniciOlustur(rol, rs);
                    return this.aktifKullanici;
                }
            }
        }

        return null; // geçersiz kimlik veya şifre
    }

    /**
     * Ogrenciyi odaya yerlestirir veya oda degisikligi yapar.
     * Oda kapasitesi ve aktif yerlesim is kurallarini transaction icinde uygular.
     */

    public void ogrenciyiOdayaYerlestir(int ogrenciId, int odaId) throws SQLException {
        personelYetkisiKontrolEt();
        Connection conn = db.getConnection();
        boolean eskiAutoCommit = conn.getAutoCommit();

        try {
            //Öğrenciyi odaya yerleştirirken birden fazla veritabanı işlemi (eski oda kaydını kapatma, yeni odaya ekleme vb.) art arda yapılır.
            conn.setAutoCommit(false); //denilerek bu işlemler tek bir paket (transaction) haline getirilir.

            // 1. Oda bilgisi ve kapasite kontrolu
            String odaSql = "SELECT oda_no, kapasite FROM odalar WHERE oda_id = ?";
            String odaNo;
            int kapasite;
            try (PreparedStatement ps = conn.prepareStatement(odaSql)) {
                ps.setInt(1, odaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Seçilen oda bulunamadı.");
                    }
                    odaNo = rs.getString("oda_no");
                    kapasite = rs.getInt("kapasite");
                }
            }

            // 2. Ogrencinin zaten ayni odada aktif olup olmadigini kontrol et
            String ayniOdaSql = "SELECT COUNT(*) FROM oda_yerlesimleri WHERE ogrenci_id = ? AND oda_id = ? AND aktif_mi = 1";
            try (PreparedStatement ps = conn.prepareStatement(ayniOdaSql)) {
                ps.setInt(1, ogrenciId);
                ps.setInt(2, odaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Öğrenci zaten bu odada aktif olarak kalmaktadır.");
                    }
                }
            }

            // 3. Odadaki mevcut aktif ogrenci sayisi kapasiteye ulasti mi?
            String dolulukSql = "SELECT COUNT(*) FROM oda_yerlesimleri WHERE oda_id = ? AND aktif_mi = 1";
            try (PreparedStatement ps = conn.prepareStatement(dolulukSql)) {
                ps.setInt(1, odaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= kapasite) {
                        throw new IllegalStateException("Oda kapasitesi dolu! Yeni öğrenci yerleştirilemez.");
                    }
                }
            }

            // 4. Ogrencinin baska bir odada aktif yerlesimi varsa kapat (ayni anda 2 oda kurali)
            String eskiKapatSql = """
                    UPDATE oda_yerlesimleri
                    SET aktif_mi = 0, bitis_tarihi = CAST(GETDATE() AS DATE)
                    WHERE ogrenci_id = ? AND aktif_mi = 1
                    """;
            try (PreparedStatement ps = conn.prepareStatement(eskiKapatSql)) {
                ps.setInt(1, ogrenciId);
                ps.executeUpdate();
            }

            // 5. Yeni aktif yerlesimi olustur
            String ekleSql = """
                    INSERT INTO oda_yerlesimleri (ogrenci_id, oda_id, baslangic_tarihi, aktif_mi)
                    VALUES (?, ?, CAST(GETDATE() AS DATE), 1)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(ekleSql)) {
                ps.setInt(1, ogrenciId);
                ps.setInt(2, odaId);
                ps.executeUpdate();
            }

            conn.commit(); //commit() ile topluca kaydedilir

            // 6. Observer desenini tetikle (bildirim kaydi + ekran yenileme)
            olayYoneticisi.bildir("ODA_ATANDI", new OdaAtamaBildirimi(ogrenciId, odaNo));
        } catch (SQLException | RuntimeException e) {
            conn.rollback(); //ortada bir hata çıkarsa rollback() ile tümü geri alınır.
            throw e;
        } finally {
            conn.setAutoCommit(eskiAutoCommit);
        }
    }

    /**
     * Bekleyen izin talebini State deseni uzerinden onaylar veya reddeder,
     * veritabanini gunceller ve Observer uzerinden bildirim gonderir.
     */
    public void izinTalebiKararVer(int talepId, boolean onay, String aciklama) throws SQLException {
        YurtPersoneli personel = personelYetkisiKontrolEt();
        Connection conn = db.getConnection();

        // 1. Izin talebini veritabanindan oku
        IzinTalebi talep = izinTalebiGetir(talepId, conn);
        if (talep == null) {
            throw new IllegalArgumentException("İzin talebi bulunamadı (ID: " + talepId + ").");
        }

        // 2. State deseni ile durum gecisini uygula (gecersiz geciste IllegalStateException firlatir)
        if (onay) {
            talep.onayla(personel, aciklama);
        } else {
            talep.reddet(personel,aciklama);
        }

        // 3. Yeni durumu veritabanina kaydet
        String updateSql = """
                UPDATE izin_talepleri
                SET durum = ?, personel_id = ?, personel_aciklamasi = ?, karar_tarihi = GETDATE()
                WHERE talep_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, talep.getDurumAdi());
            ps.setInt(2, personel.getId());
            ps.setString(3, talep.getPersonelAciklamasi());
            ps.setInt(4, talepId);
            ps.executeUpdate();
        }

        // 4. Observer desenini tetikle
        // 4. Observer desenini tetikle
        String olayTipi = onay ? "IZIN_ONAYLANDI" : "IZIN_REDDEDILDI";
        olayYoneticisi.bildir(olayTipi, talep);
    }

    /**
     * Strategy deseni ile liste uzerinde dinamik arama yapar.
     */
    public <T> List<T> ara(List<T> liste, String kriter, AramaStratejisi<T> strateji) {
        if (strateji == null) {
            throw new IllegalArgumentException("Arama stratejisi belirtilmelidir.");
        }
        return strateji.ara(liste, kriter);
    }

    public YurtOlayYoneticisi getOlayYoneticisi() {
        return olayYoneticisi;
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    public void cikisYap() {
        this.aktifKullanici = null;
    }

    private YurtPersoneli personelYetkisiKontrolEt() {
        if (!(aktifKullanici instanceof YurtPersoneli personel)) {
            throw new SecurityException("Bu işlem yalnızca yurt personeli tarafından yapılabilir.");
        }
        return personel;
    }

    private IzinTalebi izinTalebiGetir(int talepId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM izin_talepleri WHERE talep_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, talepId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LocalDate baslangic = rs.getDate("baslangic_tarihi").toLocalDate();
                    LocalDate bitis = rs.getDate("bitis_tarihi").toLocalDate();
                    IzinDurumuState state = durumNesnesiOlustur(rs.getString("durum"));
                    return new IzinTalebi(
                            rs.getInt("talep_id"),
                            rs.getInt("ogrenci_id"),
                            baslangic,
                            bitis,
                            rs.getString("izin_nedeni"),
                            rs.getString("personel_aciklamasi"),
                            state
                    );
                }
            }
        }
        return null;
    }

    private IzinDurumuState durumNesnesiOlustur(String durumStr) {
        return switch (durumStr.toUpperCase()) {
            case "ONAYLANDI" -> new OnaylandiState();
            case"REDDEDILDI" -> new ReddedildiState();
            default -> new BeklemedeState();
        };
    }

    /*Bu kod bloğu, gelen düz metni (örneğin kullanıcının şifresini) SHA-256 algoritmasıyla
     tek yönlü, 64 karakterlik bir özete (hash) dönüştürür. Veritabanında
     şifrelerin açık metin yerine bu şifrelenmiş haliyle saklanmasını ve karşılaştırılmasını sağlar. */
    public static String sha256(String metin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(metin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algoritması bulunamadı.", e);
        }
    }

    public void personelOgrenciGuncelle(int ogrenciId, String kullaniciAdi, String ad, String soyad, String ogrenciNo,
                                        String bolum, String email, String telefon, String adres,
                                        String yeniSifre) throws SQLException {
        personelYetkisiKontrolEt();
        Connection conn = db.getConnection();
        boolean eskiAutoCommit = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            boolean sifreDegisecek = yeniSifre != null && !yeniSifre.isBlank();
            String kSql = sifreDegisecek
                    ? "UPDATE kullanicilar SET kullanici_adi = ?, ad = ?, soyad = ?, email = ?, telefon = ?, sifre_hash = ? WHERE kullanici_id = ?"
                    : "UPDATE kullanicilar SET kullanici_adi = ?, ad = ?, soyad = ?, email = ?, telefon = ? WHERE kullanici_id = ?";

            try (PreparedStatement ps1 = conn.prepareStatement(kSql)) {
                ps1.setString(1, kullaniciAdi.trim());
                ps1.setString(2, ad.trim());
                ps1.setString(3, soyad.trim());
                ps1.setString(4, email.trim());
                ps1.setString(5, telefon.trim());
                if (sifreDegisecek) {
                    ps1.setString(6, sha256(yeniSifre));
                    ps1.setInt(7, ogrenciId);
                } else {
                    ps1.setInt(6, ogrenciId);
                }
                ps1.executeUpdate();
            }

            String oSql = "UPDATE ogrenciler SET ogrenci_no = ?, bolum = ?, adres = ? WHERE ogrenci_id = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(oSql)) {
                ps2.setString(1, ogrenciNo.trim());
                ps2.setString(2, bolum.trim());
                ps2.setString(3, adres != null ? adres.trim() : "");
                ps2.setInt(4, ogrenciId);
                ps2.executeUpdate();
            }

            conn.commit();
            olayYoneticisi.bildir("OGRENCI_GUNCELLENDI", ogrenciId);
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(eskiAutoCommit);
        }
    }

    public void ogrenciProfilGuncelle(int ogrenciId, String telefon, String email, String adres) throws SQLException {
        Connection conn = db.getConnection();
        try (PreparedStatement ps1 = conn.prepareStatement("UPDATE kullanicilar SET telefon = ?, email = ? WHERE kullanici_id = ?")) {
            ps1.setString(1, telefon);
            ps1.setString(2, email);
            ps1.setInt(3, ogrenciId);
            ps1.executeUpdate();
        }
        try (PreparedStatement ps2 = conn.prepareStatement("UPDATE ogrenciler SET adres = ? WHERE ogrenci_id = ?")) {
            ps2.setString(1, adres);
            ps2.setInt(2, ogrenciId);
            ps2.executeUpdate();
        }
        if (aktifKullanici instanceof Ogrenci ogr && ogr.getId() == ogrenciId) {
            ogr.setTelefon(telefon);
            ogr.setEmail(email);
            ogr.setAdres(adres);
        }
    }

    public String ogrenciOdaBilgisiGetir(int ogrenciId) throws SQLException {
        String sql = """
                SELECT y.yurt_adi, y.blok_bilgisi, o.oda_no, o.kapasite, o.ozellikler
                FROM oda_yerlesimleri oy
                JOIN odalar o ON oy.oda_id = o.oda_id
                JOIN yurtlar y ON o.yurt_id = y.yurt_id
                WHERE oy.ogrenci_id = ? AND oy.aktif_mi = 1
                """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ogrenciId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return String.format("%s (%s) | Oda: %s | Kapasite: %d | Özellikler: %s",
                            rs.getString("yurt_adi"), rs.getString("blok_bilgisi"),
                            rs.getString("oda_no"), rs.getInt("kapasite"), rs.getString("ozellikler"));
                }
            }
        }
        return "Henüz aktif bir oda yerleşiminiz bulunmamaktadır.";
    }

    public List<String> odaArkadaslariGetir(int ogrenciId) throws SQLException {
        List<String> arkadaslar = new ArrayList<>();
        String sql = """
                SELECT k.ad, k.soyad, ogr.bolum
                FROM oda_yerlesimleri oy1
                JOIN oda_yerlesimleri oy2 ON oy1.oda_id = oy2.oda_id AND oy2.aktif_mi = 1
                JOIN kullanicilar k ON oy2.ogrenci_id = k.kullanici_id
                JOIN ogrenciler ogr ON oy2.ogrenci_id = ogr.ogrenci_id
                WHERE oy1.ogrenci_id = ? AND oy1.aktif_mi = 1 AND oy2.ogrenci_id <> ?
                """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ogrenciId);
            ps.setInt(2, ogrenciId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    arkadaslar.add(rs.getString("ad") + " " + rs.getString("soyad") + " - " + rs.getString("bolum"));
                }
            }
        }
        return arkadaslar;
    }

    public void izinTalebiOlustur(int ogrenciId, LocalDate baslangic, LocalDate bitis, String neden) throws SQLException {
        // IzinTalebi constructor'i tarih kuralini (baslangic <= bitis) otomatik dogrular
        new IzinTalebi( 0, ogrenciId, baslangic, bitis, neden);

        String sql = "INSERT INTO izin_talepleri (ogrenci_id, baslangic_tarihi, bitis_tarihi, izin_nedeni, durum) VALUES (?, ?, ?, ?, 'BEKLEMEDE')";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ogrenciId);
            ps.setDate(2, java.sql.Date.valueOf(baslangic));
            ps.setDate(3, java.sql.Date.valueOf(bitis));
            ps.setString(4, neden);
            ps.executeUpdate();
        }
        olayYoneticisi.bildir("IZIN_OLUSTURULDU", ogrenciId);
    }

    public List<IzinTalebi> ogrenciIzinTalepleriGetir(int ogrenciId) throws SQLException {
        List<IzinTalebi> liste = new ArrayList<>();

        //"SELECT * FROM izin_talepleri WHERE ogrenci_id = ? ORDER BY olusturma_tarihi DESC";
        String sql = """  
            SELECT it.*, k.ad, k.soyad
            FROM izin_talepleri it
            JOIN kullanicilar k ON it.ogrenci_id = k.kullanici_id
            WHERE it.ogrenci_id = ?
            ORDER BY it.olusturma_tarihi DESC
            """;

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, ogrenciId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IzinTalebi talep = new IzinTalebi(
                            rs.getInt("talep_id"),
                            rs.getInt("ogrenci_id"),
                            rs.getDate("baslangic_tarihi").toLocalDate(),
                            rs.getDate("bitis_tarihi").toLocalDate(),
                            rs.getString("izin_nedeni"),
                            rs.getString("personel_aciklamasi"),
                            durumNesnesiOlustur(rs.getString("durum"))
                    );
                    talep.setOgrenciAdSoyad(rs.getString("ad") + " " + rs.getString("soyad"));
                    liste.add(talep);
                }
                /*
                while (rs.next()) {
                    liste.add(new IzinTalebi(
                            rs.getInt("talep_id"),
                            rs.getInt("ogrenci_id"),
                            rs.getDate("baslangic_tarihi").toLocalDate(),
                            rs.getDate("bitis_tarihi").toLocalDate(),
                            rs.getString("izin_nedeni"),
                            rs.getString("personel_aciklamasi"),
                            durumNesnesiOlustur(rs.getString("durum"))
                    ));
                }*/
            }
        }
        return liste;
    }

    public List<IzinTalebi> tumIzinTalepleriGetir(boolean sadeceBekleyen) throws SQLException {
        List<IzinTalebi> liste = new ArrayList<>();
        String sql = sadeceBekleyen
                ? """
              SELECT it.*, k.ad, k.soyad
              FROM izin_talepleri it
              JOIN kullanicilar k ON it.ogrenci_id = k.kullanici_id
              WHERE it.durum = 'BEKLEMEDE'
              ORDER BY it.olusturma_tarihi DESC
              """
                : """
              SELECT it.*, k.ad, k.soyad
              FROM izin_talepleri it
              JOIN kullanicilar k ON it.ogrenci_id = k.kullanici_id
              ORDER BY it.olusturma_tarihi DESC
              """;

        /*String sql = sadeceBekleyen
                ? "SELECT * FROM izin_talepleri WHERE durum = 'BEKLEMEDE' ORDER BY olusturma_tarihi DESC"
                : "SELECT * FROM izin_talepleri ORDER BY olusturma_tarihi DESC";*/
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                IzinTalebi talep = new IzinTalebi(
                        rs.getInt("talep_id"),
                        rs.getInt("ogrenci_id"),
                        rs.getDate("baslangic_tarihi").toLocalDate(),
                        rs.getDate("bitis_tarihi").toLocalDate(),
                        rs.getString("izin_nedeni"),
                        rs.getString("personel_aciklamasi"),
                        durumNesnesiOlustur(rs.getString("durum"))
                );
                talep.setOgrenciAdSoyad(rs.getString("ad") + " " + rs.getString("soyad"));
                liste.add(talep);
            }
            /*while (rs.next()) {
                liste.add(new IzinTalebi(
                        rs.getInt("talep_id"), rs.getInt("ogrenci_id"),
                        rs.getDate("baslangic_tarihi").toLocalDate(),
                        rs.getDate("bitis_tarihi").toLocalDate(),
                        rs.getString("izin_nedeni"),
                        rs.getString("personel_aciklamasi"),
                        durumNesnesiOlustur(rs.getString("durum"))
                ));
            }*/
        }
        return liste;
    }

    public List<String> tarihAraligiIzinliOgrenciler(LocalDate baslangic, LocalDate bitis) throws SQLException {
        List<String> sonuc = new ArrayList<>();
        String sql = """
                SELECT k.ad, k.soyad, o.ogrenci_no, i.baslangic_tarihi, i.bitis_tarihi
                FROM izin_talepleri i
                JOIN kullanicilar k ON i.ogrenci_id = k.kullanici_id
                JOIN ogrenciler o ON i.ogrenci_id = o.ogrenci_id
                WHERE i.durum = 'ONAYLANDI' AND i.baslangic_tarihi <= ? AND i.bitis_tarihi >= ?
                """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(bitis));
            ps.setDate(2, java.sql.Date.valueOf(baslangic));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sonuc.add(String.format("%s %s (%s) | %s - %s",
                            rs.getString("ad"), rs.getString("soyad"), rs.getString("ogrenci_no"),
                            rs.getDate("baslangic_tarihi"), rs.getDate("bitis_tarihi")));
                }
            }
        }
        return sonuc;
    }

    public List<Ogrenci> tumOgrencileriGetir() throws SQLException {
        List<Ogrenci> liste = new ArrayList<>();
        String sql = """
            SELECT k.*, o.ogrenci_no, o.adres, o.bolum, od.oda_no
            FROM kullanicilar k
            JOIN ogrenciler o ON k.kullanici_id = o.ogrenci_id
            LEFT JOIN oda_yerlesimleri oy ON o.ogrenci_id = oy.ogrenci_id AND oy.aktif_mi = 1
            LEFT JOIN odalar od ON oy.oda_id = od.oda_id
            WHERE k.rol = 'OGRENCI'
            """;
        /*String sql = """
                SELECT k.*, o.ogrenci_no, o.adres, o.bolum
                FROM kullanicilar k
                JOIN ogrenciler o ON k.kullanici_id = o.ogrenci_id
                WHERE k.rol = 'OGRENCI'
                """;*/
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ogrenci ogr = (Ogrenci) KullaniciFactory.kullaniciOlustur("OGRENCI", rs);
                ogr.setAktifOdaNo(rs.getString("oda_no"));
                liste.add(ogr);
                //liste.add((Ogrenci) KullaniciFactory.kullaniciOlustur("OGRENCI", rs));
            }
        }
        return liste;
    }

    public void yeniOgrenciEkle(String kullaniciAdi, String email, String sifre, String ad, String soyad,
                                String telefon, String ogrenciNo, String adres, String bolum) throws SQLException {
        personelYetkisiKontrolEt();
        Connection conn = db.getConnection();
        boolean eskiAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            String kSql = "INSERT INTO kullanicilar (kullanici_adi, email, sifre_hash, ad, soyad, telefon, rol) VALUES (?, ?, ?, ?, ?, ?, 'OGRENCI')";
            int yeniId;
            try (PreparedStatement ps = conn.prepareStatement(kSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, kullaniciAdi);
                ps.setString(2, email);
                ps.setString(3, sha256(sifre));
                ps.setString(4, ad);
                ps.setString(5, soyad);
                ps.setString(6, telefon);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    yeniId = keys.getInt(1);
                }
            }
            String oSql = "INSERT INTO ogrenciler (ogrenci_id, ogrenci_no, adres, bolum) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(oSql)) {
                ps.setInt(1, yeniId);
                ps.setString(2, ogrenciNo);
                ps.setString(3, adres);
                ps.setString(4, bolum);
                ps.executeUpdate();
            }
            conn.commit();
            olayYoneticisi.bildir("OGRENCI_EKLENDI", yeniId);
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(eskiAutoCommit);
        }
    }

    public List<Oda> tumOdalariGetir() throws SQLException {
        List<Oda> liste = new ArrayList<>();
        String sql = "SELECT * FROM odalar ORDER BY oda_no";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Oda(rs.getInt("oda_id"), rs.getInt("yurt_id"),
                        rs.getString("oda_no"), rs.getInt("kapasite"), rs.getString("ozellikler")));
            }
        }
        return liste;
    }

    public int odaDolulukSayisiGetir(int odaId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM oda_yerlesimleri WHERE oda_id = ? AND aktif_mi = 1";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, odaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void yeniOdaEkle(int yurtId, String odaNo, int kapasite, String ozellikler) throws SQLException {
        personelYetkisiKontrolEt();
        new Oda(0, yurtId, odaNo, kapasite, ozellikler);
        String sql = "INSERT INTO odalar (yurt_id, oda_no, kapasite, ozellikler) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, yurtId);
            ps.setString(2, odaNo);
            ps.setInt(3, kapasite);
            ps.setString(4, ozellikler);
            ps.executeUpdate();
        }
        olayYoneticisi.bildir("ODA_EKLENDI", odaNo);
    }

    public List<String> kullaniciBildirimleriGetir(int kullaniciId) throws SQLException {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT baslik, mesaj, olusturma_tarihi FROM bildirimler WHERE kullanici_id = ? ORDER BY olusturma_tarihi DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, kullaniciId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add("[" + rs.getTimestamp("olusturma_tarihi") + "] "
                            + rs.getString("baslik") + ": " + rs.getString("mesaj"));
                }
            }
        }
        return liste;
    }
}













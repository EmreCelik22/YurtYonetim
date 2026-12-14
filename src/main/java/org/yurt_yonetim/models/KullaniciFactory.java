package org.yurt_yonetim.models;

import org.yurt_yonetim.models.individuals.Kullanici;
import org.yurt_yonetim.models.individuals.Ogrenci;
import org.yurt_yonetim.models.individuals.YurtPersoneli;

import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciFactory {

    public static Kullanici kullaniciOlustur(String rol, ResultSet rs) throws SQLException {
        if (rol == null) {
            throw new IllegalArgumentException("Kullanıcı rolü boş olamaz.");
        }

        int id = rs.getInt("kullanici_id");
        String kullaniciAdi = rs.getString("kullanici_adi");
        String email = rs.getString("email");
        String ad = rs.getString("ad");
        String soyad = rs.getString("soyad");
        String telefon = rs.getString("telefon");
        String sifreHash = rs.getString("sifre_hash");

        return switch (rol.toUpperCase()) { //FACTORY YAPISI: [RETURN OGRENCİ/YURT PERSONELİ] --> Kullanici, oğrenci yada personel olabilir çünkü her öğrenci ve personel bir kullanıcıdır
            case "OGRENCI" -> new Ogrenci(
                    id, kullaniciAdi, email, ad, soyad, telefon, sifreHash,
                    rs.getString("ogrenci_no"),
                    rs.getString("adres"),
                    rs.getString("bolum")
            );
            case "PERSONEL" -> new YurtPersoneli(
                    id, kullaniciAdi, email, ad, soyad, telefon, sifreHash,
                    rs.getString("sicil_no"),
                    rs.getString("unvan")
            );
            default -> throw new IllegalArgumentException("Bilinmeyen kullanıcı rolü: " + rol);
        };
    }
}
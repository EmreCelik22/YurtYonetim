package org.yurt_yonetim.models.notification;

import org.yurt_yonetim.connections.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class Bildirim {  //abstract sınıf= bildirim türleri için şablon görevi görür, tek başına nesne yapılamaz
    protected int id;
    protected int hedefKullaniciId;
    protected String mesaj;
    protected LocalDateTime tarih;

    public Bildirim(int hedefKullaniciId) {
        this.hedefKullaniciId = hedefKullaniciId;
        this.tarih = LocalDateTime.now();
    }

    public abstract String icerikHazirla(); //içi boş metod, miras alan sınıf tarafından doldurulur
    protected String getBaslik() {
        return "Yurt Bildirimi";
    }
    protected String getBildirimTipi() {
        return "GENEL";
    }

    public void gonder() {
        this.mesaj = icerikHazirla();
        String sql = "INSERT INTO bildirimler (kullanici_id, baslik, mesaj, bildirim_tipi, okundu_mu, olusturma_tarihi) " +
                "VALUES (?, ?, ?, ?, 0, ?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, hedefKullaniciId);
                ps.setString(2, getBaslik());
                ps.setString(3, mesaj);
                ps.setString(4, getBildirimTipi());
                ps.setTimestamp(5, Timestamp.valueOf(tarih));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Bildirim veritabanına kaydedilirken hata oluştu: " + e.getMessage(), e);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getHedefKullaniciId() { return hedefKullaniciId; }
    public String getMesaj() { return mesaj; }
    public LocalDateTime getTarih() { return tarih; }
}
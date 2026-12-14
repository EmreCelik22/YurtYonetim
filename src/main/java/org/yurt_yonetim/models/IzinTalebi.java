package org.yurt_yonetim.models;

import org.yurt_yonetim.models.individuals.YurtPersoneli;
import org.yurt_yonetim.state.BeklemedeState;
import org.yurt_yonetim.state.IzinDurumuState;
import java.time.LocalDate;

public class IzinTalebi {
    private int id;
    private int ogrenciId;
    private String ogrenciAdSoyad;
    private LocalDate baslangicTarihi;
    private LocalDate bitisTarihi;
    private String neden;
    private String personelAciklamasi;
    private IzinDurumuState durum;

    // Yeni izin talebi olusturulurken (varsayilan: BeklemedeState)
    public IzinTalebi(int id, int ogrenciId,LocalDate baslangicTarihi, LocalDate bitisTarihi, String neden) {
        this(id, ogrenciId, baslangicTarihi, bitisTarihi, neden, null, new BeklemedeState());
    }

    // Veritabanindan mevcut bir izin talebi okunurken
    public IzinTalebi(int id, int ogrenciId, LocalDate baslangicTarihi, LocalDate bitisTarihi,
                      String neden, String personelAciklamasi, IzinDurumuState durum) {
        if (baslangicTarihi == null || bitisTarihi == null) {
            throw new IllegalArgumentException("Başlangıç ve bitiş tarihleri boş olamaz.");
        }
        if (baslangicTarihi.isAfter(bitisTarihi)) {
            throw new IllegalArgumentException("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
        }
        this.id = id;
        this.ogrenciId = ogrenciId;
        this.baslangicTarihi = baslangicTarihi;
        this.bitisTarihi = bitisTarihi;
        this.neden = neden;
        this.personelAciklamasi = personelAciklamasi;
        this.durum = (durum != null) ? durum : new BeklemedeState();
    }

    public void onayla(YurtPersoneli p, String aciklama) {
        this.durum.onayla(this, p, aciklama);
    }
    public void reddet(YurtPersoneli p, String aciklama) {
        this.durum.reddet(this, p, aciklama);
    }

    //GETTER SETTER
    public void setDurum(IzinDurumuState durum) {
        this.durum = durum;
    }
    public IzinDurumuState getDurum() {
        return durum;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public int getOgrenciId() {
        return ogrenciId;
    }
    public void setOgrenciId(int ogrenciId) {
        this.ogrenciId = ogrenciId;
    }

    public String getOgrenciAdSoyad() {
        return ogrenciAdSoyad;
    }
    public void setOgrenciAdSoyad(String ogrenciAdSoyad) {
        this.ogrenciAdSoyad = ogrenciAdSoyad;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }
    public void setBaslangicTarihi(LocalDate baslangicTarihi) {
        this.baslangicTarihi = baslangicTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }
    public void setBitisTarihi(LocalDate bitisTarihi) {
        this.bitisTarihi = bitisTarihi;
    }

    public String getNeden() {
        return neden;
    }
    public void setNeden(String neden) {
        this.neden = neden;
    }

    public String getPersonelAciklamasi() {
        return personelAciklamasi;
    }
    public void setPersonelAciklamasi(String personelAciklamasi) {
        this.personelAciklamasi = personelAciklamasi;
    }

    public String getDurumAdi() {
        return durum.getDurumAdi();
    }
}

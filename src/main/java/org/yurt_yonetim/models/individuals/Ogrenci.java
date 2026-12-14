package org.yurt_yonetim.models.individuals;

import java.util.List;

public class Ogrenci extends Kullanici {
    private String ogrenciNo;
    private String aktifOdaNo;
    private String adres;
    private String bolum;

    public Ogrenci(int id, String kullaniciAdi, String email, String ad,
                   String soyad, String telefon, String sifreHash,
                   String ogrenciNo, String adres, String bolum) {
        super(id, kullaniciAdi, email, ad, soyad, telefon, sifreHash);
        this.ogrenciNo = ogrenciNo;
        this.adres = adres;
        this.bolum = bolum;
    }

    @Override
    public List<String> getYetkiMenusu() {
        return List.of(
                "Profilim",
                "Odam ve Oda Arkadaşlarım",
                "İzin Talebi Oluştur",
                "İzin Taleplerim ve Geçmişi"
        );
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }
    public void setOgrenciNo(String ogrenciNo) {
        this.ogrenciNo = ogrenciNo;
    }

    public String getAktifOdaNo() {
        return aktifOdaNo;
    }
    public void setAktifOdaNo(String aktifOdaNo) {
        this.aktifOdaNo = aktifOdaNo;
    }

    public String getAdres() {
        return adres;
    }
    public void setAdres(String adres) {
        this.adres = adres;
    }

    public String getBolum() {
        return bolum;
    }
    public void setBolum(String bolum) {
        this.bolum = bolum;
    }

    @Override
    public String toString() {
        return getOgrenciNo() + " - " + getAd() + " " + getSoyad();
    }
}
package org.yurt_yonetim.models.individuals;

import java.util.List;

public abstract class Kullanici {
    protected int id;
    protected String kullaniciAdi;
    protected String email;
    protected String ad;
    protected String soyad;
    protected String telefon;
    protected String sifreHash;

    public Kullanici(int id, String kullaniciAdi, String email, String ad,
                     String soyad, String telefon, String sifreHash) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.email = email;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.sifreHash = sifreHash;
    }

    public String getTamAd() {
        return ad + " " + soyad;
    }

    public abstract List<String> getYetkiMenusu();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        this.kullaniciAdi = kullaniciAdi;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
    }
}
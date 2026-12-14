package org.yurt_yonetim.models.notification;

public class IzinSonucBildirimi extends Bildirim {
    private String yeniDurum;
    private String personelAciklamasi;

    public IzinSonucBildirimi(int hedefKullaniciId, String yeniDurum, String personelAciklamasi) {
        super(hedefKullaniciId); //miras aldığı sınıftan gelen parametre için super kullanılır
        this.yeniDurum = yeniDurum;
        this.personelAciklamasi = personelAciklamasi;
    }

    @Override
    public String icerikHazirla() {
        String aciklamaMetni = (personelAciklamasi != null && !personelAciklamasi.isBlank())
                ? " Personel açıklaması: " + personelAciklamasi
                : "";
        return "İzin talebinizin durumu '" + yeniDurum + "' olarak güncellendi." + aciklamaMetni;
    }

    @Override
    protected String getBaslik() {
        return "İzin Talebi Sonucu: " + yeniDurum;
    }

    @Override
    protected String getBildirimTipi() {
        return "IZIN_SONUC";
    }

    public String getYeniDurum() { return yeniDurum; }
    public String getPersonelAciklamasi() { return personelAciklamasi; }
}
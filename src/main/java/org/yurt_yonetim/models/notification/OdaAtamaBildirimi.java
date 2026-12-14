package org.yurt_yonetim.models.notification;

public class OdaAtamaBildirimi extends Bildirim {
    private String odaNo;

    public OdaAtamaBildirimi(int hedefKullaniciId, String odaNo) {
        super(hedefKullaniciId);
        this.odaNo = odaNo;
    }

    @Override
    public String icerikHazirla() {
        return odaNo + " numaralı odaya yerleşiminiz gerçekleştirildi.";
    }

    @Override
    protected String getBaslik() {
        return "Oda Yerleşimi Güncellendi";
    }

    @Override
    protected String getBildirimTipi() {
        return "ODA_ATAMA";
    }

    public String getOdaNo() { return odaNo; }
}
package org.yurt_yonetim.models;

public class Oda {
    private int odaId;
    private int yurtId;
    private String odaNo;
    private int kapasite;
    private String ozellikler;

    public Oda(int odaId, int yurtId, String odaNo, int kapasite, String ozellikler) {
        if (kapasite <= 0) {
            throw new IllegalArgumentException("Oda kapasitesi 0'dan büyük olmalıdır.");
        }
        this.odaId = odaId;
        this.yurtId = yurtId;
        this.odaNo = odaNo;
        this.kapasite = kapasite;
        this.ozellikler = ozellikler;
    }

    public int getOdaId() { return odaId; }
    public void setOdaId(int odaId) { this.odaId = odaId; }

    public int getYurtId() { return yurtId; }
    public void setYurtId(int yurtId) { this.yurtId = yurtId; }

    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }

    public int getKapasite() { return kapasite; }
    public void setKapasite(int kapasite) { this.kapasite = kapasite; }

    public String getOzellikler() { return ozellikler; }
    public void setOzellikler(String ozellikler) { this.ozellikler = ozellikler; }

    @Override
    public String toString() {
        return "Oda " + odaNo + " (Kapasite: " + kapasite + ")";
    }
}
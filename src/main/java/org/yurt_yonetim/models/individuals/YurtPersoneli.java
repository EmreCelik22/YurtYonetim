package org.yurt_yonetim.models.individuals;

import java.util.List;

public class YurtPersoneli extends Kullanici {
    private String sicilNo;
    private String unvan;

    public YurtPersoneli(int id, String kullaniciAdi, String email, String ad,
                         String soyad, String telefon, String sifreHash,
                         String sicilNo, String unvan) {
        super(id, kullaniciAdi, email, ad, soyad, telefon, sifreHash);
        this.sicilNo = sicilNo;
        this.unvan = unvan;
    }

    @Override
    public List<String> getYetkiMenusu() {
        return List.of(
                "Öğrenci Yönetimi",
                "Oda Yönetimi ve Doluluk",
                "Oda Yerleştirme / Değişiklik",
                "Bekleyen İzin Talepleri",
                "Tarih Bazlı İzinli Öğrenciler"
        );
    }

    public String getSicilNo() {
        return sicilNo;
    }

    public void setSicilNo(String sicilNo) {
        this.sicilNo = sicilNo;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        this.unvan = unvan;
    }
}

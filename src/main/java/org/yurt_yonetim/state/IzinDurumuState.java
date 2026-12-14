package org.yurt_yonetim.state;

import org.yurt_yonetim.models.IzinTalebi;
import org.yurt_yonetim.models.individuals.YurtPersoneli;

public interface IzinDurumuState {    //BU SINIF, İZİN TALEBİ SINIFINA AİT BİR ÖZELLİK OLARAK KULLANILIR, BEKLEMEDE/ONAYLANDI/REDDEDİLDİ
    void onayla(IzinTalebi talep, YurtPersoneli personel, String aciklama);
    void reddet(IzinTalebi talep, YurtPersoneli personel, String aciklama);
    String getDurumAdi();
}
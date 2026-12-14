package org.yurt_yonetim.state;


import org.yurt_yonetim.models.IzinTalebi;
import org.yurt_yonetim.models.individuals.YurtPersoneli;

public class ReddedildiState implements IzinDurumuState {

    @Override
    public void onayla(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        throw new IllegalStateException("Reddedilmiş bir izin talebi tekrar onaylanamaz.");
    }

    @Override
    public void reddet(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        throw new IllegalStateException("Bu izin talebi zaten reddedilmiştir.");
    }

    @Override
    public String getDurumAdi() {
        return "REDDEDILDI";
    }
}
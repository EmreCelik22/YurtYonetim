package org.yurt_yonetim.state;

import org.yurt_yonetim.models.IzinTalebi;
import org.yurt_yonetim.models.individuals.YurtPersoneli;

public class OnaylandiState implements IzinDurumuState {

    @Override
    public void onayla(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        throw new IllegalStateException("Bu izin talebi zaten onaylanmıştır.");
    }

    @Override
    public void reddet(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        throw new IllegalStateException("Onaylanmış bir izin talebi reddedilemez.");
    }

    @Override
    public String getDurumAdi() {
        return "ONAYLANDI";
    }
}
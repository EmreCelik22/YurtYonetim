package org.yurt_yonetim.state;

import org.yurt_yonetim.models.*;
import org.yurt_yonetim.models.individuals.YurtPersoneli;

public class BeklemedeState implements IzinDurumuState {

    @Override
    public void onayla(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        if (personel == null) {
            throw new IllegalArgumentException("İzin onaylama işlemi için yetkili personel gereklidir.");
        }
        talep.setPersonelAciklamasi(aciklama);
        talep.setDurum(new OnaylandiState()); //STATE YAPISI
    }

    @Override
    public void reddet(IzinTalebi talep, YurtPersoneli personel, String aciklama) {
        if (personel == null) {
            throw new IllegalArgumentException("İzin reddetme işlemi için yetkili personel gereklidir.");
        }
        talep.setPersonelAciklamasi(aciklama);
        talep.setDurum(new ReddedildiState()); //STATE YAPISI
    }

    @Override
    public String getDurumAdi() {
        return "BEKLEMEDE";
    }
}
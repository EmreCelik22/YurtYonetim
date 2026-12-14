package org.yurt_yonetim.models.observer;

import org.yurt_yonetim.models.IzinTalebi;
import org.yurt_yonetim.models.notification.Bildirim;
import org.yurt_yonetim.models.notification.IzinSonucBildirimi;
import org.yurt_yonetim.models.notification.OdaAtamaBildirimi;

public class BildirimKayitObserver implements YurtObserver {

    @Override
    public void guncelle(String olayTipi, Object veri) {
        Bildirim bildirim = null;

        if (("IZIN_ONAYLANDI".equals(olayTipi) || "IZIN_REDDEDILDI".equals(olayTipi))
                && veri instanceof IzinTalebi talep) {
            bildirim = new IzinSonucBildirimi(
                    talep.getOgrenciId(),
                    talep.getDurumAdi(),
                    talep.getPersonelAciklamasi()
            );
        } else if ("ODA_ATANDI".equals(olayTipi) && veri instanceof OdaAtamaBildirimi odaBildirimi) {
            bildirim = odaBildirimi;
        }

        if (bildirim != null) {
            bildirim.gonder();
        }
    }
}
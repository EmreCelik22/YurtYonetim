package org.yurt_yonetim.models;

import org.yurt_yonetim.models.observer.YurtObserver;

import java.util.ArrayList;
import java.util.List;

public class YurtOlayYoneticisi {
    private final List<YurtObserver> gozlemciler = new ArrayList<>();

    public void aboneEkle(YurtObserver o) {
        if (o != null && !gozlemciler.contains(o)) {
            gozlemciler.add(o);
        }
    }

    public void aboneCikar(YurtObserver o) {
        gozlemciler.remove(o);
    }

    public void bildir(String olayTipi, Object veri) {
        for (YurtObserver observer : new ArrayList<>(gozlemciler)) {
            observer.guncelle(olayTipi, veri);
        }
    }
}
package org.yurt_yonetim.models.observer;

import javafx.application.Platform;

public class EkranYenilemeObserver implements YurtObserver {
    private final Runnable yenilemeIslemi;

    public EkranYenilemeObserver(Runnable yenilemeIslemi) {
        this.yenilemeIslemi = yenilemeIslemi;
    }

    @Override
    public void guncelle(String olayTipi, Object veri) {
        if (yenilemeIslemi == null) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            yenilemeIslemi.run();
        } else {
            Platform.runLater(yenilemeIslemi);
        }
    }
}
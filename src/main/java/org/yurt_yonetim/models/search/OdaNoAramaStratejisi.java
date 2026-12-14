package org.yurt_yonetim.models.search;

import org.yurt_yonetim.models.Oda;
import java.util.List;
import java.util.Locale;

public class OdaNoAramaStratejisi implements AramaStratejisi<Oda> {

    @Override
    public List<Oda> ara(List<Oda> liste, String kriter) {
        if (liste == null) {
            return List.of();
        }
        if (kriter == null || kriter.isBlank()) {
            return liste;
        }
        String aranan = kriter.trim().toLowerCase(Locale.ROOT);
        return liste.stream()
                .filter(oda -> oda.getOdaNo() != null && oda.getOdaNo().toLowerCase(Locale.ROOT).contains(aranan))
                .toList();
    }
}
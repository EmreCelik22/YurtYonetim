package org.yurt_yonetim.models.search;

import org.yurt_yonetim.models.individuals.Ogrenci;
import java.util.List;
import java.util.Locale;

public class OgrenciOdaNoAramaStratejisi implements AramaStratejisi<Ogrenci> {

    @Override
    public List<Ogrenci> ara(List<Ogrenci> liste, String kriter) {
        if (liste == null) {
            return List.of();
        }
        if (kriter == null || kriter.isBlank()) {
            return liste;
        }
        String aranan = kriter.trim().toLowerCase(Locale.ROOT);
        return liste.stream()
                .filter(o -> o.getAktifOdaNo() != null
                        && o.getAktifOdaNo().toLowerCase(Locale.ROOT).contains(aranan))
                .toList();
    }
}

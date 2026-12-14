package org.yurt_yonetim.models.search;

import org.yurt_yonetim.models.individuals.Ogrenci;
import java.util.List;
import java.util.Locale;

public class OgrenciAdSoyadAramaStratejisi implements AramaStratejisi<Ogrenci> {
    private static final Locale TR = Locale.forLanguageTag("tr-TR"); //türkçe karakter için

    @Override
    public List<Ogrenci> ara(List<Ogrenci> liste, String kriter) {
        if (liste == null) {
            return List.of();
        }
        if (kriter == null || kriter.isBlank()) {
            return liste;
        }
        String aranan = kriter.trim().toLowerCase(TR);
        return liste.stream()
                .filter(o -> {
                    String adSoyad = ((o.getAd() != null ? o.getAd() : "") + " " +
                            (o.getSoyad() != null ? o.getSoyad() : "")).toLowerCase(TR);
                    return adSoyad.contains(aranan);
                }).toList();
    }
}

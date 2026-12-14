package org.yurt_yonetim.models.search;

import org.yurt_yonetim.models.individuals.Ogrenci;
import java.util.List;
import java.util.Locale;

public class OgrenciNoAramaStratejisi implements AramaStratejisi<Ogrenci> {
    @Override
    public List<Ogrenci> ara(List<Ogrenci> liste, String kriter) {
        if (liste == null) {
            return List.of();
        }
        if (kriter == null || kriter.isBlank()) {
            return liste;
        }
        //kriter.trim().toLowerCase(Locale.ROOT): Kullanıcının yazdığı metnin başındaki/sonundaki
        // boşlukları siler (trim) ve büyük/küçük harf duyarsız arama yapabilmek için tamamını küçük harfe çevirir.
        String aranan = kriter.trim().toLowerCase(Locale.ROOT);
        return liste.stream() //Öğrenci listesini tek tek işlenecek bir veri akışına (stream) dönüştürür.
                .filter(o -> o.getOgrenciNo() != null //Akıştaki her bir Ogrenci nesnesini (o) iki şarttan geçirir:
                        && o.getOgrenciNo().toLowerCase(Locale.ROOT).contains(aranan))
                .toList(); //şartı sağlayan öğrencileri toplayıp yeni bir List<Ogrenci> olarak geri döndürür.
    }
}
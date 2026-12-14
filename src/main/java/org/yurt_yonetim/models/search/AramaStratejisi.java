package org.yurt_yonetim.models.search;

import java.util.List;

public interface AramaStratejisi<T> {
    List<T> ara(List<T> liste, String kriter);
}
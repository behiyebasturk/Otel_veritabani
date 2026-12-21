
package com.otel.backend.dto;

import java.time.LocalDateTime;

public record ResepsiyonKonaklamaSecenegi(
        Integer konaklamaId,
        Integer rezervasyonId,
        String misafirAdi,
        String misafirSoyadi,
        String odaNo,
        LocalDateTime gercekGiris,
        LocalDateTime gercekCikis,
        boolean odemeYapildi
) {
}

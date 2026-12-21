
package com.otel.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ResepsiyonRezervasyonCevabi(
        Integer rezervasyonId,
        Integer misafirId,
        String misafirAdi,
        String misafirSoyadi,
        String telefon,
        Integer odaId,
        String odaNo,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi,
        String durum,
        LocalDateTime olusturmaTarihi
) {
}

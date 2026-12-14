
package com.otel.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RezervasyonlarimCevabi(
        Integer rezervasyonId,
        String odaNo,
        Integer kat,
        String tipAdi,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi,
        Integer geceSayisi,
        BigDecimal toplamFiyat,
        BigDecimal ortGecelikFiyat,
        String durum
) {
}


package com.otel.backend.dto;

import java.time.LocalDate;

public record RezervasyonIstegi(
        Integer odaId,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi
) {
}

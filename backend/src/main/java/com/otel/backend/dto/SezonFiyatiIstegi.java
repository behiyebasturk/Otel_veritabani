package com.otel.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SezonFiyatiIstegi(
        Integer odaTipiId,
        LocalDate baslangicTarihi,
        LocalDate bitisTarihi,
        BigDecimal gecelikFiyat
) {}
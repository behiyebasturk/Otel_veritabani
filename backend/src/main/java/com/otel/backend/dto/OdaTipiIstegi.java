package com.otel.backend.dto;

import java.math.BigDecimal;

public record OdaTipiIstegi(
        String tipAdi,
        Integer kapasite,
        String aciklama,
        BigDecimal temelFiyat
) {}

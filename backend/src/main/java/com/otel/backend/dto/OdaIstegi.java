package com.otel.backend.dto;

import com.otel.backend.entity.OdaDurum;

public record OdaIstegi(String odaNo, Integer kat, Integer odaTipiId, OdaDurum durum) {}
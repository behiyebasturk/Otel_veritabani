package com.otel.backend.dto;

import com.otel.backend.entity.Gorev;
import java.time.LocalDate;

public record PersonelIstegi(String ad, String soyad, Gorev gorev, LocalDate iseGirisTarihi) {}
package com.otel.backend.dto;

import java.time.LocalDate;

public record KayitIstegi (
    String kullaniciAdi,
    String sifre,
    String ad,
    String soyad,
    String telefon,
    String eposta,
    String tcNo,
    LocalDate dogumTarihi
    
){}

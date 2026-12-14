
package com.otel.backend.dto;

import java.math.BigDecimal;

public class MusaitOdaCevabi {

    public int odaId;
    public String odaNo;
    public int kat;
    public String tipAdi;
    public int kapasite;
    public int geceSayisi;
    public BigDecimal toplamFiyat;
    public BigDecimal ortGecelikFiyat;

    public MusaitOdaCevabi(
            int odaId,
            String odaNo,
            int kat,
            String tipAdi,
            int kapasite,
            int geceSayisi,
            BigDecimal toplamFiyat,
            BigDecimal ortGecelikFiyat) {

        this.odaId = odaId;
        this.odaNo = odaNo;
        this.kat = kat;
        this.tipAdi = tipAdi;
        this.kapasite = kapasite;
        this.geceSayisi = geceSayisi;
        this.toplamFiyat = toplamFiyat;
        this.ortGecelikFiyat = ortGecelikFiyat;
    }
}

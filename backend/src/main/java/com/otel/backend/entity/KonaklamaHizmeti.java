
package com.otel.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "KONAKLAMA_HIZMETI")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_hizmeti_id")
    private Integer id;

    @Column(name = "konaklama_id", nullable = false)
    private Integer konaklamaId;

    @Column(name = "ek_hizmet_id", nullable = false)
    private Integer ekHizmetId;

    @Column(name = "adet", nullable = false)
    private Integer adet = 1;

    @Column(name = "tarih", nullable = false)
    private LocalDate tarih;

    @Column(name = "uygulanan_fiyat", nullable = false)
    private BigDecimal uygulananFiyat;

    public Integer getId() {
        return id;
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Integer getEkHizmetId() {
        return ekHizmetId;
    }

    public void setEkHizmetId(Integer ekHizmetId) {
        this.ekHizmetId = ekHizmetId;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }

    public BigDecimal getUygulananFiyat() {
        return uygulananFiyat;
    }

    public void setUygulananFiyat(BigDecimal uygulananFiyat) {
        this.uygulananFiyat = uygulananFiyat;
    }
}

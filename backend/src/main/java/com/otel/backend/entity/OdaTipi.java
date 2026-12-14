package com.otel.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ODA_TIPI")
public class OdaTipi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_tipi_id")
    private Integer id;

    @Column(name = "tip_adi", nullable = false, unique = true)
    private String tipAdi;

    @Column(name = "kapasite", nullable = false)
    private Integer kapasite;

    @Column(name = "aciklama")
    private String aciklama;

    @Column(name = "temel_fiyat", nullable = false)
    private BigDecimal temelFiyat;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTipAdi() { return tipAdi; }
    public void setTipAdi(String tipAdi) { this.tipAdi = tipAdi; }

    public Integer getKapasite() { return kapasite; }
    public void setKapasite(Integer kapasite) { this.kapasite = kapasite; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public BigDecimal getTemelFiyat() { return temelFiyat; }
    public void setTemelFiyat(BigDecimal temelFiyat) { this.temelFiyat = temelFiyat; }
}

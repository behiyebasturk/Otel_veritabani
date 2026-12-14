package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "PERSONEL")
public class Personel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "personel_id")
    private Integer id;

    @Column(name = "ad", nullable = false)
    private String ad;

    @Column(name = "soyad", nullable = false)
    private String soyad;

    @Enumerated(EnumType.STRING)
    @Column(name = "gorev", nullable = false)
    private Gorev gorev;

    @Column(name = "ise_giris_tarihi", nullable = false)
    private LocalDate iseGirisTarihi;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public Gorev getGorev() { return gorev; }
    public void setGorev(Gorev gorev) { this.gorev = gorev; }

    public LocalDate getIseGirisTarihi() { return iseGirisTarihi; }
    public void setIseGirisTarihi(LocalDate iseGirisTarihi) { this.iseGirisTarihi = iseGirisTarihi; }
}
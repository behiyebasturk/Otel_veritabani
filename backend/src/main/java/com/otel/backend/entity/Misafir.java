package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "MISAFIR")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id")
    private Integer id;

    @Column(name = "ad", nullable = false)
    private String ad;

    @Column(name = "soyad", nullable = false)
    private String soyad;

    @Column(name = "telefon")
    private String telefon;

    @Column(name = "eposta", nullable = false, unique = true)
    private String eposta;

    @Column(name = "tc_no", nullable = false, unique = true)
    private String tcNo;

    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }

    public String getTcNo() { return tcNo; }
    public void setTcNo(String tcNo) { this.tcNo = tcNo; }

    public LocalDate getDogumTarihi() { return dogumTarihi; }
    public void setDogumTarihi(LocalDate dogumTarihi) { this.dogumTarihi = dogumTarihi; }
}




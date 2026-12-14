package com.otel.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "SEZON_FIYATI")
public class SezonFiyati {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sezon_fiyati_id")
    private Integer id;

    @Column(name = "oda_tipi_id", nullable = false)
    private Integer odaTipiId;

    @Column(name = "baslangic_tarihi", nullable = false)
    private LocalDate baslangicTarihi;

    @Column(name = "bitis_tarihi", nullable = false)
    private LocalDate bitisTarihi;

    @Column(name = "gecelik_fiyat", nullable = false)
    private BigDecimal gecelikFiyat;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getOdaTipiId() { return odaTipiId; }
    public void setOdaTipiId(Integer odaTipiId) { this.odaTipiId = odaTipiId; }

    public LocalDate getBaslangicTarihi() { return baslangicTarihi; }
    public void setBaslangicTarihi(LocalDate baslangicTarihi) { this.baslangicTarihi = baslangicTarihi; }

    public LocalDate getBitisTarihi() { return bitisTarihi; }
    public void setBitisTarihi(LocalDate bitisTarihi) { this.bitisTarihi = bitisTarihi; }

    public BigDecimal getGecelikFiyat() { return gecelikFiyat; }
    public void setGecelikFiyat(BigDecimal gecelikFiyat) { this.gecelikFiyat = gecelikFiyat; }
}
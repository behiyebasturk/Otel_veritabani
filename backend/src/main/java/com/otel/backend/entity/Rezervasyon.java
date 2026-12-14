
package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "REZERVASYON")
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rezervasyon_id")
    private Integer id;

    @Column(name = "misafir_id", nullable = false)
    private Integer misafirId;

    @Column(name = "oda_id", nullable = false)
    private Integer odaId;

    @Column(name = "giris_tarihi", nullable = false)
    private LocalDate girisTarihi;

    @Column(name = "cikis_tarihi", nullable = false)
    private LocalDate cikisTarihi;

    @Column(name = "kisi_sayisi", nullable = false)
    private Integer kisiSayisi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false)
    private RezervasyonDurum durum = RezervasyonDurum.beklemede;

    @Column(name = "olusturma_tarihi", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMisafirId() { return misafirId; }
    public void setMisafirId(Integer misafirId) { this.misafirId = misafirId; }

    public Integer getOdaId() { return odaId; }
    public void setOdaId(Integer odaId) { this.odaId = odaId; }

    public LocalDate getGirisTarihi() { return girisTarihi; }
    public void setGirisTarihi(LocalDate girisTarihi) { this.girisTarihi = girisTarihi; }

    public LocalDate getCikisTarihi() { return cikisTarihi; }
    public void setCikisTarihi(LocalDate cikisTarihi) { this.cikisTarihi = cikisTarihi; }

    public Integer getKisiSayisi() { return kisiSayisi; }
    public void setKisiSayisi(Integer kisiSayisi) { this.kisiSayisi = kisiSayisi; }

    public RezervasyonDurum getDurum() { return durum; }
    public void setDurum(RezervasyonDurum durum) { this.durum = durum; }

    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
}

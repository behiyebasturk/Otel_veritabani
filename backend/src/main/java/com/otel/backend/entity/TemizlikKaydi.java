
package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "TEMIZLIK_KAYDI")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temizlik_id")
    private Integer id;

    @Column(name = "oda_id", nullable = false)
    private Integer odaId;

    @Column(name = "personel_id", nullable = false)
    private Integer personelId;

    @Column(name = "tarih", nullable = false)
    private LocalDate tarih;

    @Column(name = "durum", nullable = false)
    private String durum = "bekliyor";

    public TemizlikKaydi() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOdaId() {
        return odaId;
    }

    public void setOdaId(Integer odaId) {
        this.odaId = odaId;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }

    public String getDurum() {
        return durum;
    }

    public void setDurum(String durum) {
        this.durum = durum;
    }
}

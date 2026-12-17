
package com.otel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "KONAKLAMA")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_id")
    private Integer id;

    @Column(name = "rezervasyon_id", nullable = false)
    private Integer rezervasyonId;

    @Column(name = "gercek_giris", nullable = false)
    private LocalDateTime gercekGiris;

    @Column(name = "gercek_cikis")
    private LocalDateTime gercekCikis;

    @Column(name = "personel_id")
    private Integer personelId;

    public Integer getId() {
        return id;
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public LocalDateTime getGercekGiris() {
        return gercekGiris;
    }

    public LocalDateTime getGercekCikis() {
        return gercekCikis;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public void setGercekGiris(LocalDateTime gercekGiris) {
        this.gercekGiris = gercekGiris;
    }

    public void setGercekCikis(LocalDateTime gercekCikis) {
        this.gercekCikis = gercekCikis;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }
}

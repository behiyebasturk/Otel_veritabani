
package com.otel.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ODEME")
public class Odeme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "odeme_id")
    private Integer id;

    @Column(name = "konaklama_id", nullable = false)
    private Integer konaklamaId;

    @Column(name = "tutar", nullable = false)
    private BigDecimal tutar;

    @Column(name = "odeme_tarihi",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime odemeTarihi;

    @Column(name = "odeme_yontemi", nullable = false)
    private String odemeYontemi;

    @Column(name = "odeme_durumu", nullable = false)
    private String odemeDurumu = "beklemede";

    public Integer getId() {
        return id;
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public BigDecimal getTutar() {
        return tutar;
    }

    public void setTutar(BigDecimal tutar) {
        this.tutar = tutar;
    }

    public LocalDateTime getOdemeTarihi() {
        return odemeTarihi;
    }

    public String getOdemeYontemi() {
        return odemeYontemi;
    }

    public void setOdemeYontemi(String odemeYontemi) {
        this.odemeYontemi = odemeYontemi;
    }

    public String getOdemeDurumu() {
        return odemeDurumu;
    }

    public void setOdemeDurumu(String odemeDurumu) {
        this.odemeDurumu = odemeDurumu;
    }
}

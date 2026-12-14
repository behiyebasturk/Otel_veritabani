package com.otel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ODA")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_id")
    private Integer id;

    @Column(name = "oda_no", nullable = false, unique = true)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @Column(name = "oda_tipi_id", nullable = false)
    private Integer odaTipiId;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false)
    private OdaDurum durum;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }

    public Integer getKat() { return kat; }
    public void setKat(Integer kat) { this.kat = kat; }

    public Integer getOdaTipiId() { return odaTipiId; }
    public void setOdaTipiId(Integer odaTipiId) { this.odaTipiId = odaTipiId; }

    public OdaDurum getDurum() { return durum; }
    public void setDurum(OdaDurum durum) { this.durum = durum; }
}

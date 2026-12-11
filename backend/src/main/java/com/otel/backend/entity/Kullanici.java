package com.otel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "KULLANICI")

public class Kullanici {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanici_id")
    private Integer id;

    @Column(name = "kullanici_adi",nullable =false,unique=true)
    private String kullaniciAdi;

    @Column(name = "sifre",nullable =false)
    private String sifre;

    @Enumerated(EnumType.STRING)
    @Column(name ="rol",nullable =false)
    private Rol rol;

    @Column(name ="misafir_id")
    private Integer misafirId;

    @Column(name ="personel_id")
    private Integer personelId;

    public Integer getId() {return id;}
    public void setId(Integer id) {this.id=id;}

    public String getKullaniciAdi() {return kullaniciAdi;}
    public void setKullaniciAdi(String kullaniciAdi) {this.kullaniciAdi=kullaniciAdi;}

    public String getSifre() {return sifre;}
    public void setSifre(String sifre) {this.sifre=sifre;}

    public Rol getRol() {return rol;}
    public void setRol(Rol rol) {this.rol=rol;}

    public Integer getMisafirId() {return misafirId;}
    public void setMisafirId(Integer misafirId) {this.misafirId=misafirId;}

    public Integer getPersonelId() { return personelId; }
    public void setPersonelId(Integer personelId) { this.personelId = personelId; }

}


package com.otel.backend.service;

import com.otel.backend.dto.KonaklamaEkHizmetIstegi;
import com.otel.backend.entity.*;
import com.otel.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class KonaklamaHizmetiService {

    private final KonaklamaHizmetiRepository hizmetRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KullaniciRepository kullaniciRepository;

    public KonaklamaHizmetiService(
            KonaklamaHizmetiRepository hizmetRepository,
            KonaklamaRepository konaklamaRepository,
            EkHizmetRepository ekHizmetRepository,
            KullaniciRepository kullaniciRepository) {

        this.hizmetRepository = hizmetRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    // PERSONEL KONTROLÜ
    private void personeliKontrolEt(String kullaniciAdi) {

        Kullanici personel = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() ->
                        new RuntimeException("Kullanıcı bulunamadı."));

        if (personel.getRol() != Rol.resepsiyon &&
            personel.getRol() != Rol.yonetici) {
            throw new RuntimeException(
                    "Bu işlem için yetkiniz yok.");
        }

        if (personel.getPersonelId() == null) {
            throw new RuntimeException(
                    "Personel bilgisi bulunamadı.");
        }
    }

    // EK HİZMET EKLEME
    @Transactional
    public KonaklamaHizmeti ekHizmetEkle(
            Integer konaklamaId,
            KonaklamaEkHizmetIstegi istek,
            String kullaniciAdi) {

        personeliKontrolEt(kullaniciAdi);

        if (istek == null ||
            istek.ekHizmetId() == null ||
            istek.adet() == null ||
            istek.adet() <= 0) {
            throw new RuntimeException(
                    "Geçerli bir hizmet ve adet bilgisi girilmelidir.");
        }

        Konaklama konaklama = konaklamaRepository
                .findById(konaklamaId)
                .orElseThrow(() ->
                        new RuntimeException("Konaklama bulunamadı."));

        if (konaklama.getGercekCikis() != null) {
            throw new RuntimeException(
                    "Tamamlanmış konaklamaya hizmet eklenemez.");
        }

        EkHizmet ekHizmet = ekHizmetRepository
                .findById(istek.ekHizmetId())
                .orElseThrow(() ->
                        new RuntimeException("Ek hizmet bulunamadı."));

        BigDecimal toplamFiyat = ekHizmet.getBirimFiyat()
                .multiply(BigDecimal.valueOf(istek.adet()));

        KonaklamaHizmeti yeniHizmet = new KonaklamaHizmeti();

        yeniHizmet.setKonaklamaId(konaklamaId);
        yeniHizmet.setEkHizmetId(ekHizmet.getId());
        yeniHizmet.setAdet(istek.adet());
        yeniHizmet.setTarih(LocalDate.now());
        yeniHizmet.setUygulananFiyat(toplamFiyat);

        return hizmetRepository.save(yeniHizmet);
    }

    // KONAKLAMANIN EK HİZMETLERİNİ LİSTELEME
    public List<KonaklamaHizmeti> ekHizmetleriGetir(
            Integer konaklamaId,
            String kullaniciAdi) {

        personeliKontrolEt(kullaniciAdi);

        if (!konaklamaRepository.existsById(konaklamaId)) {
            throw new RuntimeException("Konaklama bulunamadı.");
        }

        return hizmetRepository.findByKonaklamaId(konaklamaId);
    }
}

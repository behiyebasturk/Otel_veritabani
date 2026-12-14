
package com.otel.backend.service;

import com.otel.backend.dto.RezervasyonIstegi;
import com.otel.backend.dto.RezervasyonlarimCevabi;
import com.otel.backend.entity.*;
import com.otel.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final RezervasyonDetayRepository rezervasyonDetayRepository;
    private final KullaniciRepository kullaniciRepository;
    private final OdaRepository odaRepository;
    private final OdaTipiRepository odaTipiRepository;

    public RezervasyonService(
            RezervasyonRepository rezervasyonRepository,
            RezervasyonDetayRepository rezervasyonDetayRepository,
            KullaniciRepository kullaniciRepository,
            OdaRepository odaRepository,
            OdaTipiRepository odaTipiRepository) {

        this.rezervasyonRepository = rezervasyonRepository;
        this.rezervasyonDetayRepository = rezervasyonDetayRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.odaRepository = odaRepository;
        this.odaTipiRepository = odaTipiRepository;
    }

    // REZERVASYON OLUŞTURMA
    @Transactional
    public Rezervasyon rezervasyonOlustur(
            RezervasyonIstegi istek,
            String kullaniciAdi) {

        if (istek == null ||
            istek.odaId() == null ||
            istek.girisTarihi() == null ||
            istek.cikisTarihi() == null ||
            istek.kisiSayisi() == null) {

            throw new IllegalArgumentException(
                    "Tüm alanlar doldurulmalıdır.");
        }

        LocalDate giris = istek.girisTarihi();
        LocalDate cikis = istek.cikisTarihi();

        if (!cikis.isAfter(giris)) {
            throw new IllegalArgumentException(
                    "Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }

        if (giris.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Geçmiş bir tarihe rezervasyon yapılamaz.");
        }

        if (istek.kisiSayisi() < 1) {
            throw new IllegalArgumentException(
                    "Kişi sayısı en az 1 olmalıdır.");
        }

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() ->
                        new RuntimeException("Kullanıcı bulunamadı."));

        if (kullanici.getRol() != Rol.misafir ||
            kullanici.getMisafirId() == null) {

            throw new RuntimeException(
                    "Bu işlem yalnızca misafir hesabıyla yapılabilir.");
        }

        Oda oda = odaRepository.findById(istek.odaId())
                .orElseThrow(() ->
                        new RuntimeException("Oda bulunamadı."));

        OdaTipi odaTipi = odaTipiRepository
                .findById(oda.getOdaTipiId())
                .orElseThrow(() ->
                        new RuntimeException("Oda tipi bulunamadı."));

        if (istek.kisiSayisi() > odaTipi.getKapasite()) {
            throw new IllegalArgumentException(
                    "Seçilen oda kişi sayısı için uygun değil.");
        }

        Rezervasyon rezervasyon = new Rezervasyon();

        rezervasyon.setMisafirId(kullanici.getMisafirId());
        rezervasyon.setOdaId(oda.getId());
        rezervasyon.setGirisTarihi(giris);
        rezervasyon.setCikisTarihi(cikis);
        rezervasyon.setKisiSayisi(istek.kisiSayisi());
        rezervasyon.setDurum(RezervasyonDurum.beklemede);

        return rezervasyonRepository.save(rezervasyon);
    }

    // REZERVASYONLARIMI GETİRME
    @Transactional(readOnly = true)
    public List<RezervasyonlarimCevabi> rezervasyonlarimiGetir(
            String kullaniciAdi) {

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() ->
                        new RuntimeException("Kullanıcı bulunamadı."));

        if (kullanici.getRol() != Rol.misafir ||
            kullanici.getMisafirId() == null) {

            throw new RuntimeException(
                    "Bu işlem yalnızca misafir hesabıyla yapılabilir.");
        }

        return rezervasyonDetayRepository.rezervasyonlariGetir(
                kullanici.getMisafirId());
    }
}

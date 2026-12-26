
package com.otel.backend.service;

import com.otel.backend.dto.RezervasyonIstegi;
import com.otel.backend.dto.RezervasyonlarimCevabi;
import com.otel.backend.entity.*;
import com.otel.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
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
    private final KonaklamaRepository konaklamaRepository;

    public RezervasyonService(
            RezervasyonRepository rezervasyonRepository,
            RezervasyonDetayRepository rezervasyonDetayRepository,
            KullaniciRepository kullaniciRepository,
            OdaRepository odaRepository,
            OdaTipiRepository odaTipiRepository,
            KonaklamaRepository konaklamaRepository) {

        this.rezervasyonRepository = rezervasyonRepository;
        this.rezervasyonDetayRepository = rezervasyonDetayRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.odaRepository = odaRepository;
        this.odaTipiRepository = odaTipiRepository;
        this.konaklamaRepository = konaklamaRepository;
    }

    // REZERVASYON OLUŞTURMA
    @Transactional(isolation = Isolation.READ_COMMITTED)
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

    // REZERVASYON İPTAL ETME
    @Transactional
    public Rezervasyon rezervasyonuIptalEt(
            Integer rezervasyonId,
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

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadı."));

        if (!rezervasyon.getMisafirId()
                .equals(kullanici.getMisafirId())) {
            throw new RuntimeException(
                    "Bu rezervasyonu iptal etme yetkiniz yok.");
        }

        if (rezervasyon.getDurum() != RezervasyonDurum.beklemede &&
            rezervasyon.getDurum() != RezervasyonDurum.onayli) {
            throw new RuntimeException(
                    "Bu rezervasyon iptal edilemez.");
        }

        if (konaklamaRepository.existsByRezervasyonId(rezervasyonId)) {
            throw new RuntimeException(
                    "Check-in yapılmış rezervasyon iptal edilemez.");
        }

        rezervasyon.setDurum(RezervasyonDurum.iptal);

        return rezervasyonRepository.save(rezervasyon);
    }

    // REZERVASYON ONAYLAMA
    @Transactional
    public Rezervasyon rezervasyonuOnayla(
            Integer rezervasyonId,
            String kullaniciAdi) {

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

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadı."));

        if (rezervasyon.getDurum() != RezervasyonDurum.beklemede) {
            throw new RuntimeException(
                    "Yalnızca beklemedeki rezervasyonlar onaylanabilir.");
        }

        rezervasyon.setDurum(RezervasyonDurum.onayli);

        return rezervasyonRepository.save(rezervasyon);
    }

    // GEÇMİŞ KONAKLAMALARI GETİRME
    @Transactional(readOnly = true)
    public List<RezervasyonlarimCevabi> gecmisKonaklamalariGetir(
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

        return rezervasyonDetayRepository
                .rezervasyonlariGetir(kullanici.getMisafirId())
                .stream()
                .filter(r -> "tamamlandi".equals(r.durum()))
                .toList();
    }
}

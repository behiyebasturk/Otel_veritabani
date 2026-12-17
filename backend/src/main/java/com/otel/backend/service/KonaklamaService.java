
package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final KullaniciRepository kullaniciRepository;

    public KonaklamaService(
            KonaklamaRepository konaklamaRepository,
            RezervasyonRepository rezervasyonRepository,
            KullaniciRepository kullaniciRepository) {
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    // PERSONEL KONTROLÜ
    private Kullanici personeliKontrolEt(String kullaniciAdi) {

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

        return personel;
    }

    // CHECK-IN
    @Transactional
    public Konaklama checkIn(
            Integer rezervasyonId,
            String kullaniciAdi) {

        Kullanici personel = personeliKontrolEt(kullaniciAdi);

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadı."));

        if (rezervasyon.getDurum() != RezervasyonDurum.onayli) {
            throw new RuntimeException(
                    "Yalnızca onaylı rezervasyonlara check-in yapılabilir.");
        }

        LocalDate bugun = LocalDate.now();

        if (bugun.isBefore(rezervasyon.getGirisTarihi())) {
            throw new RuntimeException(
                    "Check-in yapılamaz. Rezervasyon giriş tarihi henüz gelmedi.");
        }

        if (!bugun.isBefore(rezervasyon.getCikisTarihi())) {
            throw new RuntimeException(
                    "Check-in yapılamaz. Rezervasyon çıkış tarihi geçmiş.");
        }

        if (konaklamaRepository.existsByRezervasyonId(rezervasyonId)) {
            throw new RuntimeException(
                    "Bu rezervasyon için zaten check-in yapılmış.");
        }

        Konaklama konaklama = new Konaklama();

        konaklama.setRezervasyonId(rezervasyonId);
        konaklama.setGercekGiris(LocalDateTime.now());
        konaklama.setPersonelId(personel.getPersonelId());

        return konaklamaRepository.save(konaklama);
    }

    // CHECK-OUT
    @Transactional
    public Konaklama checkOut(
            Integer rezervasyonId,
            String kullaniciAdi) {

        Kullanici personel = personeliKontrolEt(kullaniciAdi);

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadı."));

        Konaklama konaklama = konaklamaRepository
                .findByRezervasyonIdAndGercekCikisIsNull(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Açık konaklama kaydı bulunamadı."));

        konaklama.setGercekCikis(LocalDateTime.now());
        konaklama.setPersonelId(personel.getPersonelId());

        rezervasyon.setDurum(RezervasyonDurum.tamamlandi);

        rezervasyonRepository.save(rezervasyon);

        return konaklamaRepository.save(konaklama);
    }
}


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
    private final TemizlikKaydiRepository temizlikKaydiRepository;

    public KonaklamaService(
            KonaklamaRepository konaklamaRepository,
            RezervasyonRepository rezervasyonRepository,
            KullaniciRepository kullaniciRepository,
            TemizlikKaydiRepository temizlikKaydiRepository) {

        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.temizlikKaydiRepository = temizlikKaydiRepository;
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

        // Konaklamayı kapat
        konaklama.setGercekCikis(LocalDateTime.now());
        konaklama.setPersonelId(personel.getPersonelId());

        // Rezervasyonu tamamlandı olarak işaretle
        rezervasyon.setDurum(RezervasyonDurum.tamamlandi);

        rezervasyonRepository.save(rezervasyon);

        Konaklama kaydedilenKonaklama =
                konaklamaRepository.save(konaklama);

        // Yeni temizlik kaydı oluştur
        TemizlikKaydi temizlikKaydi = new TemizlikKaydi();

        temizlikKaydi.setOdaId(rezervasyon.getOdaId());
        temizlikKaydi.setPersonelId(personel.getPersonelId());
        temizlikKaydi.setTarih(LocalDate.now());
        temizlikKaydi.setDurum("bekliyor");

        temizlikKaydiRepository.save(temizlikKaydi);

        return kaydedilenKonaklama;
    }
}

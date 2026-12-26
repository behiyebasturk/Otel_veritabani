
package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class OdemeService {

    private final OdemeRepository odemeRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final OdaTipiRepository odaTipiRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    private final KullaniciRepository kullaniciRepository;

    public OdemeService(
            OdemeRepository odemeRepository,
            KonaklamaRepository konaklamaRepository,
            RezervasyonRepository rezervasyonRepository,
            OdaRepository odaRepository,
            OdaTipiRepository odaTipiRepository,
            SezonFiyatiRepository sezonFiyatiRepository,
            KonaklamaHizmetiRepository konaklamaHizmetiRepository,
            KullaniciRepository kullaniciRepository) {

        this.odemeRepository = odemeRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.odaTipiRepository = odaTipiRepository;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
        this.konaklamaHizmetiRepository = konaklamaHizmetiRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    private void personelKontrolEt(String kullaniciAdi) {

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() ->
                        new RuntimeException("Kullanıcı bulunamadı."));

        if (kullanici.getRol() != Rol.resepsiyon
                && kullanici.getRol() != Rol.yonetici) {
            throw new RuntimeException(
                    "Bu işlem için yetkiniz bulunmuyor.");
        }

        if (kullanici.getPersonelId() == null) {
            throw new RuntimeException(
                    "Kullanıcıya ait personel kaydı bulunamadı.");
        }
    }

    @Transactional
    public Odeme odemeOlustur(
            Integer konaklamaId,
            String odemeYontemi,
            String kullaniciAdi) {

        personelKontrolEt(kullaniciAdi);

        if (!"nakit".equals(odemeYontemi)
                && !"kart".equals(odemeYontemi)) {
            throw new RuntimeException(
                    "Ödeme yöntemi nakit veya kart olmalıdır.");
        }

        Konaklama konaklama = konaklamaRepository
                .findById(konaklamaId)
                .orElseThrow(() ->
                        new RuntimeException("Konaklama bulunamadı."));

        LocalDateTime gercekGiris = konaklama.getGercekGiris();
        LocalDateTime gercekCikis = konaklama.getGercekCikis();

        if (gercekGiris == null || gercekCikis == null) {
            throw new RuntimeException(
                    "Ödeme için giriş ve çıkış işlemleri tamamlanmalıdır.");
        }

        if (!gercekCikis.isAfter(gercekGiris)) {
            throw new RuntimeException(
                    "Gerçek çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }

        if (odemeRepository.existsByKonaklamaId(konaklamaId)) {
            throw new RuntimeException(
                    "Bu konaklama için ödeme zaten oluşturulmuş.");
        }

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(konaklama.getRezervasyonId())
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadı."));

        Oda oda = odaRepository
                .findById(rezervasyon.getOdaId())
                .orElseThrow(() ->
                        new RuntimeException("Oda bulunamadı."));

        OdaTipi odaTipi = odaTipiRepository
                .findById(oda.getOdaTipiId())
                .orElseThrow(() ->
                        new RuntimeException("Oda tipi bulunamadı."));

        LocalDate girisTarihi = gercekGiris.toLocalDate();
        LocalDate cikisTarihi = gercekCikis.toLocalDate();

        // Aynı gün giriş ve çıkışta en az bir gece hesaplanır.
        long geceSayisi = Math.max(
                1,
                ChronoUnit.DAYS.between(girisTarihi, cikisTarihi)
        );

        BigDecimal odaToplami = BigDecimal.ZERO;

        for (long i = 0; i < geceSayisi; i++) {

            LocalDate tarih = girisTarihi.plusDays(i);

            BigDecimal gecelikFiyat = sezonFiyatiRepository
                    .tariheGoreFiyatGetir(oda.getOdaTipiId(), tarih)
                    .map(SezonFiyati::getGecelikFiyat)
                    .orElse(odaTipi.getTemelFiyat());

            odaToplami = odaToplami.add(gecelikFiyat);
        }

        List<KonaklamaHizmeti> hizmetler =
                konaklamaHizmetiRepository
                        .findByKonaklamaId(konaklamaId);

        BigDecimal hizmetToplami = hizmetler.stream()
                .map(h -> h.getUygulananFiyat()
                        .multiply(BigDecimal.valueOf(h.getAdet())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal genelToplam = odaToplami.add(hizmetToplami);

        Odeme odeme = new Odeme();
        odeme.setKonaklamaId(konaklamaId);
        odeme.setTutar(genelToplam);
        odeme.setOdemeYontemi(odemeYontemi);
        odeme.setOdemeDurumu("odendi");

        return odemeRepository.save(odeme);
    }

    public List<Odeme> odemeleriGetir(
            Integer konaklamaId,
            String kullaniciAdi) {

        personelKontrolEt(kullaniciAdi);

        if (!konaklamaRepository.existsById(konaklamaId)) {
            throw new RuntimeException("Konaklama bulunamadı.");
        }

        return odemeRepository.findByKonaklamaId(konaklamaId);
    }
}

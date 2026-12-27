package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;

import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final KullaniciRepository kullaniciRepository;
    private final JdbcTemplate jdbcTemplate;
    private final OdaRepository odaRepository;

    public KonaklamaService(
            KonaklamaRepository konaklamaRepository,
            RezervasyonRepository rezervasyonRepository,
            KullaniciRepository kullaniciRepository,
            JdbcTemplate jdbcTemplate,
            OdaRepository odaRepository) {

        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.odaRepository = odaRepository;
    }

  
    private Kullanici personeliKontrolEt(String kullaniciAdi) {

        Kullanici personel = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() ->
                        new RuntimeException("Kullanici bulunamadi."));

        if (personel.getRol() != Rol.resepsiyon &&
            personel.getRol() != Rol.yonetici) {

            throw new RuntimeException(
                    "Bu islem icin yetkiniz yok.");
        }

        if (personel.getPersonelId() == null) {
            throw new RuntimeException(
                    "Personel bilgisi bulunamadi.");
        }

        return personel;
    }

    
    @Transactional
    public Konaklama checkIn(
            Integer rezervasyonId,
            String kullaniciAdi) {

        Kullanici personel = personeliKontrolEt(kullaniciAdi);

        Rezervasyon rezervasyon = rezervasyonRepository
                .findById(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Rezervasyon bulunamadi."));

        if (rezervasyon.getDurum() != RezervasyonDurum.onayli) {
            throw new RuntimeException(
                    "Yalnizca onayli rezervasyonlara check-in yapilabilir.");
        }

        LocalDate bugun = LocalDate.now();

        if (bugun.isBefore(rezervasyon.getGirisTarihi())) {
            throw new RuntimeException(
                    "Check-in yapilamaz. Rezervasyon giris tarihi henuz gelmedi.");
        }

        if (!bugun.isBefore(rezervasyon.getCikisTarihi())) {
            throw new RuntimeException(
                    "Check-in yapilamaz. Rezervasyon cikis tarihi gecmis.");
        }

        if (konaklamaRepository.existsByRezervasyonId(rezervasyonId)) {
            throw new RuntimeException(
                    "Bu rezervasyon icin zaten check-in yapilmis.");
        }

        Oda oda = odaRepository.findById(rezervasyon.getOdaId())
                .orElseThrow(() ->
                        new RuntimeException("Oda bulunamadi."));

        if (oda.getDurum() == OdaDurum.dolu ||
            oda.getDurum() == OdaDurum.bakimda) {
            throw new RuntimeException(
                    "Oda dolu veya bakimda oldugu icin check-in yapilamaz.");
        }

        Konaklama konaklama = new Konaklama();

        konaklama.setRezervasyonId(rezervasyonId);
        konaklama.setGercekGiris(LocalDateTime.now());
        konaklama.setPersonelId(personel.getPersonelId());

        return konaklamaRepository.save(konaklama);
    }

    
    public Konaklama checkOut(
            Integer rezervasyonId,
            String odemeYontemi,
            String kullaniciAdi) {

        Kullanici personel = personeliKontrolEt(kullaniciAdi);

        Konaklama acikKonaklama = konaklamaRepository
                .findByRezervasyonIdAndGercekCikisIsNull(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Acik konaklama kaydi bulunamadi."));

        
        BigDecimal toplam = jdbcTemplate.execute(
                "{call sp_checkout(?, ?, ?, ?)}",
                (CallableStatementCallback<BigDecimal>) callableStatement -> {

                    callableStatement.setInt(
                            1,
                            acikKonaklama.getId()
                    );

                    callableStatement.setString(
                            2,
                            odemeYontemi
                    );

                    callableStatement.setInt(
                            3,
                            personel.getPersonelId()
                    );

                    callableStatement.registerOutParameter(
                            4,
                            Types.DECIMAL
                    );

                    callableStatement.execute();

                    return callableStatement.getBigDecimal(4);
                }
        );

        if (toplam == null) {
            throw new RuntimeException(
                    "Check-out tamamlandi ancak toplam tutar alinamadi.");
        }

       
        return jdbcTemplate.queryForObject(
                """
                SELECT gercek_cikis, personel_id
                FROM KONAKLAMA
                WHERE konaklama_id = ?
                """,
                (rs, rowNum) -> {

                    java.sql.Timestamp gercekCikis =
                            rs.getTimestamp("gercek_cikis");

                    if (gercekCikis == null) {
                        throw new RuntimeException(
                                "Check-out sonrasi cikis tarihi okunamadi.");
                    }

                    acikKonaklama.setGercekCikis(
                            gercekCikis.toLocalDateTime()
                    );

                    acikKonaklama.setPersonelId(
                            rs.getObject("personel_id", Integer.class)
                    );

                    return acikKonaklama;
                },
                acikKonaklama.getId()
        );
    }

    public java.util.Map<String, BigDecimal> tutarHesapla(Integer rezervasyonId) {

        Konaklama konaklama = konaklamaRepository
                .findByRezervasyonIdAndGercekCikisIsNull(rezervasyonId)
                .orElseThrow(() ->
                        new RuntimeException("Acik konaklama kaydi bulunamadi."));

        return jdbcTemplate.execute(
                "{call sp_konaklama_tutar(?, ?, ?, ?)}",
                (CallableStatementCallback<java.util.Map<String, BigDecimal>>) cs -> {
                    cs.setInt(1, konaklama.getId());
                    cs.registerOutParameter(2, Types.DECIMAL);
                    cs.registerOutParameter(3, Types.DECIMAL);
                    cs.registerOutParameter(4, Types.DECIMAL);
                    cs.execute();
                    return java.util.Map.of(
                            "odaUcreti", cs.getBigDecimal(2),
                            "ekHizmet", cs.getBigDecimal(3),
                            "toplam", cs.getBigDecimal(4));
                }
        );
    }
}


USE otel_db;
INSERT IGNORE INTO KONAKLAMA (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
SELECT r.rezervasyon_id,
       DATE_ADD(r.giris_tarihi, INTERVAL 14 HOUR),
       DATE_ADD(r.cikis_tarihi, INTERVAL 11 HOUR),
       2 + MOD(r.rezervasyon_id, 3)
FROM REZERVASYON r
WHERE r.durum = 'tamamlandi';

INSERT INTO KONAKLAMA_HIZMETI (konaklama_id, ek_hizmet_id, adet, tarih, uygulanan_fiyat)
SELECT k.konaklama_id, h.ek_hizmet_id, 2, DATE(k.gercek_giris), h.birim_fiyat
FROM KONAKLAMA k
JOIN EK_HIZMET h ON h.hizmet_adi = 'Kahvaltı'
WHERE MOD(k.konaklama_id, 3) = 0
  AND NOT EXISTS (SELECT 1 FROM KONAKLAMA_HIZMETI x
                  WHERE x.konaklama_id = k.konaklama_id
                    AND x.ek_hizmet_id = h.ek_hizmet_id);

INSERT INTO KONAKLAMA_HIZMETI (konaklama_id, ek_hizmet_id, adet, tarih, uygulanan_fiyat)
SELECT k.konaklama_id, h.ek_hizmet_id, 1, DATE(k.gercek_giris), h.birim_fiyat
FROM KONAKLAMA k
JOIN EK_HIZMET h ON h.hizmet_adi = 'Otopark'
WHERE MOD(k.konaklama_id, 4) = 0
  AND NOT EXISTS (SELECT 1 FROM KONAKLAMA_HIZMETI x
                  WHERE x.konaklama_id = k.konaklama_id
                    AND x.ek_hizmet_id = h.ek_hizmet_id);

INSERT INTO ODEME (konaklama_id, tutar, odeme_tarihi, odeme_yontemi, odeme_durumu)
WITH RECURSIVE gunler AS (
    SELECT DATE('2026-01-01') AS gun
    UNION ALL
    SELECT DATE_ADD(gun, INTERVAL 1 DAY) FROM gunler WHERE gun < '2027-12-31'
)
SELECT k.konaklama_id,
       SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat))
         + COALESCE((SELECT SUM(kh.adet * kh.uygulanan_fiyat)
                     FROM KONAKLAMA_HIZMETI kh
                     WHERE kh.konaklama_id = k.konaklama_id), 0),
       k.gercek_cikis,
       IF(MOD(k.konaklama_id, 2) = 0, 'kart', 'nakit'),
       'odendi'
FROM KONAKLAMA k
JOIN REZERVASYON r ON r.rezervasyon_id = k.rezervasyon_id
JOIN gunler g      ON g.gun >= r.giris_tarihi AND g.gun < r.cikis_tarihi
JOIN ODA o         ON o.oda_id = r.oda_id
JOIN ODA_TIPI t    ON t.oda_tipi_id = o.oda_tipi_id
LEFT JOIN SEZON_FIYATI sf
       ON sf.oda_tipi_id = t.oda_tipi_id
      AND g.gun BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
WHERE NOT EXISTS (SELECT 1 FROM ODEME od WHERE od.konaklama_id = k.konaklama_id)
GROUP BY k.konaklama_id, k.gercek_cikis;

UPDATE ODA SET durum = 'bos' WHERE durum <> 'bakimda' AND oda_id > 0;


SELECT 'konaklama' AS tablo, COUNT(*) AS adet FROM KONAKLAMA
UNION ALL SELECT 'konaklama_hizmeti', COUNT(*) FROM KONAKLAMA_HIZMETI
UNION ALL SELECT 'odeme', COUNT(*) FROM ODEME;

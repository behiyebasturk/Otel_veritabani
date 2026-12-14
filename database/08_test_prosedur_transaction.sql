USE otel_db;

CALL sp_bos_oda_listesi('2027-07-10', '2027-07-15', NULL, 1);
CALL sp_bos_oda_listesi('2027-07-10', '2027-07-15', 'deluxe', 1);

CALL sp_bos_oda_listesi('2027-07-15', '2027-07-10', NULL, 1);  -- hata verir(cikiş tarihi girişten önce)

INSERT INTO REZERVASYON (
    misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum
)
VALUES (
    (SELECT MIN(misafir_id) FROM MISAFIR),
    1, '2027-07-10', '2027-07-15', 1, 'onayli'
);

SET @r_a4 = LAST_INSERT_ID();

CALL sp_bos_oda_listesi('2027-07-10', '2027-07-15', 'standart', 1);

DELETE FROM REZERVASYON 
WHERE rezervasyon_id = @r_a4;

CALL sp_aylik_rapor(2026, 7);
CALL sp_aylik_rapor(2026, 12);
CALL sp_aylik_rapor(2026, 13); -- hata veriri 13 ay yok

INSERT INTO REZERVASYON (
    misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum
)
VALUES (
    (SELECT MIN(misafir_id) FROM MISAFIR),
    2, '2027-12-10', '2027-12-15', 1, 'onayli'
);

SET @r = LAST_INSERT_ID();

INSERT INTO KONAKLAMA (rezervasyon_id, personel_id)
VALUES (@r, 2);

SET @k = LAST_INSERT_ID();

UPDATE ODA SET durum = 'dolu' WHERE oda_id = 2;

INSERT INTO KONAKLAMA_HIZMETI (
    konaklama_id, ek_hizmet_id, adet, tarih, uygulanan_fiyat
)
VALUES
(
    @k,
    (SELECT ek_hizmet_id FROM EK_HIZMET WHERE hizmet_adi = 'Kahvaltı' LIMIT 1),
    2, '2027-12-11', 250.00
),
(
    @k,
    (SELECT ek_hizmet_id FROM EK_HIZMET WHERE hizmet_adi = 'Otopark' LIMIT 1),
    1, '2027-12-11', 150.00
);

SELECT konaklama_id, gercek_cikis
FROM KONAKLAMA
WHERE konaklama_id = @k;

SELECT oda_id, durum
FROM ODA
WHERE oda_id = 2;

SELECT COUNT(*) AS odeme_sayisi
FROM ODEME
WHERE konaklama_id = @k;

CALL sp_checkout(@k, 'havale', 2, @toplam);

SELECT konaklama_id, gercek_cikis
FROM KONAKLAMA
WHERE konaklama_id = @k;

SELECT oda_id, durum
FROM ODA
WHERE oda_id = 2;

SELECT COUNT(*) AS odeme_sayisi
FROM ODEME
WHERE konaklama_id = @k;

CALL sp_checkout(999999, 'kart', 2, @toplam);

CALL sp_checkout(@k, 'kart', 2, @toplam);
SELECT @toplam AS toplam_tutar;

SELECT konaklama_id, gercek_cikis
FROM KONAKLAMA
WHERE konaklama_id = @k;

SELECT *
FROM ODEME
WHERE konaklama_id = @k;

SELECT oda_id, durum
FROM ODA
WHERE oda_id = 2;

SELECT rezervasyon_id, durum
FROM REZERVASYON
WHERE rezervasyon_id = @r;

CALL sp_checkout(@k, 'kart', 2, @toplam); -- hata verir(iki kez check out yapılamaz)

SELECT log_id, tablo_adi, kayit_id, islem_tipi, islem_zamani
FROM ISLEM_LOG
ORDER BY log_id DESC
LIMIT 10;

DELETE FROM ODEME
WHERE konaklama_id = @k;

DELETE FROM KONAKLAMA_HIZMETI
WHERE konaklama_id = @k;

DELETE FROM KONAKLAMA
WHERE konaklama_id = @k;

DELETE FROM REZERVASYON
WHERE rezervasyon_id = @r;

UPDATE ODA
SET durum = 'bos'
WHERE oda_id = 2;

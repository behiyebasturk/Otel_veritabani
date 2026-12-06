USE otel_db;

INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 1, '2027-12-10', '2027-12-15', 1, 'onayli');
SET @a = LAST_INSERT_ID();

INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 1, '2027-12-10', '2027-12-15', 1, 'onayli');

INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 1, '2027-12-13', '2027-12-18', 1, 'onayli');

INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 1, '2027-12-15', '2027-12-20', 1, 'onayli');
SET @d = LAST_INSERT_ID();

INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 2, '2027-12-10', '2027-12-15', 1, 'onayli');

UPDATE REZERVASYON SET giris_tarihi = '2027-12-12' WHERE rezervasyon_id = @d;

UPDATE REZERVASYON SET cikis_tarihi = '2027-12-22' WHERE rezervasyon_id = @d;

UPDATE REZERVASYON SET durum = 'iptal' WHERE rezervasyon_id = @a;
INSERT INTO REZERVASYON (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES ((SELECT MIN(misafir_id) FROM MISAFIR), 1, '2027-12-10', '2027-12-15', 1, 'onayli');

SELECT log_id, tablo_adi, kayit_id, islem_tipi, eski_deger, yeni_deger, islem_zamani
FROM ISLEM_LOG ORDER BY log_id DESC LIMIT 10;

DELETE FROM REZERVASYON WHERE giris_tarihi >= '2027-12-01' AND oda_id IN (1, 2);

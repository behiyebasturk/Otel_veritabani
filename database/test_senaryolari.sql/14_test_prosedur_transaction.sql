USE otel_db;

SET @oda = (SELECT oda_id FROM ODA WHERE oda_no = '503');
SET @misafir = (SELECT MIN(misafir_id) FROM MISAFIR);
SET @personel = (SELECT MIN(personel_id) FROM PERSONEL WHERE gorev = 'resepsiyon');

SELECT @oda AS test_oda_id,
       @misafir AS test_misafir_id,
       @personel AS test_resepsiyon_personel_id;

SELECT oda_no, durum
FROM ODA
WHERE oda_id = @oda;

CALL sp_bos_oda_listesi('2027-09-29', '2027-10-02', 'standart', 2);

CALL sp_aylik_rapor(2026, 8);

INSERT INTO REZERVASYON
    (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES
    (@misafir, @oda, '2029-03-01', '2029-03-03', 9, 'onayli');

INSERT INTO REZERVASYON
    (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES
    (@misafir, @oda, '2029-04-01', '2029-04-03', 2, 'iptal');

SET @iptal = LAST_INSERT_ID();

INSERT INTO KONAKLAMA (rezervasyon_id, personel_id)
VALUES (@iptal, @personel);

INSERT INTO REZERVASYON
    (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES
    (@misafir, @oda, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 'onayli');

SET @rez = LAST_INSERT_ID();

INSERT INTO KONAKLAMA (rezervasyon_id, personel_id, gercek_giris)
VALUES (@rez, @personel, NOW());

SET @konak = LAST_INSERT_ID();

INSERT INTO KONAKLAMA_HIZMETI
    (konaklama_id, ek_hizmet_id, adet, tarih, uygulanan_fiyat)
SELECT @konak, ek_hizmet_id, 2, CURDATE(), birim_fiyat
FROM EK_HIZMET
WHERE hizmet_adi = 'Kahvaltı';

CALL sp_konaklama_tutar(@konak, @oda_ucreti, @ek, @toplam);

SELECT @oda_ucreti AS konaklama_ucreti,
       @ek AS ek_hizmet_ucreti,
       @toplam AS genel_toplam;

CALL sp_checkout(@konak, 'cek', @personel, @t);

SELECT k.gercek_cikis, o.durum,
       (SELECT COUNT(*) FROM ODEME WHERE konaklama_id = @konak) AS odeme_sayisi
FROM KONAKLAMA k
JOIN REZERVASYON r ON r.rezervasyon_id = k.rezervasyon_id
JOIN ODA o ON o.oda_id = r.oda_id
WHERE k.konaklama_id = @konak;

CALL sp_checkout(@konak, 'kart', @personel, @t);

SELECT @t AS odenen_tutar;

SELECT durum
FROM ODA
WHERE oda_id = @oda;

SELECT *
FROM ISLEM_LOG
ORDER BY log_id DESC
LIMIT 5;

DELETE FROM ODEME WHERE konaklama_id = @konak;
DELETE FROM KONAKLAMA_HIZMETI WHERE konaklama_id = @konak;
DELETE FROM KONAKLAMA WHERE konaklama_id = @konak;

DELETE FROM TEMIZLIK_KAYDI
WHERE oda_id = @oda
  AND durum = 'bekliyor'
  AND tarih = CURDATE();

DELETE FROM REZERVASYON
WHERE rezervasyon_id IN (@rez, @iptal);

UPDATE ODA
SET durum = 'bos'
WHERE oda_id = @oda;
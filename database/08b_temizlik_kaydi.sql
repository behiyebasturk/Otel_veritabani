INSERT INTO TEMIZLIK_KAYDI (oda_id, personel_id, tarih, durum)
SELECT oda_id, 5 + MOD(oda_id, 4), DATE_SUB(CURDATE(), INTERVAL MOD(oda_id, 7) DAY), 'yapildi'
FROM ODA;

USE otel_db;

INSERT INTO TEMIZLIK_KAYDI (oda_id, personel_id, tarih, durum)
SELECT o.oda_id,
       p.personel_id,
       CURDATE() - INTERVAL MOD(o.oda_id, 5) DAY,
       'yapildi'
FROM ODA o
CROSS JOIN (
    SELECT personel_id
    FROM PERSONEL
    WHERE gorev = 'kat_gorevlisi'
    ORDER BY personel_id
    LIMIT 1
) p
WHERE NOT EXISTS (
    SELECT 1
    FROM TEMIZLIK_KAYDI t
    WHERE t.oda_id = o.oda_id
      AND t.durum = 'yapildi'
      AND t.tarih >= CURDATE() - INTERVAL 5 DAY
      AND t.tarih <= CURDATE()
);


UPDATE ODA
SET durum = 'bakimda'
WHERE oda_no = '403';


SELECT * FROM vw_oda_durum;

USE otel_db;

CREATE OR REPLACE VIEW vw_bugun_giris_cikis AS


SELECT
    'giris' AS islem,
    r.rezervasyon_id,
    m.ad,
    m.soyad,
    o.oda_no,
    r.giris_tarihi,
    r.cikis_tarihi
FROM REZERVASYON r
JOIN MISAFIR m
    ON m.misafir_id = r.misafir_id
JOIN ODA o
    ON o.oda_id = r.oda_id
WHERE r.giris_tarihi = CURDATE()
  AND r.durum IN ('beklemede', 'onayli')
  AND NOT EXISTS (
      SELECT 1
      FROM KONAKLAMA k
      WHERE k.rezervasyon_id = r.rezervasyon_id
        AND k.gercek_giris IS NOT NULL
  )

UNION ALL

SELECT
    'cikis',
    r.rezervasyon_id,
    m.ad,
    m.soyad,
    o.oda_no,
    r.giris_tarihi,
    r.cikis_tarihi
FROM REZERVASYON r
JOIN MISAFIR m
    ON m.misafir_id = r.misafir_id
JOIN ODA o
    ON o.oda_id = r.oda_id
JOIN KONAKLAMA k
    ON k.rezervasyon_id = r.rezervasyon_id
WHERE r.cikis_tarihi = CURDATE()
  AND k.gercek_cikis IS NULL;


CREATE OR REPLACE VIEW vw_oda_durum AS
SELECT
    o.oda_id,
    o.oda_no,
    o.kat,
    t.tip_adi,
    o.durum,
    (
        SELECT MAX(tk.tarih)
        FROM TEMIZLIK_KAYDI tk
        WHERE tk.oda_id = o.oda_id
          AND tk.durum = 'yapildi'
    ) AS son_temizlik_tarihi
FROM ODA o
JOIN ODA_TIPI t
    ON t.oda_tipi_id = o.oda_tipi_id;
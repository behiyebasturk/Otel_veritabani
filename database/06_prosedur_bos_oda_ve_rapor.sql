
USE otel_db;

DROP PROCEDURE IF EXISTS sp_bos_oda_listesi;
DROP PROCEDURE IF EXISTS sp_aylik_rapor;

DELIMITER $$

CREATE PROCEDURE sp_bos_oda_listesi(
    IN p_giris DATE,
    IN p_cikis DATE,
    IN p_tip_adi VARCHAR(30),
    IN p_misafir_sayisi INT
)
BEGIN
    IF p_giris IS NULL OR p_cikis IS NULL OR p_cikis <= p_giris THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cikis tarihi giris tarihinden sonra olmali!';
    END IF;

    IF p_misafir_sayisi IS NULL OR p_misafir_sayisi < 1 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Misafir sayisi en az 1 olmalidir!';
    END IF;

    WITH RECURSIVE geceler AS (
        SELECT p_giris AS gece
        UNION ALL
        SELECT DATE_ADD(gece, INTERVAL 1 DAY)
        FROM geceler
        WHERE gece < DATE_SUB(p_cikis, INTERVAL 1 DAY)
    ),
    fiyat AS (
        SELECT
            t.oda_tipi_id,
            SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat)) AS toplam
        FROM geceler g
        CROSS JOIN ODA_TIPI t
        LEFT JOIN SEZON_FIYATI sf
            ON sf.oda_tipi_id = t.oda_tipi_id
            AND g.gece BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
        GROUP BY t.oda_tipi_id
    )
    SELECT
        o.oda_id,
        o.oda_no,
        o.kat,
        t.tip_adi,
        t.kapasite,
        DATEDIFF(p_cikis, p_giris) AS gece_sayisi,
        f.toplam AS toplam_fiyat,
        ROUND(f.toplam / DATEDIFF(p_cikis, p_giris), 2) AS ort_gecelik_fiyat
    FROM ODA o
    JOIN ODA_TIPI t ON t.oda_tipi_id = o.oda_tipi_id
    JOIN fiyat f ON f.oda_tipi_id = t.oda_tipi_id
    WHERE o.durum <> 'bakimda'
      AND (p_tip_adi IS NULL OR t.tip_adi = p_tip_adi)
      AND t.kapasite >= p_misafir_sayisi
      AND NOT EXISTS (
          SELECT 1
          FROM REZERVASYON r
          WHERE r.oda_id = o.oda_id
            AND r.durum <> 'iptal'
            AND p_giris < r.cikis_tarihi
            AND r.giris_tarihi < p_cikis
      )
    ORDER BY t.temel_fiyat, o.oda_no;
END$$

CREATE PROCEDURE sp_aylik_rapor(
    IN p_yil INT,
    IN p_ay INT
)
BEGIN
    DECLARE v_bas DATE;
    DECLARE v_son DATE;
    DECLARE v_gun INT;
    DECLARE v_oda INT;
    DECLARE v_dolu INT DEFAULT 0;
    DECLARE v_konak DECIMAL(14,2) DEFAULT 0;
    DECLARE v_ek DECIMAL(14,2) DEFAULT 0;
    DECLARE v_tahsil DECIMAL(14,2) DEFAULT 0;

    IF p_ay IS NULL OR p_ay < 1 OR p_ay > 12 OR p_yil IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Gecersiz yil veya ay!';
    END IF;

    SET v_bas = STR_TO_DATE(CONCAT(p_yil, '-', LPAD(p_ay, 2, '0'), '-01'), '%Y-%m-%d');
    SET v_son = DATE_ADD(v_bas, INTERVAL 1 MONTH);
    SET v_gun = DATEDIFF(v_son, v_bas);

    SELECT COUNT(*) INTO v_oda
    FROM ODA;

    WITH RECURSIVE gunler AS (
        SELECT v_bas AS gun
        UNION ALL
        SELECT DATE_ADD(gun, INTERVAL 1 DAY)
        FROM gunler
        WHERE gun < DATE_SUB(v_son, INTERVAL 1 DAY)
    )
    SELECT
        COUNT(*),
        COALESCE(SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat)), 0)
    INTO v_dolu, v_konak
    FROM gunler g
    JOIN REZERVASYON r
        ON g.gun >= r.giris_tarihi
        AND g.gun < r.cikis_tarihi
        AND r.durum IN ('onayli', 'tamamlandi')
    JOIN ODA o ON o.oda_id = r.oda_id
    JOIN ODA_TIPI t ON t.oda_tipi_id = o.oda_tipi_id
    LEFT JOIN SEZON_FIYATI sf
        ON sf.oda_tipi_id = t.oda_tipi_id
        AND g.gun BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi;

    SELECT COALESCE(SUM(kh.adet * kh.uygulanan_fiyat), 0)
    INTO v_ek
    FROM KONAKLAMA_HIZMETI kh
    WHERE kh.tarih >= v_bas
      AND kh.tarih < v_son;

    SELECT COALESCE(SUM(tutar), 0)
    INTO v_tahsil
    FROM ODEME
    WHERE odeme_tarihi >= v_bas
      AND odeme_tarihi < v_son
      AND odeme_durumu = 'odendi';

    SELECT
        p_yil AS yil,
        p_ay AS ay,
        v_oda AS oda_sayisi,
        v_oda * v_gun AS toplam_oda_gecesi,
        v_dolu AS dolu_oda_gecesi,
        ROUND(v_dolu * 100 / NULLIF(v_oda * v_gun, 0), 2) AS doluluk_orani_yuzde,
        v_konak AS konaklama_geliri,
        v_ek AS ek_hizmet_geliri,
        v_konak + v_ek AS toplam_gelir,
        v_tahsil AS tahsil_edilen_odeme;
END$$

DELIMITER ;

SHOW PROCEDURE STATUS WHERE Db = 'otel_db';

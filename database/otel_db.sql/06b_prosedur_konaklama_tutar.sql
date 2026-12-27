USE otel_db;

DROP PROCEDURE IF EXISTS sp_konaklama_tutar;

DELIMITER $$

CREATE PROCEDURE sp_konaklama_tutar(
    IN p_konaklama_id INT,
    OUT p_oda_ucreti DECIMAL(10,2),
    OUT p_ek_hizmet DECIMAL(10,2),
    OUT p_toplam DECIMAL(10,2)
)
BEGIN
    DECLARE v_tip_id INT DEFAULT NULL;
    DECLARE v_giris DATE DEFAULT NULL;
    DECLARE v_cikis DATE DEFAULT NULL;

    SELECT
        o.oda_tipi_id,
        DATE(k.gercek_giris),
        DATE(COALESCE(k.gercek_cikis, NOW()))
    INTO
        v_tip_id,
        v_giris,
        v_cikis
    FROM KONAKLAMA k
    JOIN REZERVASYON r
        ON r.rezervasyon_id = k.rezervasyon_id
    JOIN ODA o
        ON o.oda_id = r.oda_id
    WHERE k.konaklama_id = p_konaklama_id;

    IF v_tip_id IS NULL OR v_giris IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Konaklama veya gercek giris bilgisi bulunamadi!';
    END IF;

    IF v_cikis <= v_giris THEN
        SET v_cikis = DATE_ADD(v_giris, INTERVAL 1 DAY);
    END IF;

    WITH RECURSIVE geceler AS (
        SELECT v_giris AS gece

        UNION ALL

        SELECT DATE_ADD(gece, INTERVAL 1 DAY)
        FROM geceler
        WHERE gece < DATE_SUB(v_cikis, INTERVAL 1 DAY)
    )
    SELECT COALESCE(
        SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat)),
        0
    )
    INTO p_oda_ucreti
    FROM geceler g
    JOIN ODA_TIPI t
        ON t.oda_tipi_id = v_tip_id
    LEFT JOIN SEZON_FIYATI sf
        ON sf.oda_tipi_id = t.oda_tipi_id
        AND g.gece BETWEEN sf.baslangic_tarihi
                       AND sf.bitis_tarihi;

    SELECT COALESCE(SUM(adet * uygulanan_fiyat), 0)
    INTO p_ek_hizmet
    FROM KONAKLAMA_HIZMETI
    WHERE konaklama_id = p_konaklama_id;

    SET p_toplam = p_oda_ucreti + p_ek_hizmet;

END$$

DELIMITER ;

SHOW PROCEDURE STATUS
WHERE Db = 'otel_db'
AND Name = 'sp_konaklama_tutar';
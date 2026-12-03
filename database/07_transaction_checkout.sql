USE otel_db;

DROP PROCEDURE IF EXISTS sp_checkout;

DELIMITER $$

CREATE PROCEDURE sp_checkout(
    IN p_konaklama_id INT,
    IN p_odeme_yontemi VARCHAR(10),
    IN p_personel_id INT,
    OUT p_toplam DECIMAL(10,2)
)
BEGIN
    DECLARE v_rez_id INT DEFAULT NULL;
    DECLARE v_oda_id INT;
    DECLARE v_tip_id INT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_gercek DATETIME;
    DECLARE v_konak DECIMAL(10,2) DEFAULT 0;
    DECLARE v_ek DECIMAL(10,2) DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_odeme_yontemi NOT IN ('nakit', 'kart')
       OR p_odeme_yontemi IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Gecersiz odeme yontemi!';
    END IF;

    SELECT
        k.rezervasyon_id,
        k.gercek_cikis,
        r.oda_id,
        r.giris_tarihi,
        r.cikis_tarihi,
        o.oda_tipi_id
    INTO
        v_rez_id,
        v_gercek,
        v_oda_id,
        v_giris,
        v_cikis,
        v_tip_id
    FROM KONAKLAMA k
    JOIN REZERVASYON r
        ON r.rezervasyon_id = k.rezervasyon_id
    JOIN ODA o
        ON o.oda_id = r.oda_id
    WHERE k.konaklama_id = p_konaklama_id
    FOR UPDATE;

    IF v_rez_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Konaklama bulunamadi!';
    END IF;

    IF v_gercek IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Check-out zaten yapilmis!';
    END IF;

    WITH RECURSIVE geceler AS (
        SELECT v_giris AS gece

        UNION ALL

        SELECT DATE_ADD(gece, INTERVAL 1 DAY)
        FROM geceler
        WHERE gece < DATE_SUB(v_cikis, INTERVAL 1 DAY)
    )
    SELECT COALESCE(
        SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat)), 0
    )
    INTO v_konak
    FROM geceler g
    JOIN ODA_TIPI t
        ON t.oda_tipi_id = v_tip_id
    LEFT JOIN SEZON_FIYATI sf
        ON sf.oda_tipi_id = t.oda_tipi_id
        AND g.gece BETWEEN sf.baslangic_tarihi
                       AND sf.bitis_tarihi;

    SELECT COALESCE(
        SUM(kh.adet * kh.uygulanan_fiyat), 0
    )
    INTO v_ek
    FROM KONAKLAMA_HIZMETI kh
    WHERE kh.konaklama_id = p_konaklama_id;

    SET p_toplam = v_konak + v_ek;

    UPDATE KONAKLAMA
    SET gercek_cikis = NOW(),
        personel_id = COALESCE(p_personel_id, personel_id)
    WHERE konaklama_id = p_konaklama_id;

    INSERT INTO ODEME (
        konaklama_id,
        tutar,
        odeme_yontemi,
        odeme_durumu
    )
    VALUES (
        p_konaklama_id,
        p_toplam,
        p_odeme_yontemi,
        'odendi'
    );

    UPDATE ODA
    SET durum = 'temizlikte'
    WHERE oda_id = v_oda_id;

    UPDATE REZERVASYON
    SET durum = 'tamamlandi'
    WHERE rezervasyon_id = v_rez_id;

    COMMIT;
END$$

DELIMITER ;

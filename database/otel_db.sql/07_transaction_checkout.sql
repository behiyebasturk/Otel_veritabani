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
    DECLARE v_rez_durum VARCHAR(20);
    DECLARE v_oda_id INT;
    DECLARE v_gercek DATETIME;
    DECLARE v_konak DECIMAL(10,2) DEFAULT 0;
    DECLARE v_ek DECIMAL(10,2) DEFAULT 0;
    DECLARE v_kat_gorevlisi_id INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT
        k.rezervasyon_id,
        k.gercek_cikis,
        r.oda_id,
        r.durum
    INTO
        v_rez_id,
        v_gercek,
        v_oda_id,
        v_rez_durum
    FROM KONAKLAMA k
    JOIN REZERVASYON r
        ON r.rezervasyon_id = k.rezervasyon_id
    WHERE k.konaklama_id = p_konaklama_id
    FOR UPDATE;

    IF v_rez_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Konaklama bulunamadi!';
    END IF;

    IF v_gercek IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu konaklama icin check-out zaten yapilmis!';
    END IF;

    IF v_rez_durum IN ('iptal', 'tamamlandi') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Rezervasyon durumu check-out icin uygun degil!';
    END IF;

    IF p_personel_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Islemi yapan personel bilgisi zorunludur!';
    END IF;

    IF p_odeme_yontemi IS NULL
       OR p_odeme_yontemi NOT IN ('nakit', 'kart') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Odeme yontemi nakit veya kart olmalidir!';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM ODEME
        WHERE konaklama_id = p_konaklama_id
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu konaklama icin odeme zaten kaydedilmis!';
    END IF;

    SELECT MIN(personel_id)
    INTO v_kat_gorevlisi_id
    FROM PERSONEL
    WHERE gorev = 'kat_gorevlisi';

    IF v_kat_gorevlisi_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kat gorevlisi bulunamadi!';
    END IF;

    CALL sp_konaklama_tutar(
        p_konaklama_id,
        v_konak,
        v_ek,
        p_toplam
    );

    UPDATE KONAKLAMA
    SET gercek_cikis = NOW(),
        personel_id = p_personel_id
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

    INSERT INTO TEMIZLIK_KAYDI (
        oda_id,
        personel_id,
        tarih,
        durum
    )
    VALUES (
        v_oda_id,
        v_kat_gorevlisi_id,
        CURDATE(),
        'bekliyor'
    );

    UPDATE REZERVASYON
    SET durum = 'tamamlandi'
    WHERE rezervasyon_id = v_rez_id;

    COMMIT;
END$$

DELIMITER ;

SHOW PROCEDURE STATUS
WHERE Db = 'otel_db'
AND Name = 'sp_checkout';
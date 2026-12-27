USE otel_db;

DROP TRIGGER IF EXISTS trg_checkin_kontrol;

DELIMITER $$

CREATE TRIGGER trg_checkin_kontrol
BEFORE INSERT ON KONAKLAMA
FOR EACH ROW
BEGIN
    DECLARE v_durum VARCHAR(20);
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_oda_durum VARCHAR(20);

    SELECT
        r.durum,
        r.giris_tarihi,
        r.cikis_tarihi,
        o.durum
    INTO
        v_durum,
        v_giris,
        v_cikis,
        v_oda_durum
    FROM REZERVASYON r
    JOIN ODA o
        ON o.oda_id = r.oda_id
    WHERE r.rezervasyon_id = NEW.rezervasyon_id;

    IF v_durum IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Rezervasyon bulunamadi!';
    END IF;

    IF v_durum <> 'onayli' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-in icin rezervasyon onayli olmali!';
    END IF;

    IF v_oda_durum IS NULL
       OR v_oda_durum <> 'bos' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Oda bos olmadigi icin check-in yapilamaz!';
    END IF;

    IF NEW.gercek_giris IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Gercek giris tarihi zorunludur!';
    END IF;

    IF DATE(NEW.gercek_giris) < v_giris
       OR DATE(NEW.gercek_giris) >= v_cikis THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-in tarihi rezervasyon araliginda degil!';
    END IF;

END$$

DELIMITER ;

SHOW TRIGGERS
WHERE `Trigger` = 'trg_checkin_kontrol';
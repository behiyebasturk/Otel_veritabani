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

    SELECT durum, giris_tarihi, cikis_tarihi
    INTO v_durum, v_giris, v_cikis
    FROM REZERVASYON
    WHERE rezervasyon_id = NEW.rezervasyon_id;

    IF v_durum <> 'onayli' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-in icin rezervasyon onayli olmali!';
    END IF;

    IF DATE(NEW.gercek_giris) < v_giris OR DATE(NEW.gercek_giris) >= v_cikis THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-in tarihi rezervasyon araliginda degil!';
    END IF;
END$$

DELIMITER ;

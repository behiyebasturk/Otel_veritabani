USE otel_db;

DROP TRIGGER IF EXISTS trg_rez_cakisma_ins;
DROP TRIGGER IF EXISTS trg_rez_cakisma_upd;

DELIMITER $$

CREATE TRIGGER trg_rez_cakisma_ins
BEFORE INSERT ON REZERVASYON
FOR EACH ROW
BEGIN
    DECLARE v_say INT;
    DECLARE v_kapasite INT;

  
    SELECT ot.kapasite INTO v_kapasite
    FROM ODA o
    JOIN ODA_TIPI ot ON ot.oda_tipi_id = o.oda_tipi_id
    WHERE o.oda_id = NEW.oda_id
    FOR UPDATE;

    IF NEW.kisi_sayisi > v_kapasite OR NEW.kisi_sayisi <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil!';
    END IF;

    IF NEW.durum IN ('onayli', 'beklemede') THEN
        SELECT COUNT(*) INTO v_say
        FROM REZERVASYON
        WHERE oda_id = NEW.oda_id
          AND durum IN ('onayli', 'beklemede')
          AND NEW.giris_tarihi < cikis_tarihi
          AND NEW.cikis_tarihi > giris_tarihi;

        IF v_say > 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda secilen tarihlerde zaten rezerve edilmis!';
        END IF;
    END IF;
END$$

CREATE TRIGGER trg_rez_cakisma_upd
BEFORE UPDATE ON REZERVASYON
FOR EACH ROW
BEGIN
    DECLARE v_say INT;
    DECLARE v_kapasite INT;

    SELECT ot.kapasite INTO v_kapasite
    FROM ODA o
    JOIN ODA_TIPI ot ON ot.oda_tipi_id = o.oda_tipi_id
    WHERE o.oda_id = NEW.oda_id
    FOR UPDATE;

    IF NEW.kisi_sayisi > v_kapasite OR NEW.kisi_sayisi <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil!';
    END IF;

  
    IF NEW.durum IN ('onayli', 'beklemede') THEN
        SELECT COUNT(*) INTO v_say
        FROM REZERVASYON
        WHERE oda_id = NEW.oda_id
          AND rezervasyon_id <> NEW.rezervasyon_id
          AND durum IN ('onayli', 'beklemede')
          AND NEW.giris_tarihi < cikis_tarihi
          AND NEW.cikis_tarihi > giris_tarihi;

        IF v_say > 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu oda secilen tarihlerde zaten rezerve edilmis!';
        END IF;
    END IF;
END$$

DELIMITER ;
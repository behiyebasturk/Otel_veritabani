USE otel_db;

DROP TRIGGER IF EXISTS trg_rez_cakisma_ins;
DROP TRIGGER IF EXISTS trg_rez_cakisma_upd;

DELIMITER $$

CREATE TRIGGER trg_rez_cakisma_ins
BEFORE INSERT ON REZERVASYON
FOR EACH ROW
BEGIN
    DECLARE v_say INT DEFAULT 0;
    DECLARE v_kapasite INT DEFAULT NULL;

    SELECT ot.kapasite
    INTO v_kapasite
    FROM ODA o
    JOIN ODA_TIPI ot
        ON ot.oda_tipi_id = o.oda_tipi_id
    WHERE o.oda_id = NEW.oda_id
    FOR UPDATE;  -- ayni odaya es zamanli islemler sirayla yapilir

    IF v_kapasite IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Secilen oda bulunamadi!';
    END IF;

    IF NEW.kisi_sayisi IS NULL
       OR NEW.kisi_sayisi <= 0
       OR NEW.kisi_sayisi > v_kapasite THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil!';
    END IF;

    IF NEW.giris_tarihi IS NULL
       OR NEW.cikis_tarihi IS NULL
       OR NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Giris ve cikis tarihleri gecersiz!';
    END IF;

    IF NEW.durum IN ('onayli', 'beklemede') THEN

        SELECT COUNT(*)
        INTO v_say
        FROM REZERVASYON
        WHERE oda_id = NEW.oda_id
          AND durum IN ('onayli', 'beklemede')
          AND NEW.giris_tarihi < cikis_tarihi
          AND NEW.cikis_tarihi > giris_tarihi
        FOR SHARE;

        IF v_say > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT =
                    'Bu oda secilen tarihlerde zaten rezerve edilmis!';
        END IF;

    END IF;
END$$


CREATE TRIGGER trg_rez_cakisma_upd
BEFORE UPDATE ON REZERVASYON
FOR EACH ROW
BEGIN
    DECLARE v_say INT DEFAULT 0;
    DECLARE v_kapasite INT DEFAULT NULL;

    SELECT ot.kapasite
    INTO v_kapasite
    FROM ODA o
    JOIN ODA_TIPI ot
        ON ot.oda_tipi_id = o.oda_tipi_id
    WHERE o.oda_id = NEW.oda_id
    FOR UPDATE;  -- ayni odaya es zamanli islemler sirayla yapilir

    IF v_kapasite IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Secilen oda bulunamadi!';
    END IF;

    IF NEW.kisi_sayisi IS NULL
       OR NEW.kisi_sayisi <= 0
       OR NEW.kisi_sayisi > v_kapasite THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kisi sayisi oda kapasitesine uygun degil!';
    END IF;

    IF NEW.giris_tarihi IS NULL
       OR NEW.cikis_tarihi IS NULL
       OR NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Giris ve cikis tarihleri gecersiz!';
    END IF;

    IF NEW.durum IN ('onayli', 'beklemede') THEN

        SELECT COUNT(*)
        INTO v_say
        FROM REZERVASYON
        WHERE oda_id = NEW.oda_id
          AND rezervasyon_id <> NEW.rezervasyon_id
          AND durum IN ('onayli', 'beklemede')
          AND NEW.giris_tarihi < cikis_tarihi
          AND NEW.cikis_tarihi > giris_tarihi
        FOR SHARE;

        IF v_say > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT =
                    'Bu oda secilen tarihlerde zaten rezerve edilmis!';
        END IF;

    END IF;
END$$

DELIMITER ;

SHOW TRIGGERS
WHERE `Trigger` IN (
    'trg_rez_cakisma_ins',
    'trg_rez_cakisma_upd'
);

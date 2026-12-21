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
    DECLARE v_tip_id INT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_gercek DATETIME;
    DECLARE v_konak DECIMAL(10,2) DEFAULT 0;
    DECLARE v_ek DECIMAL(10,2) DEFAULT 0;

    -- Herhangi bir SQL hatasinda veya SIGNAL durumunda tum islemleri geri al.
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Konaklama ve iliskili rezervasyon/oda satirlarini kilitle.
    SELECT
        k.rezervasyon_id,
        k.gercek_cikis,
        r.oda_id,
        r.giris_tarihi,
        r.cikis_tarihi,
        r.durum,
        o.oda_tipi_id
    INTO
        v_rez_id,
        v_gercek,
        v_oda_id,
        v_giris,
        v_cikis,
        v_rez_durum,
        v_tip_id
    FROM KONAKLAMA k
    JOIN REZERVASYON r ON r.rezervasyon_id = k.rezervasyon_id
    JOIN ODA o ON o.oda_id = r.oda_id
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

    IF EXISTS (
        SELECT 1 FROM ODEME WHERE konaklama_id = p_konaklama_id
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bu konaklama icin odeme zaten kaydedilmis!';
    END IF;

    -- Rezervasyon donemindeki her gece icin sezon fiyatini hesapla.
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
    JOIN ODA_TIPI t ON t.oda_tipi_id = v_tip_id
    LEFT JOIN SEZON_FIYATI sf
        ON sf.oda_tipi_id = t.oda_tipi_id
        AND g.gece BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi;

    -- Ek hizmetler adet x uygulanan birim fiyat olarak hesaplanir.
    SELECT COALESCE(
        SUM(kh.adet * kh.uygulanan_fiyat), 0
    )
    INTO v_ek
    FROM KONAKLAMA_HIZMETI kh
    WHERE kh.konaklama_id = p_konaklama_id;

    SET p_toplam = v_konak + v_ek;

    -- 1) Konaklamayi kapat. Trigger oda durumunu da temizlikte yapar.
    UPDATE KONAKLAMA
    SET gercek_cikis = NOW(),
        personel_id = p_personel_id
    WHERE konaklama_id = p_konaklama_id;

    -- Bilerek bu kontrolden once KONAKLAMA guncellendi.
    -- Gecersiz yontem testinde SIGNAL, yukaridaki UPDATE ve trigger etkilerini
    -- ROLLBACK ile geri aldirir; boylece gercek rollback kanitlanir.
    IF p_odeme_yontemi IS NULL
       OR p_odeme_yontemi NOT IN ('nakit', 'kart') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Odeme yontemi nakit veya kart olmalidir!';
    END IF;

    -- 2) Odemeyi kaydet.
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

    -- 3) Odayi temizlikte durumuna getir.
    UPDATE ODA
    SET durum = 'temizlikte'
    WHERE oda_id = v_oda_id;

    -- 4) Yeni bekleyen temizlik kaydi olustur.
    INSERT INTO TEMIZLIK_KAYDI (
        oda_id,
        personel_id,
        tarih,
        durum
    )
    VALUES (
        v_oda_id,
        p_personel_id,
        CURDATE(),
        'bekliyor'
    );

    -- 5) Rezervasyonu tamamlandi yap.
    UPDATE REZERVASYON
    SET durum = 'tamamlandi'
    WHERE rezervasyon_id = v_rez_id;

    COMMIT;
END$$

DELIMITER ;

-- Prosedur olusturuldu mu kontrol et.
SHOW PROCEDURE STATUS
WHERE Db = 'otel_db' AND Name = 'sp_checkout';

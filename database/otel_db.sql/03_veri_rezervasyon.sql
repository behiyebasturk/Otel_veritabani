USE otel_db;

DROP PROCEDURE IF EXISTS sp_rezervasyon_uret;

DELIMITER $$

CREATE PROCEDURE sp_rezervasyon_uret()
BEGIN
  DECLARE o          INT DEFAULT 0;   
  DECLARE r          INT;             
  DECLARE v_oda      INT;
  DECLARE v_kap      INT;
  DECLARE v_misafir  INT;
  DECLARE v_giris    DATE;
  DECLARE v_cikis    DATE;
  DECLARE v_kisi     INT;
  DECLARE v_durum    VARCHAR(20);
  DECLARE v_zar      DOUBLE;

  IF (SELECT COUNT(*) FROM REZERVASYON) = 0 THEN

    WHILE o < 20 DO

      SELECT oda_id INTO v_oda FROM ODA ORDER BY oda_id LIMIT o, 1;

      SELECT t.kapasite INTO v_kap
      FROM ODA od
      JOIN ODA_TIPI t ON od.oda_tipi_id = t.oda_tipi_id
      WHERE od.oda_id = v_oda;

      SET v_cikis = DATE_ADD('2026-06-01', INTERVAL FLOOR(RAND()*60) DAY);

      SET r = 1;
      WHILE r <= 10 DO
        SET v_giris = DATE_ADD(v_cikis, INTERVAL FLOOR(RAND()*31) DAY);     
        SET v_cikis = DATE_ADD(v_giris, INTERVAL FLOOR(RAND()*7) + 1 DAY);  
        SET v_kisi  = FLOOR(RAND()*v_kap) + 1;                               

        SELECT misafir_id INTO v_misafir FROM MISAFIR ORDER BY RAND() LIMIT 1;

        SET v_zar = RAND();
        IF v_cikis < CURDATE() THEN
          IF v_zar < 0.85 THEN SET v_durum = 'tamamlandi'; ELSE SET v_durum = 'iptal'; END IF;
        ELSEIF v_giris <= CURDATE() THEN
          SET v_durum = 'onayli';
        ELSE
          IF v_zar < 0.70 THEN SET v_durum = 'onayli'; ELSEIF v_zar < 0.90 THEN SET v_durum = 'beklemede'; ELSE SET v_durum = 'iptal'; END IF;
        END IF;

        INSERT INTO REZERVASYON
          (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
        VALUES
          (v_misafir, v_oda, v_giris, v_cikis, v_kisi, v_durum,
           DATE_SUB(v_giris, INTERVAL FLOOR(RAND()*30) + 1 DAY));

        SET r = r + 1;
      END WHILE;

      SET o = o + 1;
    END WHILE;

  END IF;
END$$

DELIMITER ;

CALL sp_rezervasyon_uret();

SELECT COUNT(*) AS toplam FROM REZERVASYON;                      
SELECT durum, COUNT(*) FROM REZERVASYON GROUP BY durum;           
SELECT MIN(giris_tarihi), MAX(cikis_tarihi) FROM REZERVASYON;     

USE otel_db;   -- bir kez çalışmalı

UPDATE KONAKLAMA_HIZMETI kh
JOIN EK_HIZMET h
    ON h.ek_hizmet_id = kh.ek_hizmet_id
SET kh.uygulanan_fiyat = h.birim_fiyat
WHERE kh.konaklama_hizmeti_id > 0
  AND kh.adet > 1
  AND kh.uygulanan_fiyat = h.birim_fiyat * kh.adet;
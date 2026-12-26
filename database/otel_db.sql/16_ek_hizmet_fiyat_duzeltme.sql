-- BIR KEZ calistirin: eski kodla toplam fiyat olarak kaydedilmis ek hizmetleri birim fiyata cevirir.
USE otel_db;

UPDATE KONAKLAMA_HIZMETI kh
JOIN EK_HIZMET h ON h.ek_hizmet_id = kh.ek_hizmet_id
SET kh.uygulanan_fiyat = h.birim_fiyat
WHERE kh.adet > 1
  AND kh.uygulanan_fiyat = h.birim_fiyat * kh.adet;

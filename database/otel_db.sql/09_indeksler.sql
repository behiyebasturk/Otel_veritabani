
USE otel_db;

CREATE INDEX idx_rez_tarih
    ON REZERVASYON (giris_tarihi, cikis_tarihi);
CREATE INDEX idx_rez_oda_tarih
    ON REZERVASYON (oda_id, giris_tarihi, cikis_tarihi);
CREATE INDEX idx_odeme_tarih
    ON ODEME (odeme_tarihi);
CREATE INDEX idx_kh_tarih
    ON KONAKLAMA_HIZMETI (tarih);

# Veritabanı Test Senaryoları (T01–T16)

`otel_db` veritabanı üzerinde tetikleyici (trigger), saklı yordam (stored procedure), işlem yönetimi (transaction/locking) ve görünüm (view) doğrulamaları tamamlanmıştır.

| Kod | Senaryo | Beklenen Sonuç | Durum |
| :--- | :--- | :--- | :---: |
| **T01** | Çakışan tarihli rezervasyon (`05_test_trigger.sql`) | `Error 1644`: Bu oda seçilen tarihlerde zaten rezerve edilmiş! | ✅ Geçti |
| **T02** | Bitişik tarihli rezervasyon (`05_test_trigger.sql`) | Kayıt başarıyla eklenir | ✅ Geçti |
| **T03** | Eş zamanlı rezervasyon (Transaction + `FOR UPDATE`) | İkinci oturum kilit bekler, `COMMIT` sonrası `Error 1644` ile reddedilir | ✅ Geçti |
| **T04** | Oda kapasitesini aşan rezervasyon (9 kişi) | `Error 1644`: Kişi sayısı oda kapasitesine uygun değil! | ✅ Geçti |
| **T05** | İptal edilmiş rezervasyona check-in denemesi | `Error 1644`: Check-in için rezervasyon onaylı olmalı! | ✅ Geçti |
| **T06** | Geçerli rezervasyon, check-in ve 2 adet kahvaltı ekleme | Kayıtlar eklenir, 503 numaralı oda `dolu` olur | ✅ Geçti |
| **T07** | `sp_konaklama_tutar` toplam ücret hesabı | `7600.00` (oda) + `500.00` (ek hizmet) = `8100.00 TL` | ✅ Geçti |
| **T08** | Geçersiz ödeme yöntemi (`cek`) ile check-out (`ROLLBACK`) | `Error 1644` hatası; `gercek_cikis = NULL`, oda `dolu`, ödeme sayısı `0` | ✅ Geçti |
| **T09** | Geçerli ödeme yöntemi (`kart`) ile check-out | Ödeme alınır (`8100.00 TL`), oda `temizlikte` olur | ✅ Geçti |
| **T10** | `ISLEM_LOG` denetim izi kontrolü | `REZERVASYON` ve `ODEME` işlemleri eksiksiz loglanır | ✅ Geçti |
| **T11** | Aynı konaklamaya ikinci kez check-out denemesi | `Error 1644`: Bu konaklama için check-out zaten yapılmış! | ✅ Geçti |
| **T12** | `sp_bos_oda_listesi` ters tarih aralığı | `Error 1644`: Çıkış tarihi giriş tarihinden sonra olmalı! | ✅ Geçti |
| **T13** | `sp_bos_oda_listesi` (`deluxe`, 2 kişi) | 6 uygun oda listelenir | ✅ Geçti |
| **T14** | `sp_aylik_rapor(2026, 8)` aylık doluluk ve gelir raporu | 1 satır özet rapor döner | ✅ Geçti |
| **T15** | `vw_oda_durum` görünümü | 21 odanın güncel durum ve bilgileri listelenir | ✅ Geçti |
| **T16** | `vw_bugun_giris_cikis` görünümü | Bugünün giriş/çıkış listesi (1 satır) döner | ✅ Geçti |
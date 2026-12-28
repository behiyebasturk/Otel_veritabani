# TURKUAZ HOTEL
## Veritabanı Projesi Raporu

**Karadeniz Teknik Üniversitesi – Yazılım Mühendisliği**  
**Proje Grubu:** Behiye Baştürk – Hayrunnisa Sancar  
**Yıl:** 2026

---

# 1. Proje Tanımı ve Amaç

Turkuaz Hotel, otel işletmesinin oda, misafir, rezervasyon, konaklama, ödeme, ek hizmet ve personel süreçlerini yönetmek amacıyla geliştirilen bir veritabanı ve web uygulamasıdır. Projede ilişkisel veritabanı tasarımı ile birlikte REST API ve kullanıcı arayüzü geliştirilmiştir.

Sistemde misafirler oda türlerini inceleyebilir, uygun oda arayabilir ve rezervasyon süreçlerini yürütebilir. Resepsiyon personeli rezervasyon onayı, check-in, check-out, ek hizmet ve temizlik işlemlerini gerçekleştirir. Yönetici rolü ise yönetimsel kayıtlar ve raporlar üzerinde işlem yapar.

# 2. Kullanılan Teknolojiler ve Proje Dosyaları

| Bileşen | Kullanılan teknoloji / içerik |
|---|---|
| Veritabanı | MySQL |
| Backend | Java ve Spring Boot |
| Frontend | HTML, CSS ve JavaScript |
| API testleri | Postman |
| Sürüm kontrolü | Git ve GitHub |
| Proje deposu | [Otel_veritabani – GitHub](https://github.com/behiyebasturk/Otel_veritabani) |

Proje deposunda veritabanı tablolarını ve nesnelerini oluşturan SQL betikleri, test ve örnek veri betikleri, backend kaynak kodları, frontend dosyaları ve Postman koleksiyonu bulunmaktadır.

> **Proje tanıtım videosu:** [YouTube üzerinden izleyin](https://youtu.be/8b-zksyJ5Ak) – https://youtu.be/8b-zksyJ5Ak

# 3. Veritabanı Tasarımı ve Normalizasyon

Veritabanı; oda tipi, oda, sezon fiyatı, misafir, kullanıcı, personel, rezervasyon, konaklama, ek hizmet, konaklama hizmeti, ödeme, temizlik kaydı ve işlem logu tablolarından oluşmaktadır. Tablolar arasındaki ilişkiler birincil anahtarlar ve yabancı anahtarlar aracılığıyla kurulmuştur.

## 3.1. Tablolar ve Görevleri

| Tablo | Görevi |
|---|---|
| `ODA_TIPI` | Standart, deluxe ve suit gibi oda tiplerini ve tip özelliklerini tutar. |
| `ODA` | Oda numarası, kat, oda tipi ve oda durumunu tutar. |
| `SEZON_FIYATI` | Oda tipine ve tarih aralığına göre gecelik fiyatları tutar. |
| `MISAFIR` | Misafirlerin kimlik ve iletişim bilgilerini tutar. |
| `KULLANICI` | Sisteme giriş bilgilerini ve kullanıcı rollerini tutar. |
| `PERSONEL` | Resepsiyon, yönetici ve diğer personel bilgilerini tutar. |
| `REZERVASYON` | Misafir, oda, giriş-çıkış tarihleri, kişi sayısı ve rezervasyon durumunu tutar. |
| `KONAKLAMA` | Rezervasyona bağlı gerçek giriş ve çıkış bilgilerini tutar. |
| `EK_HIZMET` | Kahvaltı, spa, otopark gibi hizmet tanımlarını tutar. |
| `KONAKLAMA_HIZMETI` | Konaklamada alınan hizmetin adedini ve uygulanan birim fiyatı tutar. |
| `ODEME` | Konaklama ödemesinin tutar, yöntem, tarih ve durum bilgilerini tutar. |
| `TEMIZLIK_KAYDI` | Oda temizliği, sorumlu personel ve temizlik durumunu tutar. |
| `ISLEM_LOG` | İzlenen tablolardaki işlem geçmişini tutar. |

Tasarımda farklı varlıklara ait bilgiler ayrı tablolarda tutulmuştur. Örneğin oda tipi bilgileri `ODA_TIPI` tablosunda, oda bilgileri `ODA` tablosunda; hizmet tanımları `EK_HIZMET` tablosunda, konaklamada alınan hizmetlerin miktar ve fiyat bilgileri `KONAKLAMA_HIZMETI` tablosundadır. Bu ayrım tekrarları ve güncelleme anomalilerini azaltmayı amaçlar.

Tasarım 3NF'e uygundur: her sütun tek değer tutar (1NF), tablolar tek sütunlu birincil anahtar kullandığı için kısmi bağımlılık yoktur (2NF) ve anahtar olmayan sütunlar başka bir anahtar olmayan sütuna bağlı değildir (3NF). `KONAKLAMA_HIZMETI.uygulanan_fiyat`, hizmetin alındığı andaki fiyatı sakladığı için tekrar sayılmaz.

![Turkuaz Hotel veritabanının ER diyagramı](images/image1.png)

*Şekil 1. Turkuaz Hotel veritabanının ER diyagramı.*

# 4. Örnek Veri ve Temel İş Kuralları

Proje gereksinimi en az 20 oda, 50 misafir ve 200 rezervasyondur. SQL betikleri sırasıyla çalıştırıldığında veritabanında 20 oda, 51 misafir (50 üretilen ve 1 test hesabı) ve 200 rezervasyon oluşur. Uygulama üzerinden yapılan kayıt ve rezervasyonlarla bu sayılar artar.

## 4.1. Temel İş Kuralları

- Aynı oda için tarihleri çakışan onaylı veya beklemedeki rezervasyonlar veritabanı seviyesinde engellenir. Eş zamanlı isteklerde oda satırı `FOR UPDATE` ile kilitlenir.
- Check-in yalnızca onaylı ve tarih/oda koşulları uygun rezervasyonlarda yapılabilir.
- Check-in sonrasında oda durumu `dolu` olarak güncellenir.
- Check-out sonrasında oda durumu `temizlikte` olarak güncellenir.
- Check-out sırasında konaklama, ödeme ve ilgili durum güncellemeleri tek transaction içinde yürütülür.
- İşlem adımlarından biri başarısız olursa `ROLLBACK` ile değişiklikler geri alınır.

# 5. Uygulama Ekran Görüntüleri

## 5.1. Misafir Ana Sayfası

![Turkuaz Hotel misafir ana sayfası](images/image5.png)

*Şekil 2. Turkuaz Hotel misafir ana sayfası.*

## 5.2. Resepsiyon Paneli

![Resepsiyon panelinin üst bölümü](images/image6.png)

*Şekil 3. Resepsiyon panelinin üst bölümü.*

![Resepsiyon panelinin alt bölümü](images/image7.png)

*Şekil 4. Resepsiyon panelinin alt bölümü; check-in/check-out, ek hizmet ve temizlik alanları.*

Resepsiyon paneli günlük operasyonların ve konaklama işlemlerinin yürütülmesi için kullanılmaktadır.

# 6. İndeksleme ve Performans Analizi

İndeks performansını karşılaştırmak için gerçek `REZERVASYON` tablosundan ayrı olarak 204.800 kayıt içeren `REZ_PERF` test tablosu kullanılmıştır. İndeksli ve indekssiz sorgularda aynı filtre koşulları (`oda_id = 5` ve 2026 Ağustos ayı giriş tarihi aralığı) kullanılmış; her iki sorgu da 28 satır döndürmüştür.

## 6.1. Sorgu Performansı Karşılaştırması

| Sorgu türü | Erişim planı | `EXPLAIN ANALYZE` süresi | Dönen satır |
|---|---|---:|---:|
| İndekssiz | Table scan + Filter | yaklaşık 50,6 ms | 28 |
| İndeksli | Index range scan | yaklaşık 0,228 ms | 28 |

İndekssiz sorguda MySQL tabloyu tarayarak koşulları filtrelemiştir. İndeksli sorguda `(oda_id, giris_tarihi)` alanları üzerinde tanımlı `idx_perf_oda_giris` bileşik indeksi kullanılmıştır. Bu çalıştırmada indeksli erişim planının ölçülen süresi daha düşük çıkmıştır.

Ölçümler 204.800 kayıtlı test tablosu ve belirtilen filtreler için geçerlidir. Donanım, veri dağılımı ve önbellek koşulları süreleri değiştirebilir.

## 6.2. Gerçek Tablolardaki İndeksler

Gerçek tablolardaki indeksler arasında şunlar bulunmaktadır:

- **ODA:** Birincil anahtar `oda_id`, `oda_no` üzerinde benzersiz indeks ve `oda_tipi_id` üzerinde indeks.
- **REZERVASYON:** Birincil anahtar `rezervasyon_id`, `misafir_id` indeksi, `idx_rez_tarih` ve `idx_rez_oda_tarih`.

![İndekssiz EXPLAIN ANALYZE çıktısı](images/image10.png)

*Şekil 5. İndekssiz EXPLAIN ANALYZE çıktısı – REZ_PERF tablosunda Table scan ve Filter (204.800 satır, 28 sonuç).*

![İndeksli EXPLAIN ANALYZE çıktısı](images/image8.png)

*Şekil 6. İndeksli EXPLAIN ANALYZE çıktısı – Index range scan (actual time: 0.224–0.228 ms).*

# 7. Trigger Yapısı

Projede 11 trigger tanımı bulunmaktadır. Trigger'lar rezervasyon tarih çakışmalarını denetlemek, check-in/check-out sonrasında oda durumunu güncellemek ve rezervasyon/ödeme işlemlerini `ISLEM_LOG` tablosuna kaydetmek için kullanılır.

## 7.1. Trigger Listesi

| Trigger | Tablo / zamanlama | Görevi |
|---|---|---|
| `trg_rez_cakisma_ins` | REZERVASYON / BEFORE INSERT | Yeni rezervasyonda tarih çakışmasını engeller. |
| `trg_rez_cakisma_upd` | REZERVASYON / BEFORE UPDATE | Güncellemede tarih çakışmasını engeller. |
| `trg_rez_log_ins` | REZERVASYON / AFTER INSERT | Yeni rezervasyonu loglar. |
| `trg_rez_log_upd` | REZERVASYON / AFTER UPDATE | Rezervasyon değişikliğini loglar. |
| `trg_rez_log_del` | REZERVASYON / AFTER DELETE | Silinen rezervasyonu loglar. |
| `trg_odeme_log_ins` | ODEME / AFTER INSERT | Yeni ödemeyi loglar. |
| `trg_odeme_log_upd` | ODEME / AFTER UPDATE | Ödeme değişikliğini loglar. |
| `trg_odeme_log_del` | ODEME / AFTER DELETE | Silinen ödemeyi loglar. |
| `trg_checkin_kontrol` | KONAKLAMA / BEFORE INSERT | Check-in öncesinde rezervasyon ve oda koşullarını kontrol eder. |
| `trg_checkin_oda_dolu` | KONAKLAMA / AFTER INSERT | Yeni konaklama kaydında odayı dolu yapar. |
| `trg_checkout_oda_temizlikte` | KONAKLAMA / AFTER UPDATE | Gerçek çıkış kaydedildiğinde odayı temizlikte yapar. |

## 7.2. Trigger İşleyişi

Rezervasyon çakışma trigger'ı, aynı oda için tarih aralıklarının kesişip kesişmediğini kontrol eder. Çakışma saptandığında `SQLSTATE 45000` ile işlem reddedilir. Test sırasında aynı oda ve aynı tarih aralığı için yapılan rezervasyon ekleme girişimi “Bu oda secilen tarihlerde zaten rezerve edilmis!” hatasıyla engellenmiştir.

`KONAKLAMA` tablosundaki check-in trigger'ları, rezervasyonun onaylı olmasını ve tarih/oda koşullarını kontrol eder. Başarılı check-in sonrasında oda durumu `dolu` yapılır. Check-out güncellemesi sonrasında oda `temizlikte` durumuna geçirilir.

# 8. Stored Procedure ve View Yapısı

## 8.1. Stored Procedure Listesi

Projede altı stored procedure bulunmaktadır:

| Stored procedure | Görevi |
|---|---|
| `sp_misafir_uret` | Test amacıyla misafir verisi üretir. |
| `sp_rezervasyon_uret` | Test amacıyla rezervasyon verisi üretir. |
| `sp_bos_oda_listesi` | Tarih aralığı ve oda koşullarına göre uygun odaları listeler. |
| `sp_aylik_rapor` | Aylık doluluk ve gelir bilgilerini üretir. |
| `sp_konaklama_tutar` | Konaklama ve ek hizmet tutarını hesaplar. |
| `sp_checkout` | Check-out işlemini transaction içinde tamamlar. |

## 8.2. View Listesi

Projede iki view bulunmaktadır:

| View | Görevi |
|---|---|
| `vw_bugun_giris_cikis` | Günlük giriş ve çıkış kayıtlarını listeler. |
| `vw_oda_durum` | Oda durumunu ve temizlik bilgilerini sunar. |

Stored procedure ve view işlevleri yalnızca ORM üzerinden tablo okumakla sınırlı bırakılmamış, backend API uç noktaları üzerinden de sunulmuştur. Postman testlerinde ilgili başarılı isteklerde HTTP 200 OK yanıtları alınmıştır.

![Günlük giriş-çıkış view'ının Postman yanıtı](images/image4.png)

*Şekil 7. Günlük giriş-çıkış view'ının Postman yanıtı.*

> **Görsel açıklaması:** Bu Postman yanıtı önceki bir test anında alınmıştır ve 24.12.2026 tarihli kayıtları göstermektedir (yanıttaki `2026-12-23T21:00:00Z`, Türkiye saatiyle 24.12.2026 00:00'dır). Resepsiyon paneli ekran görüntüsü ise 28.12.2026 tarihinde alınmıştır. Görseller farklı test zamanlarına ait olduğundan günlük kayıtların farklı görünmesi beklenebilir.

![Oda durum view'ının Postman yanıtı](images/image3.png)

*Şekil 8. Oda durum view'ının Postman yanıtı.*

![sp_bos_oda_listesi prosedürünün Postman API yanıtı](images/image2.png)

*Şekil 9. `sp_bos_oda_listesi` prosedürünün Postman API yanıtı.*

# 9. API, Backend Mimarisi ve Güvenlik

Backend Java ve Spring Boot ile geliştirilmiştir. Uygulamada Controller, Service, Repository, Entity, DTO ve Security katmanları bulunmaktadır.

| Katman | Görevi |
|---|---|
| Controller | HTTP isteklerini karşılar. |
| Service | İş kurallarını yürütür. |
| Repository | Veri erişimini sağlar. |
| Entity | Veritabanı varlıklarını temsil eder. |
| DTO | İstek ve yanıt verilerini taşır. |
| Security | Kimlik doğrulama ve yetkilendirme işlemlerini yürütür. |

## 9.1. Kimlik Doğrulama ve Yetkilendirme

Kimlik doğrulama JWT ile sağlanır. Başarılı girişten sonra istemciye token verilir. Sonraki isteklerde token, `Authorization` başlığında Bearer biçiminde gönderilir.

`JwtFilter` token'ı doğrular ve rol bilgisini güvenlik bağlamına aktarır. `SecurityConfig`, yönetici, resepsiyon ve misafir uç noktalarını rol bazında sınırlar.

## 9.2. API ve Güvenlik Testleri

| Test | Beklenen / alınan sonuç |
|---|---|
| Başarılı yönetici, resepsiyon ve misafir girişi | Başarılı |
| Hatalı şifre ile giriş | 401 Unauthorized |
| Tokensiz yönetici uç noktasına erişim | 401 Unauthorized |
| Yetkisiz rol ile yönetici/resepsiyon uç noktasına erişim | 403 Forbidden |
| Aynı oda numarasıyla oda ekleme | 409 Conflict |
| Geçersiz oda tipiyle oda ekleme | 400 Bad Request |
| Eksik alanla kayıt | 400 Bad Request |
| Kullanılmış kullanıcı adıyla kayıt | 409 Conflict |

Postman koleksiyonunda oda listeleme, rezervasyon oluşturma ve onaylama, check-in/check-out, ek hizmet, ödeme, temizlik, prosedür ve view uç noktaları test edilmiştir. Önceki test raporunda bu işlemlerin başarılı senaryoları ile hata ve rol kontrolleri kayıt altına alınmıştır.

# 10. Test Senaryoları ve Sonuçları

Projenin temel işlevleri, veritabanı işlemleri ve API uç noktaları farklı senaryolarla test edilmiştir. Test sonuçları aşağıda gruplandırılmıştır.

## 10.1. Rezervasyon ve Konaklama Testleri

| Test senaryosu | Sonuç |
|---|---|
| Oda listeleme ve rezervasyon oluşturma | **Başarılı** |
| Rezervasyon onaylama | **Başarılı** |
| Check-in | **Başarılı.** Oda durumu `dolu` olarak güncellendi. |
| Çakışan rezervasyon oluşturma | **Engellendi.** Trigger işlemi `SQLSTATE 45000` ile durdurdu. |

## 10.2. Ek Hizmet ve Ödeme Testi – Önceki SQL Senaryosu

| İşlem | Test sonucu |
|---|---:|
| 2 kahvaltı için ek hizmet tutarı | 500 TL |
| Konaklama bedeli | 3.800 TL |
| **Toplam tutar** | **4.300 TL** |
| Ödeme yöntemi | Kart |
| Ödeme işlemi | **Başarılı** |

## 10.3. Check-out ve ROLLBACK Testleri

| Test senaryosu | Sonuç |
|---|---|
| Geçersiz ödeme yöntemiyle check-out | Beklenen hata oluştu. |
| Başarısız işlem sonrası konaklama kontrolü | Konaklama açık kaldı. |
| Başarısız işlem sonrası ödeme kontrolü | Ödeme kaydı oluşturulmadı. |
| ROLLBACK kontrolü | **Doğrulandı.** |
| Geçerli ödeme yöntemiyle check-out | **Başarılı.** Güncel API testinde konaklama 263 ve rezervasyon 60 kullanıldı. |

## 10.4. Güncel API Ödeme Testi

| Alan | Sonuç |
|---|---|
| Ödeme kaydı | 258 |
| Tutar | 1.200 TL |
| Ödeme yöntemi | Nakit |
| Ödeme durumu | `odendi` |

Check-out sonrasında rezervasyon durumu `tamamlandi`, oda durumu ise `temizlikte` olarak güncellenmiştir.

## 10.5. View ve Aylık Rapor API Testleri

| Test edilen bileşen | Sonuç |
|---|---|
| `vw_oda_durum` | HTTP 200 OK |
| `vw_bugun_giris_cikis` | HTTP 200 OK |
| Eylül 2026 aylık rapor API testi | Başarılı |

### Eylül 2026 Aylık Rapor Sonuçları

| Rapor alanı | API sonucu |
|---|---:|
| Oda sayısı | 20 |
| Toplam oda gecesi | 600 |
| Dolu oda gecesi | 110 |
| Doluluk oranı | %18,33 |
| Konaklama geliri | 356.300,00 TL |
| Ek hizmet geliri | 5.650,00 TL |
| **Toplam gelir** | **361.950,00 TL** |
| Tahsil edilen ödeme | 351.750,00 TL |

> **Test senaryoları hakkında not:** Önceki SQL testindeki 4.300 TL tutarlı kart ödemesi ile güncel API testindeki 1.200 TL tutarlı nakit ödeme farklı test senaryolarına aittir. Aynı işlemmiş gibi değerlendirilmemelidir.

# 11. Transaction ve ROLLBACK

`sp_checkout` prosedürü check-out sürecini tek transaction içinde yürütür. İşlem kapsamında açık konaklama kontrol edilir, ödeme yöntemi doğrulanır, konaklama tutarı ve ek hizmetler hesaplanır, konaklama kapatılır, ödeme kaydı oluşturulur ve ilgili rezervasyon/oda durumları güncellenir. İşlem başarılı olduğunda `COMMIT` uygulanır.

Hata oluştuğunda `EXIT HANDLER` ile `ROLLBACK` çalıştırılır ve hata yeniden iletilir.

## 11.1. Başarısız Check-out Testi

Testte geçersiz ödeme yöntemi olarak `cek` gönderilmiştir. Postman 400 Bad Request yanıtı vermiştir. Ardından veritabanı kontrolünde konaklama 263 için gerçek çıkış zamanının `NULL` kaldığı ve ödeme kaydı oluşmadığı görülmüştür.

Bu sonuç, başarısız check-out sırasında işlem bütünlüğünün korunduğunu göstermektedir.

## 11.2. Başarılı Check-out Testi

Ayrı bir başarılı API testinde rezervasyon 60'a bağlı konaklama 263 kapatılmıştır.

| Alan | Kaydedilen değer |
|---|---|
| Gerçek giriş zamanı | 28.12.2026 02:19:38 |
| Gerçek çıkış zamanı | 28.12.2026 02:26:20 |
| Ödeme kaydı | 258 |
| Ödeme tutarı | 1.200,00 TL |
| Ödeme yöntemi | Nakit |
| Ödeme durumu | `odendi` |
| Rezervasyon durumu | `tamamlandi` |
| Oda durumu | `temizlikte` |

`TEMIZLIK_KAYDI` tablosunda da yeni bekleyen temizlik kaydı görülmüştür.

`ISLEM_LOG` tablosunda ödeme ekleme ve rezervasyon güncelleme kayıtları doğrulanmıştır. Bu kayıtlar ödeme ve rezervasyon log trigger'larının çalıştığını desteklemektedir.

# 12. Sonuç ve Değerlendirme

Turkuaz Hotel projesinde otel rezervasyon ve konaklama süreçleri için ilişkisel veritabanı, Spring Boot tabanlı REST API ve kullanıcı arayüzleri geliştirilmiştir. Veritabanında tablolar, ilişkiler, trigger'lar, stored procedure'ler, view'lar, transaction ve indeksler kullanılmıştır.

API uç noktaları Postman ile test edilmiş; rol bazlı erişim, rezervasyon çakışması, check-in, ek hizmet, ödeme ve check-out senaryoları kontrol edilmiştir.

Başarısız check-out senaryosunda ödeme kaydının oluşmaması ve konaklamanın açık kalması ROLLBACK davranışını doğrulamıştır. Başarılı check-out senaryosunda ödeme, rezervasyon, oda ve temizlik kayıtlarının beklenen yönde güncellenmesi kontrol edilmiştir. İndeks performansı ayrı bir test tablosunda `EXPLAIN ANALYZE` ile karşılaştırılmıştır.

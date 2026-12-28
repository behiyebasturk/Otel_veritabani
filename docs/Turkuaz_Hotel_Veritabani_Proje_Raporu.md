TURKUAZ HOTEL

VERİTABANI PROJESİ RAPORU

Karadeniz Teknik Üniversitesi Yazılım Mühendisliği

Proje Grubu Behiye Baştürk Hayrunnisa Sancar

2026

# 1. Proje Tanımı ve Amaç

Turkuaz Hotel, otel işletmesinin oda, misafir, rezervasyon, konaklama,
ödeme, ek hizmet ve personel süreçlerini yönetmek amacıyla geliştirilen
bir veritabanı ve web uygulamasıdır. Projede ilişkisel veritabanı
tasarımı ile birlikte REST API ve kullanıcı arayüzü geliştirilmiştir.

Sistemde misafirler oda türlerini inceleyebilir, uygun oda arayabilir ve
rezervasyon süreçlerini yürütebilir. Resepsiyon personeli rezervasyon
onayı, check-in, check-out, ek hizmet ve temizlik işlemlerini
gerçekleştirir. Yönetici rolü ise yönetimsel kayıtlar ve raporlar
üzerinde işlem yapar.

# 2. Kullanılan Teknolojiler ve Proje Dosyaları

  Bileşen          Kullanılan teknoloji / içerik
  ---------------- --------------------------------------------------
  Veritabanı       MySQL
  Backend          Java ve Spring Boot
  Frontend         HTML, CSS ve JavaScript
  API testleri     Postman
  Sürüm kontrolü   Git ve GitHub
  Proje deposu     https://github.com/behiyebasturk/Otel_veritabani

Proje deposunda veritabanı tablolarını ve nesnelerini oluşturan SQL
betikleri, test ve örnek veri betikleri, backend kaynak kodları,
frontend dosyaları ve Postman koleksiyonu bulunmaktadır.

Proje tanıtım videosu bağlantısı, video çekimi tamamlandıktan sonra
teslim öncesinde bu rapora eklenecektir.

# 3. Veritabanı Tasarımı ve Normalizasyon

Veritabanı; oda tipi, oda, sezon fiyatı, misafir, kullanıcı, personel,
rezervasyon, konaklama, ek hizmet, konaklama hizmeti, ödeme, temizlik
kaydı ve işlem logu tablolarından oluşmaktadır. Tablolar arasındaki
ilişkiler birincil anahtarlar ve yabancı anahtarlar aracılığıyla
kurulmuştur.

  -----------------------------------------------------------------------
  Tablo                               Görevi
  ----------------------------------- -----------------------------------
  ODA_TIPI                            Standart, deluxe ve suit gibi oda
                                      tiplerini ve tip özelliklerini
                                      tutar.

  ODA                                 Oda numarası, kat, oda tipi ve oda
                                      durumunu tutar.

  SEZON_FIYATI                        Oda tipine ve tarih aralığına göre
                                      gecelik fiyatları tutar.

  MISAFIR                             Misafirlerin kimlik ve iletişim
                                      bilgilerini tutar.

  KULLANICI                           Sisteme giriş bilgilerini ve
                                      kullanıcı rollerini tutar.

  PERSONEL                            Resepsiyon, yönetici ve diğer
                                      personel bilgilerini tutar.

  REZERVASYON                         Misafir, oda, giriş-çıkış
                                      tarihleri, kişi sayısı ve
                                      rezervasyon durumunu tutar.

  KONAKLAMA                           Rezervasyona bağlı gerçek giriş ve
                                      çıkış bilgilerini tutar.

  EK_HIZMET                           Kahvaltı, spa, otopark gibi hizmet
                                      tanımlarını tutar.

  KONAKLAMA_HIZMETI                   Konaklamada alınan hizmetin adedini
                                      ve uygulanan birim fiyatı tutar.

  ODEME                               Konaklama ödemesinin tutar, yöntem,
                                      tarih ve durum bilgilerini tutar.

  TEMIZLIK_KAYDI                      Oda temizliği, sorumlu personel ve
                                      temizlik durumunu tutar.

  ISLEM_LOG                           İzlenen tablolardaki işlem
                                      geçmişini tutar.
  -----------------------------------------------------------------------

Tasarımda farklı varlıklara ait bilgiler ayrı tablolarda tutulmuştur.
Örneğin oda tipi bilgileri ODA_TIPI tablosunda, oda bilgileri ODA
tablosunda; hizmet tanımları EK_HIZMET tablosunda, konaklamada alınan
hizmetlerin miktar ve fiyat bilgileri KONAKLAMA_HIZMETI tablosundadır.
Bu ayrım tekrarları ve güncelleme anomalilerini azaltmayı amaçlar.
Tasarım 3NF hedefi gözetilerek oluşturulmuştur; kesin normal form
doğrulaması fonksiyonel bağımlılıkların tamamının incelenmesini
gerektirir.

![Rapor görseli](images/image1.png)

Şekil 1. Turkuaz Hotel veritabanının ER diyagramı.

# 4. Örnek Veri ve Temel İş Kuralları

Proje test verisinde en az 20 oda, 50 misafir ve 200 rezervasyon
gereksinimi hedeflenmiştir. Daha önce alınan veritabanı sayım
sonuçlarında 20 oda, 52 misafir ve 200 rezervasyon bulunduğu
bildirilmiştir. Bu sayılar proje test verisinin ilgili kontrol anındaki
durumunu göstermektedir.

Sistemin temel iş kuralları:

-   Aynı oda için tarihleri çakışan ve iptal edilmemiş rezervasyonlar
    veritabanı seviyesinde engellenir.

-   Check-in yalnızca onaylı ve tarih/oda koşulları uygun
    rezervasyonlarda yapılabilir.

-   Check-in sonrasında oda durumu dolu olarak güncellenir.

-   Check-out sonrasında oda durumu temizlikte olarak güncellenir.

-   Check-out sırasında konaklama, ödeme ve ilgili durum güncellemeleri
    tek transaction içinde yürütülür.

-   İşlem adımlarından biri başarısız olursa ROLLBACK ile değişiklikler
    geri alınır.

# 5. Ekran Görüntüleri

5.1. Misafir ana sayfası

![Rapor görseli](images/image5.png)

Şekil 2. Turkuaz Hotel misafir ana sayfası.

5.2. Resepsiyon paneli

![Rapor görseli](images/image6.png)

Şekil 3. Resepsiyon panelinin üst bölümü.

![Rapor görseli](images/image7.png)

Şekil 4. Resepsiyon panelinin alt bölümü; check-in/check-out, ek hizmet
ve temizlik alanları.

Resepsiyon paneli günlük operasyonların ve konaklama işlemlerinin
yürütülmesi için kullanılmaktadır.

# 6. İndeksleme ve Performans Analizi

İndeks performansını karşılaştırmak için gerçek REZERVASYON tablosundan
ayrı olarak 204.800 kayıt içeren REZ_PERF test tablosu kullanılmıştır.
İndeksli ve indekssiz sorgularda aynı filtre koşulları (oda_id = 5 ve
2026 Ağustos ayı giriş tarihi aralığı) kullanılmış; her iki sorgu da 28
satır döndürmüştür.

  Sorgu       Erişim planı          EXPLAIN ANALYZE süresi   Dönen satır
  ----------- --------------------- ------------------------ -------------
  İndekssiz   Table scan + Filter   1.58--40.8 ms            28
  İndeksli    Index range scan      0.224--0.228 ms          28

İndekssiz sorguda MySQL tabloyu tarayarak koşulları filtrelemiştir.
İndeksli sorguda (oda_id, giris_tarihi) alanları üzerinde tanımlı
idx_perf_oda_giris bileşik indeksi kullanılmıştır. Bu çalıştırmada
indeksli erişim planının ölçülen süresi daha düşük çıkmıştır. Ölçümler
204.800 kayıtlı test tablosu ve belirtilen filtreler için geçerlidir;
donanım, veri dağılımı ve önbellek koşulları süreleri değiştirebilir.

Gerçek tablolardaki indeksler arasında ODA tablosunda birincil anahtar
oda_id, oda_no üzerinde benzersiz indeks ve oda_tipi_id üzerinde indeks;
REZERVASYON tablosunda birincil anahtar rezervasyon_id, misafir_id
indeksi, idx_rez_tarih ve idx_rez_oda_tarih bulunmaktadır.

![Rapor görseli](images/image10.png)

Şekil 5. İndekssiz EXPLAIN ANALYZE çıktısı -- REZ_PERF tablosunda Table
scan ve Filter (204.800 satır, 28 sonuç).

![Rapor görseli](images/image8.png)

Şekil 6. İndeksli EXPLAIN ANALYZE çıktısı -- Index range scan (actual
time: 0.224--0.228 ms).

# 7. Trigger Yapısı

Projede 11 trigger tanımı bulunmaktadır. Trigger'lar rezervasyon tarih
çakışmalarını denetlemek, check-in/check-out sonrasında oda durumunu
güncellemek ve rezervasyon/ödeme işlemlerini ISLEM_LOG tablosuna
kaydetmek için kullanılır.

  -----------------------------------------------------------------------------
  Trigger                       Tablo / zamanlama       Görevi
  ----------------------------- ----------------------- -----------------------
  trg_rez_cakisma_ins           REZERVASYON / BEFORE    Yeni rezervasyonda
                                INSERT                  tarih çakışmasını
                                                        engeller.

  trg_rez_cakisma_upd           REZERVASYON / BEFORE    Güncellemede tarih
                                UPDATE                  çakışmasını engeller.

  trg_rez_log_ins               REZERVASYON / AFTER     Yeni rezervasyonu
                                INSERT                  loglar.

  trg_rez_log_upd               REZERVASYON / AFTER     Rezervasyon
                                UPDATE                  değişikliğini loglar.

  trg_rez_log_del               REZERVASYON / AFTER     Silinen rezervasyonu
                                DELETE                  loglar.

  trg_odeme_log_ins             ODEME / AFTER INSERT    Yeni ödemeyi loglar.

  trg_odeme_log_upd             ODEME / AFTER UPDATE    Ödeme değişikliğini
                                                        loglar.

  trg_odeme_log_del             ODEME / AFTER DELETE    Silinen ödemeyi loglar.

  trg_checkin_kontrol           KONAKLAMA / BEFORE      Check-in öncesinde
                                INSERT                  rezervasyon ve oda
                                                        koşullarını kontrol
                                                        eder.

  trg_checkin_oda_dolu          KONAKLAMA / AFTER       Yeni konaklama kaydında
                                INSERT                  odayı dolu yapar.

  trg_checkout_oda_temizlikte   KONAKLAMA / AFTER       Gerçek çıkış
                                UPDATE                  kaydedildiğinde odayı
                                                        temizlikte yapar.
  -----------------------------------------------------------------------------

Rezervasyon çakışma trigger'ı, aynı oda için tarih aralıklarının kesişip
kesişmediğini kontrol eder. Çakışma saptandığında SQLSTATE 45000 ile
işlem reddedilir. Test sırasında aynı oda ve aynı tarih aralığı için
yapılan rezervasyon ekleme girişimi "Bu oda secilen tarihlerde zaten
rezerve edilmis!" hatasıyla engellenmiştir.

KONAKLAMA tablosundaki check-in trigger'ları, rezervasyonun onaylı
olmasını ve tarih/oda koşullarını kontrol eder; başarılı check-in
sonrasında oda durumunu dolu yapar. Check-out güncellemesi sonrasında
oda temizlikte durumuna geçirilir.

# 8. Stored Procedure ve View Yapısı

Projede altı stored procedure bulunmaktadır:

  -----------------------------------------------------------------------
  Stored procedure                    Görevi
  ----------------------------------- -----------------------------------
  sp_misafir_uret                     Test amacıyla misafir verisi
                                      üretir.

  sp_rezervasyon_uret                 Test amacıyla rezervasyon verisi
                                      üretir.

  sp_bos_oda_listesi                  Tarih aralığı ve oda koşullarına
                                      göre uygun odaları listeler.

  sp_aylik_rapor                      Aylık doluluk ve gelir bilgilerini
                                      üretir.

  sp_konaklama_tutar                  Konaklama ve ek hizmet tutarını
                                      hesaplar.

  sp_checkout                         Check-out işlemini transaction
                                      içinde tamamlar.
  -----------------------------------------------------------------------

Projede iki view bulunmaktadır:

  View                   Görevi
  ---------------------- ---------------------------------------------
  vw_bugun_giris_cikis   Günlük giriş ve çıkış kayıtlarını listeler.
  vw_oda_durum           Oda durumunu ve temizlik bilgilerini sunar.

Stored procedure ve view işlevleri yalnızca ORM üzerinden tablo okumakla
sınırlı bırakılmamış, backend API uç noktaları üzerinden de sunulmuştur.
Postman testlerinde ilgili başarılı isteklerde HTTP 200 OK yanıtları
alınmıştır.

![Rapor görseli](images/image4.png)

Şekil 7. Günlük giriş-çıkış view'ının Postman yanıtı.

Not: Bu Postman yanıtı önceki bir test anında alınmıştır ve 23.12.2026
tarihli kayıtları göstermektedir. Resepsiyon paneli ekran görüntüsü ise
28.12.2026 tarihinde alınmıştır. Görseller farklı test zamanlarına ait
olduğundan günlük kayıtların farklı görünmesi beklenebilir.

![Rapor görseli](images/image3.png)

Şekil 8. Oda durum view'ının Postman yanıtı.

![Rapor görseli](images/image2.png)

Şekil 9. sp_bos_oda_listesi prosedürünün Postman API yanıtı.

# 9. API, Backend Mimarisi ve Güvenlik

Backend Java ve Spring Boot ile geliştirilmiştir. Uygulamada Controller,
Service, Repository, Entity, DTO ve Security katmanları bulunmaktadır.
Controller katmanı HTTP isteklerini karşılar; Service katmanı iş
kurallarını yürütür; Repository katmanı veri erişimini sağlar; Entity
sınıfları veritabanı varlıklarını temsil eder. DTO sınıfları istek ve
yanıt verilerini taşır.

Kimlik doğrulama JWT ile sağlanır. Başarılı girişten sonra istemciye
token verilir. Sonraki isteklerde token Authorization başlığında Bearer
biçiminde gönderilir. JwtFilter token'ı doğrular ve rol bilgisini
güvenlik bağlamına aktarır. SecurityConfig yönetici, resepsiyon ve
misafir uç noktalarını rol bazında sınırlar.

  -----------------------------------------------------------------------
  Test                                Beklenen / alınan sonuç
  ----------------------------------- -----------------------------------
  Başarılı yönetici, resepsiyon ve    Başarılı
  misafir girişi                      

  Hatalı şifre ile giriş              401 Unauthorized

  Tokensiz yönetici uç noktasına      401 Unauthorized
  erişim                              

  Yetkisiz rol ile                    403 Forbidden
  yönetici/resepsiyon uç noktasına    
  erişim                              

  Aynı oda numarasıyla oda ekleme     409 Conflict

  Geçersiz oda tipiyle oda ekleme     400 Bad Request

  Eksik alanla kayıt                  400 Bad Request

  Kullanılmış kullanıcı adıyla kayıt  409 Conflict
  -----------------------------------------------------------------------

Postman koleksiyonunda oda listeleme, rezervasyon oluşturma ve onaylama,
check-in/check-out, ek hizmet, ödeme, temizlik, prosedür ve view uç
noktaları test edilmiştir. Önceki test raporunda bu işlemlerin başarılı
senaryoları ile hata ve rol kontrolleri kayıt altına alınmıştır.

# 10. Test Sonuçları

  -----------------------------------------------------------------------
  Test senaryosu                      Sonuç
  ----------------------------------- -----------------------------------
  Oda listeleme ve rezervasyon        Başarılı
  oluşturma                           

  Rezervasyon onaylama                Başarılı

  Check-in                            Başarılı; oda durumu dolu olarak
                                      güncellendi.

  Ek hizmet ve ödeme -- önceki SQL    2 kahvaltı için 500 TL; konaklama
  senaryosu                           bedeli 3.800 TL; toplam 4.300 TL.
                                      Kart ödemesi oluşturuldu.

  Çakışan rezervasyon                 Trigger işlemi SQLSTATE 45000 ile
                                      engelledi.

  Başarısız check-out                 Geçersiz ödeme yöntemi nedeniyle
                                      hata oluştu.

  Başarısız check-out sonrası kontrol Konaklama açık kaldı; ödeme
                                      oluşturulmadı. ROLLBACK doğrulandı.

  Başarılı check-out -- güncel API    Konaklama 263, rezervasyon 60 için
  testi                               başarılı.

  Ödeme -- güncel API testi           Ödeme 258; 1.200 TL; nakit; odendi.

  Check-out sonrası durumlar          Rezervasyon tamamlandi, oda
                                      temizlikte.

  vw_oda_durum ve                     Postman üzerinden başarılı HTTP 200
  vw_bugun_giris_cikis                yanıtları alındı.

  Aylık rapor API testi               Eylül 2026 sonuçları aşağıdaki
                                      tabloda gösterilmiştir.
  -----------------------------------------------------------------------

  Eylül 2026 aylık rapor alanı   API sonucu
  ------------------------------ ---------------
  Oda sayısı                     20
  Toplam oda gecesi              600
  Dolu oda gecesi                110
  Doluluk oranı                  %18,33
  Konaklama geliri               356.300,00 TL
  Ek hizmet geliri               5.650,00 TL
  Toplam gelir                   361.950,00 TL
  Tahsil edilen ödeme            351.750,00 TL

Önceki SQL testindeki 4.300 TL tutarlı kart ödemesi ile güncel API
testindeki 1.200 TL tutarlı nakit ödeme farklı test senaryolarına
aittir; aynı işlemmiş gibi değerlendirilmemelidir.

# 11. Transaction ve ROLLBACK

sp_checkout prosedürü check-out sürecini tek transaction içinde yürütür.
İşlem kapsamında açık konaklama kontrol edilir, ödeme yöntemi
doğrulanır, konaklama tutarı ve ek hizmetler hesaplanır, konaklama
kapatılır, ödeme kaydı oluşturulur ve ilgili rezervasyon/oda durumları
güncellenir. İşlem başarılı olduğunda COMMIT uygulanır.

Hata oluştuğunda EXIT HANDLER ROLLBACK çalıştırır ve hata yeniden
iletilir. Testte geçersiz ödeme yöntemi olarak "cek" gönderilmiştir.
Postman 400 Bad Request yanıtı vermiştir. Ardından veritabanı
kontrolünde konaklama 263 için gerçek çıkış zamanının NULL kaldığı ve
ödeme kaydı oluşmadığı görülmüştür. Bu sonuç başarısız check-out
sırasında işlem bütünlüğünün korunduğunu göstermektedir.

Ayrı bir başarılı API testinde rezervasyon 60'a bağlı konaklama 263
kapatılmıştır. Gerçek giriş zamanı 28.12.2026 02:19:38, gerçek çıkış
zamanı 28.12.2026 02:26:20 olarak kaydedilmiştir. ODEME tablosunda 258
numaralı, 1.200,00 TL tutarlı, nakit yöntemli ve odendi durumlu ödeme
oluşturulmuştur. Rezervasyon tamamlandi, oda temizlikte durumuna
geçmiştir. TEMIZLIK_KAYDI tablosunda da yeni bekleyen temizlik kaydı
görülmüştür.

ISLEM_LOG tablosunda ödeme ekleme ve rezervasyon güncelleme kayıtları
doğrulanmıştır. Bu kayıtlar ödeme ve rezervasyon log trigger'larının
çalıştığını desteklemektedir.

# 12. Sonuç ve Değerlendirme

Turkuaz Hotel projesinde otel rezervasyon ve konaklama süreçleri için
ilişkisel veritabanı, Spring Boot tabanlı REST API ve kullanıcı
arayüzleri geliştirilmiştir. Veritabanında tablolar, ilişkiler,
trigger'lar, stored procedure'ler, view'lar, transaction ve indeksler
kullanılmıştır. API uç noktaları Postman ile test edilmiş; rol bazlı
erişim, rezervasyon çakışması, check-in, ek hizmet, ödeme ve check-out
senaryoları kontrol edilmiştir.

Başarısız check-out senaryosunda ödeme kaydının oluşmaması ve
konaklamanın açık kalması ROLLBACK davranışını doğrulamıştır. Başarılı
check-out senaryosunda ödeme, rezervasyon, oda ve temizlik kayıtlarının
beklenen yönde güncellenmesi kontrol edilmiştir. İndeks performansı ayrı
bir test tablosunda EXPLAIN ANALYZE ile karşılaştırılmıştır.

TURKUAZ HOTEL

VERİTABANI PROJESİ RAPORU

Karadeniz Teknik Üniversitesi Yazılım Mühendisliği Proje Grubu: Behiye
Baştürk Hayrunnisa Sancar

2026

# 1. Proje Dosyaları

Proje kapsamında aşağıdaki dosyalar hazırlanmıştır:

Veritabanı tablolarını ve veritabanı nesnelerini içeren SQL dosyaları

Test senaryoları ve örnek verileri içeren SQL dosyaları

Veritabanı yapısını gösteren ER diyagramı (raporun 3. bölümünde)

Java ve Spring Boot ile geliştirilen backend kaynak kodları

HTML, CSS ve JavaScript ile geliştirilen frontend dosyaları

API uç noktalarını test etmek için hazırlanan Postman koleksiyonu

# 2. Proje Bağlantıları ve Kullanılan Teknolojiler

GitHub proje deposu:

https://github.com/behiyebasturk/Otel_veritabani

YouTube sunum videosu: Henüz yüklenmemiştir.

Veritabanı: MySQL

Backend: Java ve Spring Boot

Frontend: HTML, CSS ve JavaScript

API testleri: Postman

Sürüm kontrolü: Git ve GitHub

# 3. Veritabanı Tasarımı, ER Diyagramı ve Normalizasyon

Veritabanı; oda, oda tipi, sezon fiyatı, misafir, kullanıcı, personel,
rezervasyon, konaklama, ödeme, ek hizmet, konaklama hizmeti, temizlik
kaydı ve işlem logu varlıklarından oluşturulmuştur. Tablolar birincil ve
yabancı anahtarlarla ilişkilendirilmiştir.

![rId22.png](media/rId22.png)

Şekil 1. Turkuaz Hotel veritabanının ER diyagramı.

## Normalizasyon

Tasarımda farklı konular ayrı tablolarda tutulmuştur: oda tipi bilgileri
ODA_TIPI, oda bilgileri ODA, misafir bilgileri MISAFIR, kullanıcı giriş
bilgileri KULLANICI, rezervasyon bilgileri REZERVASYON tablosundadır.
Böylece aynı oda tipi veya misafir bilgisi her rezervasyon satırında
tekrar edilmez. İlişkiler yabancı anahtarlarla kurulur.

Ek hizmetler EK_HIZMET tablosunda; bir konaklamada alınan hizmetlerin
adedi ve o işlemde uygulanan birim fiyatı KONAKLAMA_HIZMETI tablosunda
saklanır. Hizmet tutarı, uygulanan birim fiyat ile adedin çarpılmasıyla
hesaplanır. Sezon fiyatları da oda tipinden ayrı SEZON_FIYATI
tablosundadır. Bu ayrım güncelleme tekrarlarını azaltır ve her tablonun
kendi anahtarıyla tanımlanan varlığa ait bilgileri tutmasını sağlar. Bu
yapı 3NF hedefiyle uyumludur; kesin normal form doğrulaması tüm
fonksiyonel bağımlılıkların ayrıca incelenmesini gerektirir.

# 4. Ekran Görüntüleri

## 4.1. Misafir Arayüzü

Misafirler oda türlerini inceleyebilir ve kendi rezervasyonlarını takip
edebilir.

![rId27.png](media/rId27.png)

Şekil 2. Turkuaz Hotel misafir ana sayfası ve oda arama alanı.

![rId30.png](media/rId30.png)

Şekil 3. Misafir arayüzünde uygun odaların kat ve oda kartlarıyla
listelenmesi.

![rId33.png](media/rId33.png)

Şekil 4. Uygun oda kartları ve rezervasyona hazır olunduğunu belirten
maskot mesajı.

![rId36.png](media/rId36.png)

Şekil 5. Standart, Deluxe ve Suite oda seçenekleri.

![rId39.png](media/rId39.png)

Şekil 6. Misafirin rezervasyonlarını görüntülediği sayfa.

## 4.2. Resepsiyon Arayüzü

Resepsiyon panelinde günlük giriş-çıkış bilgileri, rezervasyonlar ve oda
durumları görüntülenebilir.

![rId43.png](media/rId43.png)

Şekil 7. Resepsiyon ana paneli.

![rId46.png](media/rId46.png)

![rId49.png](media/rId49.png)

Şekil 8. (Üstte) Rezervasyon onaylama ve check-in/check-out işlemleri;
(altta) ek hizmet ekleme ve temizlik kayıtları. Ödeme, check-out
sırasında alınmaktadır.

## 4.3. Yönetici Arayüzü

Yönetici panelinde personel bilgileri yönetilebilir; gelir, doluluk ve
oda durumlarına ilişkin raporlar görüntülenebilir.

![rId53.png](media/rId53.png)

Şekil 9. Personel yönetimi ekranı.

![rId56.png](media/rId56.png)

Şekil 10. Raporlar ve istatistikler ekranı.

# 5. İndeksleme ve Performans Analizi

İndeks performansını incelemek için REZERVASYON tablosunda 2026-01-01
ile 2027-01-01 tarihleri arasındaki kayıtları getiren sorgu
çalıştırılmıştır. İndeksli sorguda idx_rez_tarih indeksi kullanılmış,
indekssiz karşılaştırmada aynı indeks devre dışı bırakılmıştır. Her iki
sorgu da 184 satır döndürmüştür.

İndeksli sorgunun erişim planında idx_rez_tarih indeksiyle Index range
scan, indekssiz sorgunun planında ise Table scan + Filter görülmüştür.
Şekil 11'de indeksli sorgu için Actual time 0.0399..0.384 ms, Şekil
12'de indekssiz sorgu için 0.0393..0.0801 ms olarak gösterilmiştir.

![rId61.png](media/rId61.png)

Şekil 11. İndeksli sorgunun tam EXPLAIN ANALYZE çıktısı.

![rId64.png](media/rId64.png)

Şekil 12. İndekssiz sorgunun tam EXPLAIN ANALYZE çıktısı.

  Sorgu       Erişim planı          Actual time (ms)   Dönen satır
  ----------- --------------------- ------------------ -------------
  İndeksli    Index range scan      0.0399--0.384      184
  İndekssiz   Table scan + Filter   0.0393--0.0801     184

Bu tek çalıştırmada indeksli ve indekssiz sorgu süreleri birbirine yakın
çıkmış; idx_rez_tarih indeksinin ölçülen sürede belirgin bir avantaj
sağlamadığı görülmüştür. Sorgu her iki planda da 184 satır döndürmüştür.
Bu ölçüm tek başına indeksin genel performansını göstermez; veri
kümesinin büyüklüğü, önbellek durumu ve indeksten bulunan satırlara
erişim maliyeti süreleri etkileyebilir. Bu nedenle sonuç, yalnızca bu
çalıştırmanın ölçümü olarak değerlendirilmelidir.

ODA tablosundaki indeksler:

PRIMARY: oda_id

oda_no alanı üzerinde UNIQUE indeks

oda_tipi_id alanı üzerinde indeks

REZERVASYON tablosundaki indeksler:

PRIMARY: rezervasyon_id

misafir_id alanı üzerinde indeks

idx_rez_tarih: giris_tarihi ve cikis_tarihi alanları

idx_rez_oda_tarih: oda_id, giris_tarihi ve cikis_tarihi alanları

# 6. Test Sonuçları

Kritik testlerde çakışan rezervasyonun trigger tarafından engellenmesi,
check-out hatasında ROLLBACK uygulanması, ISLEM_LOG kayıtlarının
oluşturulması ve rol bazlı erişim kuralları kontrol edilmiştir.

API uç noktaları Postman üzerinden test edilmiştir. Test sonuçları
aşağıda özetlenmiştir:

  -----------------------------------------------------------------------
  Test                                Sonuç
  ----------------------------------- -----------------------------------
  Yönetici, resepsiyon ve misafir     Başarılı
  girişi                              

  Hatalı şifre ile giriş              401 yanıtı alındı

  Oda listeleme                       Başarılı

  Rezervasyon oluşturma               Başarılı

  Rezervasyon çakışma kontrolü        Test edildi -- çakışan rezervasyon
                                      engellendi.

  Rezervasyon onaylama                Başarılı

  Check-in işlemi                     Başarılı

  Check-in sonrası oda durumunun      Oda dolu olarak görüntülendi
  güncellenmesi                       

  Ek hizmet ekleme ve ödeme oluşturma Ek hizmet 200 OK ile eklendi.
                                      Güncel SQL testiyle 2 adet kahvaltı
                                      için 500,00 TL ek hizmet bedeli
                                      hesaplandı. İki gecelik suit
                                      konaklama bedeli 7.600,00 TL olup
                                      başarılı check-out işleminde toplam
                                      8.100,00 TL kart ödemesi
                                      oluşturuldu.

  Check-out işlemi                    Başarılı

  Başarısız check-out ve ROLLBACK     Test edildi -- geçersiz ödeme
                                      yöntemi gönderildiğinde hata
                                      oluştu; işlem geri alındı
                                      (ROLLBACK).

  ISLEM_LOG kayıtları                 Doğrulandı -- rezervasyon ve ödeme
                                      değişiklikleri loglandı.

  Rol bazlı erişim                    Test edildi -- yetkisiz erişim
                                      reddedildi.

  Tokensiz yönetici adresine erişim   401 Unauthorized -- erişim
                                      engellendi.

  Misafir tokeniyle yönetici adresine 403 Forbidden -- erişim engellendi.
  erişim                              

  Resepsiyon tokeniyle yönetici       403 Forbidden -- erişim engellendi.
  adresine erişim                     

  Misafir tokeniyle resepsiyon        403 Forbidden -- erişim engellendi.
  adresine erişim                     

  Aynı oda numarasıyla oda ekleme     409 Conflict -- tekrar eden oda
                                      numarası reddedildi.

  Geçersiz oda tipiyle oda ekleme     400 Bad Request -- geçersiz veri
                                      reddedildi.

  Rezervasyonu olan odayı silme       409 Conflict -- silme işlemi
                                      engellendi.

  Kullanılan oda tipini silme         409 Conflict -- silme işlemi
                                      engellendi.

  Çakışan sezon fiyatı ekleme         409 Conflict -- tarih çakışması
                                      reddedildi.

  Ters tarihli sezon fiyatı ekleme    400 Bad Request -- geçersiz tarih
                                      aralığı reddedildi.

  Kullanılmış kullanıcı adıyla kayıt  409 Conflict -- tekrar eden
                                      kullanıcı adı reddedildi.

  Eksik alanla kayıt                  400 Bad Request -- eksik veri
                                      reddedildi.

  Boş oda sorgusunda ters tarih       400 Bad Request -- geçersiz tarih
                                      aralığı reddedildi.

  Aylık raporda geçersiz ay numarası  400 Bad Request -- geçersiz ay
                                      reddedildi.

  Misafir tokeniyle aylık rapora      403 Forbidden -- yetkisiz erişim
  erişim                              engellendi.

  Bugün giriş-çıkış View              200 OK -- sorgu başarılı.

  Boş oda sorgusu -- yalnızca tarih   200 OK -- sorgu başarılı.
  parametreleri                       
  -----------------------------------------------------------------------

# 7. Stored Procedure ve View API Testleri

Proje SQL dosyalarında tanımlanan saklı yordamlar: sp_misafir_uret,
sp_rezervasyon_uret, sp_bos_oda_listesi, sp_aylik_rapor ve sp_checkout
olmak üzere toplam 5 farklı prosedürdür. sp_misafir_uret ve
sp_rezervasyon_uret test verisi üretmek için kullanılır.
sp_bos_oda_listesi uygun odaları listeler, sp_aylik_rapor aylık doluluk
ve gelir bilgilerini döndürür, sp_checkout ise konaklamayı kapatıp ödeme
ve temizlik kayıtlarını oluşturur.

Stored procedure ve view işlemleri backend API uç noktaları üzerinden
Postman ile test edilmiştir. Başarılı sorgu senaryolarında HTTP 200 OK
yanıtı alınmıştır. Geçersiz tarih ve ay parametrelerinde HTTP 400,
yetkisiz erişim denemesinde ise HTTP 403 yanıtı alınarak hata
kontrolleri de doğrulanmıştır.

## 7.1. Boş oda listeleme prosedürü (sp_bos_oda_listesi)

GET /api/odalar/musait isteğinde giriş ve çıkış tarihleri ile oda tipi
bilgileri gönderilmiştir. Yanıtta uygun odalar; odaId, odaNo, kat,
tipAdi, kapasite, geceSayisi, toplamFiyat ve ortGecelikFiyat alanlarıyla
listelenmiştir.

![rId69.png](media/rId69.png)

Şekil 13. GET /api/odalar/musait isteğinin müsait oda listesini gösteren
Postman yanıtı.

## 7.2. Aylık rapor prosedürü (sp_aylik_rapor)

Ağustos 2026 dönemi için yeniden çalıştırılan aylık raporda 20 oda ve
620 toplam oda gecesi bulunmaktadır. Rapora göre 117 dolu oda gecesi ve
%18,87 doluluk oranı hesaplanmıştır. Konaklama geliri 392.800,00 TL, ek
hizmet geliri 7.050,00 TL ve toplam gelir 399.850,00 TL olarak
döndürülmüştür. Tahsil edilen ödeme 421.800,00 TL'dir. Tahsil edilen
ödeme tutarı, ODEME tablosunda ödeme tarihi Ağustos ayına düşen ve
durumu 'odendi' olan kayıtları; toplam gelir ise Ağustos ayında
gerçekleşen oda geceleri ile ek hizmet kayıtlarını esas alır. Bu nedenle
iki tutar farklı tarihlendirme ölçütlerine dayanır ve aynı olmak zorunda
değildir.

Not: Şekil 10'daki yönetici paneli görüntüsü farklı bir test veri
durumunu göstermektedir. Şekil 14 ise 26.12.2026 tarihinde MySQL
Workbench üzerinden yeniden alınan Ağustos 2026 aylık rapor sonucudur.

![rId73.png](media/rId73.png)

Şekil 14. Ağustos 2026 aylık rapor prosedürünün MySQL Workbench çıktısı.

## 7.3. Oda durum view (vw_oda_durum)

GET /api/resepsiyon/odalar isteğiyle oda durum bilgileri alınmıştır.
Yanıtta oda numarası, kat, oda tipi, durum, sonTemizlikTarihi ve
bekleyenTemizlikSayisi alanları yer almaktadır.

![rId77.png](media/rId77.png)

Şekil 15. GET /api/resepsiyon/odalar isteğinin oda durumlarını gösteren
Postman yanıtı.

## 7.4. Bugün giriş-çıkış view (vw_bugun_giris_cikis)

vw_bugun_giris_cikis view'i, günlük giriş ve çıkış kayıtlarını
listelemek için kullanılır. View, resepsiyonun günlük operasyonları
takip edebilmesi amacıyla API üzerinden sunulmuştur. GET
/api/resepsiyon/bugun-giris-cikis isteği 200 OK yanıtı vermiştir.
Yanıtın boş liste olması, sorgu anında listelenecek giriş veya çıkış
kaydı dönmediğini gösterir.

![rId81.png](media/rId81.png)

Şekil 16. GET /api/resepsiyon/bugun-giris-cikis isteğinin Postman
yanıtı.

# 8. Trigger Yapısı

Proje SQL dosyalarında 10 farklı trigger tanımı bulunmaktadır. Aşağıdaki
tabloda trigger adları ve görevleri özetlenmiştir.

  -----------------------------------------------------------------------------------
  Trigger adı                   Tablo             Zamanlama         İşlev
  ----------------------------- ----------------- ----------------- -----------------
  trg_rez_cakisma_ins           REZERVASYON       BEFORE INSERT     Yeni
                                                                    rezervasyonda
                                                                    tarih çakışmasını
                                                                    engeller.

  trg_rez_cakisma_upd           REZERVASYON       BEFORE UPDATE     Rezervasyon
                                                                    güncellemesinde
                                                                    tarih çakışmasını
                                                                    engeller.

  trg_rez_log_ins               REZERVASYON       AFTER INSERT      Yeni rezervasyon
                                                                    işlemini loglar.

  trg_rez_log_upd               REZERVASYON       AFTER UPDATE      Rezervasyon
                                                                    değişikliğini
                                                                    eski/yeni
                                                                    değerlerle
                                                                    loglar.

  trg_rez_log_del               REZERVASYON       AFTER DELETE      Silinen
                                                                    rezervasyon
                                                                    bilgisini loglar.

  trg_odeme_log_ins             ODEME             AFTER INSERT      Yeni ödeme
                                                                    kaydını loglar.

  trg_odeme_log_upd             ODEME             AFTER UPDATE      Ödeme
                                                                    değişikliğini
                                                                    eski/yeni
                                                                    değerlerle
                                                                    loglar.

  trg_odeme_log_del             ODEME             AFTER DELETE      Silinen ödeme
                                                                    bilgisini loglar.

  trg_checkin_oda_dolu          KONAKLAMA         AFTER INSERT      Konaklama
                                                                    oluşturulunca
                                                                    ilgili odayı dolu
                                                                    yapar.

  trg_checkout_oda_temizlikte   KONAKLAMA         AFTER UPDATE      Gerçek çıkış
                                                                    kaydedilince
                                                                    ilgili odayı
                                                                    temizlikte yapar.
  -----------------------------------------------------------------------------------

REZERVASYON tablosundaki BEFORE INSERT ve BEFORE UPDATE trigger'ları,
aynı oda için tarihleri çakışan ve iptal edilmemiş rezervasyonları
engeller. Ayrıca check-in öncesinde rezervasyonun durumu ve giriş tarihi
kontrol edilir.

KONAKLAMA tablosuna yeni kayıt eklendiğinde çalışan trigger, ilgili
odanın durumunu 'dolu' yapar. Konaklama kaydında gerçek çıkış zamanı boş
değerden dolu değere geçtiğinde çalışan trigger ise odanın durumunu
'temizlikte' olarak günceller.

REZERVASYON ve ODEME tabloları için INSERT, UPDATE ve DELETE işlemlerini
izleyen trigger'lar ISLEM_LOG tablosuna işlem türünü, kayıt kimliğini ve
eski/yeni değerleri JSON biçiminde yazar.

# 9. Transaction ve Rollback

sp_checkout işlemi START TRANSACTION ile başlar. Konaklama kaydı
kilitlenerek kontrol edilir; ödeme yöntemi ve çıkışın daha önce yapılıp
yapılmadığı doğrulanır. Ardından sezon fiyatları ve ek hizmetler
üzerinden toplam hesaplanır, konaklama kapatılır, ödeme eklenir, oda
'temizlikte' durumuna alınır ve rezervasyon 'tamamlandi' yapılır. Bütün
adımlar başarılıysa COMMIT uygulanır.

![image1.png](media/image1.png)

Şekil 17. Konaklama ve ek hizmet ücretlerinin toplamını hesaplayan
prosedür çıktısı.

İşlem sırasında SQL hatası oluşursa EXIT HANDLER ROLLBACK çalıştırır ve
hata yeniden iletilir (RESIGNAL). Böylece işlem adımlarından biri
başarısız olduğunda kısmi kayıt bırakılmaması hedeflenir. Başarısız
check-out senaryosunda geçersiz ödeme yöntemi (cek) gönderilerek
ROLLBACK davranışı test edilmiştir. Prosedür Odeme yontemi nakit veya
kart olmalidir! hatasını üretmiştir. Kontrol sorgusunda gerçek çıkış
zamanının NULL kaldığı, odanın dolu durumunu koruduğu ve ödeme kaydı
sayısının 0 olduğu görülmüştür.

![rId87.png](media/rId87.png)

Şekil 18. Geçersiz ödeme yöntemi gönderildiğinde alınan hata.

![rId90.png](media/rId90.png)

Şekil 19. Hatalı check-out denemesinden sonra ROLLBACK kontrolü.

Geçerli ödeme yöntemi (kart) ile yapılan ikinci denemede 8.100,00 TL
ödeme alınmış, gerçek çıkış zamanı kaydedilmiş, rezervasyon durumu
tamamlandi olarak güncellenmiş ve oda temizlikte durumuna geçirilmiştir.
ISLEM_LOG tablosunda ödeme ekleme ve rezervasyon güncelleme kayıtları da
görülmüştür.

![rId93.png](media/rId93.png)

Şekil 20. Başarılı check-out sonrası ödeme tutarı, oda durumu ve gerçek
çıkış zamanı.

# 10. Backend Katmanlı Mimari ve JWT Güvenliği

Backend, Java ve Spring Boot ile geliştirilmiştir. Kaynak kodunda
controller, service, repository, entity, dto ve security paketleri
bulunmaktadır. Bu yapı, HTTP isteklerinin Controller katmanında
karşılanıp iş kurallarının Service katmanında yürütülmesini; veri
erişiminin Repository katmanına, veritabanı tablolarının nesne
karşılıklarının Entity katmanına ayrılmasını sağlar.

## 10.1. Paket yapısı

controller: AuthController, RezervasyonController, KonaklamaController,
OdaController, RaporController ve diğer API denetleyicileri.

service: AuthService, RezervasyonService, KonaklamaService,
ProsedurService ve diğer iş mantığı sınıfları.

repository: MisafirRepository, KullaniciRepository,
RezervasyonRepository, OdaRepository ve diğer veri erişim arayüzleri.

entity: Misafir, Kullanici, Rezervasyon, Konaklama, Oda, Odeme, Personel
ve diğer veritabanı varlıkları.

dto: İstek ve yanıt verilerini taşımak için kullanılan veri aktarım
sınıfları.

security: JwtService, JwtFilter ve SecurityConfig sınıfları.

## 10.2. JWT kimlik doğrulama akışı

Kullanıcı giriş isteğini AuthController üzerinden gönderir. AuthService
kullanıcı bilgilerini kontrol eder ve başarılı girişte JwtService
aracılığıyla imzalı JWT üretir. Token içinde kullanıcı adı (subject),
rol, oluşturulma zamanı ve sona erme zamanı bulunur.

İstemci sonraki isteklerde token'ı Authorization başlığında Bearer
biçiminde gönderir. JwtFilter token'ı JwtService ile doğrular, içindeki
rol bilgisini Spring Security kimlik bağlamına aktarır. SecurityConfig,
/api/yonetici/\*\* yollarını YONETICI; /api/resepsiyon/\*\* yollarını
RESEPSIYON veya YONETICI; /api/misafir/\*\* yollarını MISAFIR rolüyle
sınırlar. Oturum yönetimi STATELESS olarak ayarlanmıştır.

# 11. Genel Değerlendirme

Proje kapsamında otel yönetimi için veritabanı ve bu veritabanıyla
çalışan web uygulaması geliştirilmiştir. Misafir, resepsiyon ve yönetici
işlemleri farklı arayüzler üzerinden yürütülmektedir. Rezervasyon,
konaklama, ödeme, ek hizmet ve oda durumlarıyla ilgili işlemler API uç
noktaları üzerinden gerçekleştirilmiş ve Postman ile test edilmiştir.
Ayrıca indeksler kullanılarak sorgu performansı incelenmiş, rezervasyon
çakışmalarının engellenmesi ve işlem bütünlüğü gibi kontroller
gerçekleştirilmiştir.

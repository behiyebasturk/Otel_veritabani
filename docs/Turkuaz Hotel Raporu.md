**TURKUAZ HOTEL**

**VERİTABANI PROJESİ RAPORU**

Karadeniz Teknik Üniversitesi  
Yazılım Mühendisliği  
Proje Grubu:  
Behiye Baştürk  
Hayrunnisa Sancar

2026

# 1. Proje Dosyaları

Proje kapsamında aşağıdaki dosyalar hazırlanmıştır:

- Veritabanı tablolarını ve veritabanı nesnelerini içeren SQL dosyaları

- Test senaryoları ve örnek verileri içeren SQL dosyaları

- Veritabanı yapısını gösteren ER diyagramı (raporun 3. bölümünde)

- Java ve Spring Boot ile geliştirilen backend kaynak kodları

- HTML, CSS ve JavaScript ile geliştirilen frontend dosyaları

- API uç noktalarını test etmek için hazırlanan Postman koleksiyonu

# 2. Proje Bağlantıları ve Kullanılan Teknolojiler

GitHub proje deposu:

https://github.com/behiyebasturk/Otel_veritabani

YouTube sunum videosu: Henüz yüklenmemiştir.

- Veritabanı: MySQL

- Backend: Java ve Spring Boot

- Frontend: HTML, CSS ve JavaScript

- API testleri: Postman

- Sürüm kontrolü: Git ve GitHub

# 3. Veritabanı Tasarımı, ER Diyagramı ve Normalizasyon

Veritabanı; oda, oda tipi, sezon fiyatı, misafir, kullanıcı, personel, rezervasyon, konaklama, ödeme, ek hizmet, konaklama hizmeti, temizlik kaydı ve işlem logu varlıklarından oluşturulmuştur. Tablolar birincil ve yabancı anahtarlarla ilişkilendirilmiştir.

![](media/image14.png)

Şekil 1. Turkuaz Hotel veritabanının ER diyagramı.

## Normalizasyon

Tasarımda farklı konular ayrı tablolarda tutulmuştur: oda tipi bilgileri ODA_TIPI, oda bilgileri ODA, misafir bilgileri MISAFIR, kullanıcı giriş bilgileri KULLANICI, rezervasyon bilgileri REZERVASYON tablosundadır. Böylece aynı oda tipi veya misafir bilgisi her rezervasyon satırında tekrar edilmez. İlişkiler yabancı anahtarlarla kurulur.

Ek hizmetler EK_HIZMET tablosunda, bir konaklamada alınan hizmetlerin miktarı ve o işlemde uygulanan fiyatı KONAKLAMA_HIZMETI tablosunda saklanır. Sezon fiyatları da oda tipinden ayrı SEZON_FIYATI tablosundadır. Bu ayrım güncelleme tekrarlarını azaltır ve her tablonun kendi anahtarıyla tanımlanan varlığa ait bilgileri tutmasını sağlar. Bu yapı 3NF hedefiyle uyumludur; kesin normal form doğrulaması tüm fonksiyonel bağımlılıkların ayrıca incelenmesini gerektirir.

Güncel SQL dosyalarında tanımlanan saklı yordamlar: sp_misafir_uret, sp_rezervasyon_uret, sp_bos_oda_listesi, sp_aylik_rapor, sp_konaklama_tutar ve sp_checkout olmak üzere toplam 6 farklı prosedürdür.

# 4. Ekran Görüntüleri

## 4.1. Misafir Arayüzü

Misafirler oda türlerini inceleyebilir ve kendi rezervasyonlarını takip edebilir.

![](media/image20.png)

Şekil 2. Turkuaz Hotel misafir ana sayfası ve oda arama alanı.

![](media/image25.png)

Şekil 3. Misafir arayüzünde uygun odaların kat ve oda kartlarıyla listelenmesi.

![](media/image26.png)

Şekil 4. Uygun oda kartları ve rezervasyona hazır olunduğunu belirten maskot mesajı.

![](media/image1.png)

Şekil 5. Standart, Deluxe ve Suite oda seçenekleri.

![](media/image27.png)

Şekil 6. Misafirin rezervasyonlarını görüntülediği sayfa.

## 4.2. Resepsiyon Arayüzü

Resepsiyon panelinde günlük giriş-çıkış bilgileri, rezervasyonlar ve oda durumları görüntülenebilir.

![](media/image4.png)

Şekil 7. Resepsiyon ana paneli.

![](media/image5.png)

Şekil 8. Rezervasyon, check-in/check-out, ek hizmet, ödeme ve temizlik işlemleri.

## 4.3. Yönetici Arayüzü

Yönetici panelinde personel bilgileri yönetilebilir; gelir, doluluk ve oda durumlarına ilişkin raporlar görüntülenebilir.

![](media/image6.png)

Şekil 9. Personel yönetimi ekranı.

![](media/image7.png)

Şekil 10. Raporlar ve istatistikler ekranı.

# 5. İndeksleme ve Performans Analizi

İndeks performansını incelemek için REZERVASYON tablosunda 2026-01-01 ile 2027-01-01 tarihleri arasındaki kayıtları getiren sorgu çalıştırılmıştır. İndeksli sorguda idx_rez_tarih indeksi kullanılmış, indekssiz karşılaştırmada aynı indeks devre dışı bırakılmıştır. Her iki sorgu da 184 satır döndürmüştür.

İndeksli sorgunun erişim planında idx_rez_tarih indeksiyle Index range scan, indekssiz sorgunun planında ise Table scan + Filter görülmüştür. Şekil 11'de indeksli sorgu için Actual time 0.0399..0.384 ms, Şekil 12'de indekssiz sorgu için 0.0393..0.0801 ms olarak gösterilmiştir.

![](media/image17.png)

Şekil 11. İndeksli sorgunun tam EXPLAIN ANALYZE çıktısı.

![](media/image18.png)

Şekil 12. İndekssiz sorgunun tam EXPLAIN ANALYZE çıktısı.

| Sorgu     | Erişim planı        | Actual time (ms) | Dönen satır |
|-----------|---------------------|------------------|-------------|
| İndeksli  | Index range scan    | 0.0399–0.384     | 184         |
| İndekssiz | Table scan + Filter | 0.0393–0.0801    | 184         |

Bu tek çalıştırmada indeksli ve indekssiz sorgu süreleri birbirine yakın çıkmış; idx_rez_tarih indeksinin ölçülen sürede belirgin bir avantaj sağlamadığı görülmüştür.

ODA tablosundaki indeksler:

- PRIMARY: oda_id

- oda_no alanı üzerinde UNIQUE indeks

- oda_tipi_id alanı üzerinde indeks

REZERVASYON tablosundaki indeksler:

- PRIMARY: rezervasyon_id

- misafir_id alanı üzerinde indeks

- idx_rez_tarih: giris_tarihi ve cikis_tarihi alanları

- idx_rez_oda_tarih: oda_id, giris_tarihi ve cikis_tarihi alanları

# 6. Test Sonuçları

Kritik testlerde çakışan rezervasyonun trigger tarafından engellenmesi, check-out hatasında ROLLBACK uygulanması, ISLEM_LOG kayıtlarının oluşturulması ve rol bazlı erişim kuralları kontrol edilmiştir.

API uç noktaları Postman üzerinden test edilmiştir. Test sonuçları aşağıda özetlenmiştir:

| **Test**                                       | **Sonuç**                                                                                                               |
|------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------|
| Yönetici, resepsiyon ve misafir girişi         | Başarılı                                                                                                                |
| Hatalı şifre ile giriş                         | 401 yanıtı alındı                                                                                                       |
| Oda listeleme                                  | Başarılı                                                                                                                |
| Rezervasyon oluşturma                          | Başarılı                                                                                                                |
| Rezervasyon çakışma kontrolü                   | Test edildi – çakışan rezervasyon engellendi.                                                                           |
| Rezervasyon onaylama                           | Başarılı                                                                                                                |
| Check-in işlemi                                | Başarılı                                                                                                                |
| Check-in sonrası oda durumunun güncellenmesi   | Oda dolu olarak görüntülendi                                                                                            |
| Ek hizmet ekleme ve ödeme oluşturma            | Ek hizmet 200 OK ile eklendi. Check-out sırasında 2.650 TL tutarında nakit ve ödenmiş ödeme kaydı otomatik oluşturuldu. |
| Check-out işlemi                               | Başarılı                                                                                                                |
| Başarısız check-out ve ROLLBACK                | Test edildi – hata durumunda işlem geri alındı.                                                                         |
| ISLEM_LOG kayıtları                            | Doğrulandı – rezervasyon ve ödeme değişiklikleri loglandı.                                                              |
| Rol bazlı erişim                               | Test edildi – yetkisiz erişim reddedildi.                                                                               |
| Tokensiz yönetici adresine erişim              | 401 Unauthorized – erişim engellendi.                                                                                   |
| Misafir tokeniyle yönetici adresine erişim     | 403 Forbidden – erişim engellendi.                                                                                      |
| Resepsiyon tokeniyle yönetici adresine erişim  | 403 Forbidden – erişim engellendi.                                                                                      |
| Misafir tokeniyle resepsiyon adresine erişim   | 403 Forbidden – erişim engellendi.                                                                                      |
| Aynı oda numarasıyla oda ekleme                | 409 Conflict – tekrar eden oda numarası reddedildi.                                                                     |
| Geçersiz oda tipiyle oda ekleme                | 400 Bad Request – geçersiz veri reddedildi.                                                                             |
| Rezervasyonu olan odayı silme                  | 409 Conflict – silme işlemi engellendi.                                                                                 |
| Kullanılan oda tipini silme                    | 409 Conflict – silme işlemi engellendi.                                                                                 |
| Çakışan sezon fiyatı ekleme                    | 409 Conflict – tarih çakışması reddedildi.                                                                              |
| Ters tarihli sezon fiyatı ekleme               | 400 Bad Request – geçersiz tarih aralığı reddedildi.                                                                    |
| Kullanılmış kullanıcı adıyla kayıt             | 409 Conflict – tekrar eden kullanıcı adı reddedildi.                                                                    |
| Eksik alanla kayıt                             | 400 Bad Request – eksik veri reddedildi.                                                                                |
| Boş oda sorgusunda ters tarih                  | 400 Bad Request – geçersiz tarih aralığı reddedildi.                                                                    |
| Aylık raporda geçersiz ay numarası             | 400 Bad Request – geçersiz ay reddedildi.                                                                               |
| Misafir tokeniyle aylık rapora erişim          | 403 Forbidden – yetkisiz erişim engellendi.                                                                             |
| Bugün giriş-çıkış View                         | 200 OK – sorgu başarılı.                                                                                                |
| Boş oda sorgusu – yalnızca tarih parametreleri | 200 OK – sorgu başarılı.                                                                                                |

# 7. Stored Procedure ve View API Testleri

Projede ayrıca sp_checkout prosedürü bulunmaktadır. Bu prosedür, konaklama süresindeki sezon fiyatlarını ve ek hizmetleri hesaba katarak toplam tutarı hesaplar; konaklamayı kapatır, ödeme kaydını oluşturur, oda durumunu ve rezervasyon durumunu günceller.

Stored procedure ve view işlemleri backend API uç noktaları üzerinden Postman ile test edilmiştir. Başarılı sorgu senaryolarında HTTP 200 OK yanıtı alınmıştır. Geçersiz tarih ve ay parametrelerinde HTTP 400, yetkisiz erişim denemesinde ise HTTP 403 yanıtı alınarak hata kontrolleri de doğrulanmıştır.

## 7.1. Boş oda listeleme prosedürü (sp_bos_oda_listesi)

GET /api/odalar/musait isteğinde giriş ve çıkış tarihleri ile oda tipi bilgileri gönderilmiştir. Yanıtta uygun odalar; odaId, odaNo, kat, tipAdi, kapasite, geceSayisi, toplamFiyat ve ortGecelikFiyat alanlarıyla listelenmiştir.

![](media/image33.png)

Şekil 13. GET /api/odalar/musait isteğinin müsait oda listesini gösteren Postman yanıtı.

## 7.2. Aylık rapor prosedürü (sp_aylik_rapor)

Eylül 2026 dönemi için alınan raporda 20 oda ve 600 toplam oda gecesi bulunmaktadır. Rapora göre 99 dolu oda gecesi ve %16,50 doluluk oranı hesaplanmıştır. Konaklama geliri 311.500,00 TL, ek hizmet geliri 4.400,00 TL, toplam gelir 315.900,00 TL ve tahsil edilen ödeme 337.100,00 TL olarak döndürülmüştür.

Not: Şekil 10'daki yönetici paneli görüntüsü önceki bir test veri durumunu, Şekil 14 ise 25.12.2026 tarihli son Postman prosedür yanıtını göstermektedir. Bu nedenle iki görseldeki aylık rapor değerleri aynı veri anına ait değildir; güncel prosedür sonucu olarak Şekil 14'teki değerler esas alınmıştır.

![](media/image34.png)

Şekil 14. Eylül 2026 aylık rapor prosedürünün Postman yanıtı.

## 7.3. Oda durum view (vw_oda_durum)

GET /api/resepsiyon/odalar isteğiyle oda durum bilgileri alınmıştır. Yanıtta oda numarası, kat, oda tipi, durum, sonTemizlikTarihi ve bekleyenTemizlikSayisi alanları yer almaktadır.

![](media/image35.png)

Şekil 15. GET /api/resepsiyon/odalar isteğinin oda durumlarını gösteren Postman yanıtı.

## 7.4. Bugün giriş-çıkış view (vw_bugun_giris_cikis)

vw_bugun_giris_cikis view'i, günlük giriş ve çıkış kayıtlarını listelemek için kullanılır. View, resepsiyonun günlük operasyonları takip edebilmesi amacıyla API üzerinden sunulmuştur. GET /api/resepsiyon/bugun-giris-cikis isteği 200 OK yanıtı vermiştir. Yanıtın boş liste olması, sorgu anında listelenecek giriş veya çıkış kaydı dönmediğini gösterir.

![](media/image36.png)

Şekil 16. GET /api/resepsiyon/bugun-giris-cikis isteğinin Postman yanıtı.

# 8. Trigger Yapısı

Güncel SQL dosyalarında 11 farklı trigger tanımı bulunmaktadır. REZERVASYON tablosundaki BEFORE INSERT ve BEFORE UPDATE trigger'ları, aynı oda için tarihleri çakışan ve iptal edilmemiş rezervasyonları engeller. Ayrıca check-in öncesinde rezervasyonun durumu ve giriş tarihi kontrol edilir.

KONAKLAMA tablosuna yeni kayıt eklendiğinde çalışan trigger, ilgili odanın durumunu 'dolu' yapar. Konaklama kaydında gerçek çıkış zamanı boş değerden dolu değere geçtiğinde çalışan trigger ise odanın durumunu 'temizlikte' olarak günceller.

REZERVASYON ve ODEME tabloları için INSERT, UPDATE ve DELETE işlemlerini izleyen trigger'lar ISLEM_LOG tablosuna işlem türünü, kayıt kimliğini ve eski/yeni değerleri JSON biçiminde yazar.

# 9. Transaction ve Rollback

sp_checkout işlemi START TRANSACTION ile başlar. Konaklama kaydı kilitlenerek kontrol edilir; ödeme yöntemi ve çıkışın daha önce yapılıp yapılmadığı doğrulanır. Ardından sezon fiyatları ve ek hizmetler üzerinden toplam hesaplanır, konaklama kapatılır, ödeme eklenir, oda 'temizlikte' durumuna alınır ve rezervasyon 'tamamlandi' yapılır. Bütün adımlar başarılıysa COMMIT uygulanır.

İşlem sırasında SQL hatası oluşursa EXIT HANDLER ROLLBACK çalıştırır ve hata yeniden iletilir (RESIGNAL). Böylece işlem adımlarından biri başarısız olduğunda kısmi kayıt bırakılmaması hedeflenir. Başarısız check-out senaryosunda ROLLBACK davranışı test edilmiştir.

# 10. Backend Katmanlı Mimari ve JWT Güvenliği

Backend, Java ve Spring Boot ile geliştirilmiştir. Kaynak kodunda controller, service, repository, entity, dto ve security paketleri bulunmaktadır. Bu yapı, HTTP isteklerinin Controller katmanında karşılanıp iş kurallarının Service katmanında yürütülmesini; veri erişiminin Repository katmanına, veritabanı tablolarının nesne karşılıklarının Entity katmanına ayrılmasını sağlar.

## 10.1. Paket yapısı

• controller: AuthController, RezervasyonController, KonaklamaController, OdaController, RaporController ve diğer API denetleyicileri.

• service: AuthService, RezervasyonService, KonaklamaService, ProsedurService ve diğer iş mantığı sınıfları.

• repository: MisafirRepository, KullaniciRepository, RezervasyonRepository, OdaRepository ve diğer veri erişim arayüzleri.

• entity: Misafir, Kullanici, Rezervasyon, Konaklama, Oda, Odeme, Personel ve diğer veritabanı varlıkları.

• dto: İstek ve yanıt verilerini taşımak için kullanılan veri aktarım sınıfları.

• security: JwtService, JwtFilter ve SecurityConfig sınıfları.

## 10.2. JWT kimlik doğrulama akışı

Kullanıcı giriş isteğini AuthController üzerinden gönderir. AuthService kullanıcı bilgilerini kontrol eder ve başarılı girişte JwtService aracılığıyla imzalı JWT üretir. Token içinde kullanıcı adı (subject), rol, oluşturulma zamanı ve sona erme zamanı bulunur.

İstemci sonraki isteklerde token'ı Authorization başlığında Bearer biçiminde gönderir. JwtFilter token'ı JwtService ile doğrular, içindeki rol bilgisini Spring Security kimlik bağlamına aktarır. SecurityConfig, /api/yonetici/\*\* yollarını YONETICI; /api/resepsiyon/\*\* yollarını RESEPSIYON veya YONETICI; /api/misafir/\*\* yollarını MISAFIR rolüyle sınırlar. Oturum yönetimi STATELESS olarak ayarlanmıştır.

# 11. Genel Değerlendirme

Proje kapsamında otel yönetimi için veritabanı ve bu veritabanıyla çalışan web uygulaması geliştirilmiştir. Misafir, resepsiyon ve yönetici işlemleri farklı arayüzler üzerinden yürütülmektedir. Rezervasyon, konaklama, ödeme, ek hizmet ve oda durumlarıyla ilgili işlemler API uç noktaları üzerinden gerçekleştirilmiş ve Postman ile test edilmiştir. Ayrıca indeksler kullanılarak sorgu performansı incelenmiş, rezervasyon çakışmalarının engellenmesi ve işlem bütünlüğü gibi kontroller gerçekleştirilmiştir.

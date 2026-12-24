# TURKUAZ HOTEL
## VERİTABANI PROJESİ RAPORU

TURKUAZ HOTEL

VERİTABANI PROJESİ RAPORU

Karadeniz Teknik ÜniversitesiYazılım MühendisliğiProje Grubu:Behiye BaştürkHayrunnisa Sancar

2026

## 1. Proje Dosyaları

Proje kapsamında aşağıdaki dosyalar hazırlanmıştır:

Veritabanı tablolarını ve veritabanı nesnelerini içeren SQL dosyaları

Test senaryoları ve örnek verileri içeren SQL dosyaları

Veritabanı yapısını gösteren ER diyagramı (raporun 3. bölümünde)

Java ve Spring Boot ile geliştirilen backend kaynak kodları

HTML, CSS ve JavaScript ile geliştirilen frontend dosyaları

API uç noktalarını test etmek için hazırlanan Postman koleksiyonu

## 2. Proje Bağlantıları ve Kullanılan Teknolojiler

GitHub proje deposu:

https://github.com/behiyebasturk/Otel_veritabani

YouTube sunum videosu: Henüz yüklenmemiştir.

Veritabanı: MySQL

Backend: Java ve Spring Boot

Frontend: HTML, CSS ve JavaScript

API testleri: Postman

Sürüm kontrolü: Git ve GitHub

## 3. Veritabanı Tasarımı, ER Diyagramı ve Normalizasyon

Veritabanı; oda, oda tipi, sezon fiyatı, misafir, kullanıcı, personel, rezervasyon, konaklama, ödeme, ek hizmet, konaklama hizmeti, temizlik kaydı ve işlem logu varlıklarından oluşturulmuştur. Tablolar birincil ve yabancı anahtarlarla ilişkilendirilmiştir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_06.png)

*Şekil 1. Turkuaz Hotel veritabanının ER diyagramı.*

### Normalizasyon

Tasarımda farklı konular ayrı tablolarda tutulmuştur: oda tipi bilgileri ODA_TIPI, oda bilgileri ODA, misafir bilgileri MISAFIR, kullanıcı giriş bilgileri KULLANICI, rezervasyon bilgileri REZERVASYON tablosundadır. Böylece aynı oda tipi veya misafir bilgisi her rezervasyon satırında tekrar edilmez. İlişkiler yabancı anahtarlarla kurulur.

Ek hizmetler EK_HIZMET tablosunda, bir konaklamada alınan hizmetlerin miktarı ve o işlemde uygulanan fiyatı KONAKLAMA_HIZMETI tablosunda saklanır. Sezon fiyatları da oda tipinden ayrı SEZON_FIYATI tablosundadır. Bu ayrım güncelleme tekrarlarını azaltır ve her tablonun kendi anahtarıyla tanımlanan varlığa ait bilgileri tutmasını sağlar. Bu yapı 3NF hedefiyle uyumludur; kesin normal form doğrulaması tüm fonksiyonel bağımlılıkların ayrıca incelenmesini gerektirir.

## 4. Ekran Görüntüleri

### 4.1. Misafir Arayüzü

Misafirler oda türlerini inceleyebilir ve kendi rezervasyonlarını takip edebilir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_13.png)

*Şekil 2. Turkuaz Hotel misafir ana sayfası ve oda arama alanı.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_18.png)

*Şekil 3. Misafir arayüzünde uygun odaların kat ve oda kartlarıyla listelenmesi.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_19.png)

*Şekil 4. Uygun oda kartları ve rezervasyona hazır olunduğunu belirten maskot mesajı.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_01.png)

*Şekil 5. Standart, Deluxe ve Suite oda seçenekleri.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_20.png)

*Şekil 6. Misafirin rezervasyonlarını görüntülediği sayfa.*

### 4.2. Resepsiyon Arayüzü

Resepsiyon panelinde günlük giriş-çıkış bilgileri, rezervasyonlar ve oda durumları görüntülenebilir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_22.png)

*Şekil 7. Resepsiyon ana paneli.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_23.png)

*Şekil 8. Rezervasyon, check-in/check-out, ek hizmet, ödeme ve temizlik işlemleri.*

### 4.3. Yönetici Arayüzü

Yönetici panelinde personel bilgileri yönetilebilir; gelir, doluluk ve oda durumlarına ilişkin raporlar görüntülenebilir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_24.png)

*Şekil 9. Personel yönetimi ekranı.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_25.png)

*Şekil 10. Raporlar ve istatistikler ekranı.*

## 5. İndeksleme ve Performans Analizi

Aynı tarih aralığı ve aynı rezervasyon tablosu kullanılarak yapılan EXPLAIN ANALYZE ölçümlerinde her iki sorgu da 184 satır döndürmüştür. İndeksli sorgu idx_rez_tarih üzerinde Index range scan, indekssiz sorgu ise Table scan kullanmıştır.

Bu ölçümde indeksli sorgu daha kısa süre vermemiştir. Tarih filtresi tablodaki 201 rezervasyonun 184'ünü seçtiği için kayıtların büyük bölümü okunmuştur; bu küçük veri kümesinde tam tablo taraması daha düşük süre üretmiştir. Sonuç, indeksin sorgu planında kullanıldığını gösterir ancak bu veri ve filtre için hız kazancı sağladığını göstermez. Ölçüm süreleri çalıştırma koşullarına göre değişebilir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_09.png)

*Şekil 11. İndeksli sorgunun tam EXPLAIN ANALYZE çıktısı.*

![Turkuaz Hotel ekran görüntüsü](images/gorsel_10.png)

*Şekil 12. İndekssiz sorgunun tam EXPLAIN ANALYZE çıktısı.*

| Sorgu | Erişim planı | Actual time (ms) | Dönen satır |
| --- | --- | --- | --- |
| İndeksli | Index range scan | 0,0399–0,384 | 184 |
| İndekssiz | Table scan + Filter | 0,0393–0,0801 | 184 |

İndeksli sorguda FORCE INDEX (idx_rez_tarih), indekssiz sorguda IGNORE INDEX (idx_rez_tarih) kullanılmıştır. İlk sorgunun planında Index range scan, ikinci sorgunun planında Table scan görülmüştür.

ODA tablosundaki indeksler:

PRIMARY: oda_id

oda_no alanı üzerinde UNIQUE indeks

oda_tipi_id alanı üzerinde indeks

REZERVASYON tablosundaki indeksler:

PRIMARY: rezervasyon_id

misafir_id alanı üzerinde indeks

idx_rez_tarih: giris_tarihi ve cikis_tarihi alanları

idx_rez_oda_tarih: oda_id, giris_tarihi ve cikis_tarihi alanları

## 6. Test Sonuçları

Kritik testlerde çakışan rezervasyonun trigger tarafından engellenmesi, check-out hatasında ROLLBACK uygulanması, ISLEM_LOG kayıtlarının oluşturulması ve rol bazlı erişim kuralları kontrol edilmiştir.

API uç noktaları Postman üzerinden test edilmiştir. Test sonuçları aşağıda özetlenmiştir:

| Test | Sonuç |
| --- | --- |
| Yönetici, resepsiyon ve misafir girişi | Başarılı |
| Hatalı şifre ile giriş | 401 yanıtı alındı |
| Oda listeleme | Başarılı |
| Rezervasyon oluşturma | Başarılı |
| Rezervasyon çakışma kontrolü | Test edildi – çakışan rezervasyon engellendi. |
| Rezervasyon onaylama | Başarılı |
| Check-in işlemi | Başarılı |
| Check-in sonrası oda durumunun güncellenmesi | Oda dolu olarak görüntülendi |
| Ek hizmet ekleme ve ödeme oluşturma | Başarılı |
| Check-out işlemi | Başarılı |
| Başarısız check-out ve ROLLBACK | Test edildi – hata durumunda işlem geri alındı. |
| ISLEM_LOG kayıtları | Doğrulandı – rezervasyon ve ödeme değişiklikleri loglandı. |
| Rol bazlı erişim | Test edildi – yetkisiz erişim reddedildi. |

## 7. Stored Procedure ve View API Testleri

Projede ayrıca sp_checkout prosedürü bulunmaktadır. Bu prosedür, konaklama süresindeki sezon fiyatlarını ve ek hizmetleri hesaba katarak toplam tutarı hesaplar; konaklamayı kapatır, ödeme kaydını oluşturur, oda durumunu ve rezervasyon durumunu günceller.

Stored procedure ve view işlemleri backend API uç noktaları üzerinden Postman ile test edilmiştir. Aşağıdaki isteklerin tamamı HTTP 200 OK yanıtı vermiştir.

### 7.1. Boş oda listeleme prosedürü (sp_bos_oda_listesi)

Boş oda listeleme isteğinde giriş ve çıkış tarihleri, oda tipi ve kişi sayısı parametreleri gönderilmiştir. API yanıtında uygun odalar; oda numarası, kat, tip, kapasite, gece sayısı ve fiyat bilgileriyle listelenmiştir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_14.png)

*Şekil 13. sp_bos_oda_listesi prosedürünün Postman üzerinden başarılı çağrılması.*

### 7.2. Aylık rapor prosedürü (sp_aylik_rapor)

Eylül 2026 dönemi için alınan raporda 20 oda, 600 toplam oda gecesi, 114 dolu oda gecesi ve %19 doluluk oranı dönmüştür. Konaklama geliri 395.300 TL, ek hizmet geliri 7.850 TL, toplam gelir 403.150 TL ve tahsil edilen ödeme 387.200 TL olarak görüntülenmiştir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_15.png)

*Şekil 14. sp_aylik_rapor prosedürünün Postman üzerinden başarılı çağrılması.*

### 7.3. Oda durum view (vw_oda_durum)

Oda durum view üzerinden oda numarası, kat, oda tipi, mevcut durum ve son temizlik tarihi bilgileri API yanıtında görüntülenmiştir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_16.png)

*Şekil 15. vw_oda_durum view sorgusunun Postman üzerinden başarılı çağrılması.*

### 7.4. Bugün giriş-çıkış view (vw_bugun_giris_cikis)

Bugün giriş-çıkış view üzerinden işlem türü, rezervasyon numarası, misafir adı-soyadı, oda numarası ve giriş-çıkış tarihleri görüntülenmiştir.

![Turkuaz Hotel ekran görüntüsü](images/gorsel_17.png)

*Şekil 16. vw_bugun_giris_cikis view sorgusunun Postman üzerinden başarılı çağrılması.*

## 8. Trigger Yapısı

Veritabanında toplam 10 trigger tanımlanmıştır. REZERVASYON tablosundaki BEFORE INSERT ve BEFORE UPDATE trigger'ları, aynı oda için tarihleri çakışan ve iptal edilmemiş rezervasyonları engeller. Çakışma halinde SQL hata mesajı üretilir.

KONAKLAMA tablosuna yeni kayıt eklendiğinde çalışan trigger, ilgili odanın durumunu 'dolu' yapar. Konaklama kaydında gerçek çıkış zamanı boş değerden dolu değere geçtiğinde çalışan trigger ise odanın durumunu 'temizlikte' olarak günceller.

REZERVASYON ve ODEME tabloları için INSERT, UPDATE ve DELETE işlemlerini izleyen trigger'lar ISLEM_LOG tablosuna işlem türünü, kayıt kimliğini ve eski/yeni değerleri JSON biçiminde yazar.

## 9. Transaction ve Rollback

sp_checkout işlemi START TRANSACTION ile başlar. Konaklama kaydı kilitlenerek kontrol edilir; ödeme yöntemi ve çıkışın daha önce yapılıp yapılmadığı doğrulanır. Ardından sezon fiyatları ve ek hizmetler üzerinden toplam hesaplanır, konaklama kapatılır, ödeme eklenir, oda 'temizlikte' durumuna alınır ve rezervasyon 'tamamlandi' yapılır. Bütün adımlar başarılıysa COMMIT uygulanır.

İşlem sırasında SQL hatası oluşursa EXIT HANDLER ROLLBACK çalıştırır ve hata yeniden iletilir (RESIGNAL). Böylece işlem adımlarından biri başarısız olduğunda kısmi kayıt bırakılmaması hedeflenir. Başarısız check-out senaryosunda ROLLBACK davranışı test edilmiştir.

## 10. Backend Katmanlı Mimari ve JWT Güvenliği

Backend, Java ve Spring Boot ile geliştirilmiştir. Kaynak kodunda controller, service, repository, entity, dto ve security paketleri bulunmaktadır. Bu yapı, HTTP isteklerinin Controller katmanında karşılanıp iş kurallarının Service katmanında yürütülmesini; veri erişiminin Repository katmanına, veritabanı tablolarının nesne karşılıklarının Entity katmanına ayrılmasını sağlar.

### 10.1. Paket yapısı

• controller: AuthController, RezervasyonController, KonaklamaController, OdaController, RaporController ve diğer API denetleyicileri.

• service: AuthService, RezervasyonService, KonaklamaService, ProsedurService ve diğer iş mantığı sınıfları.

• repository: MisafirRepository, KullaniciRepository, RezervasyonRepository, OdaRepository ve diğer veri erişim arayüzleri.

• entity: Misafir, Kullanici, Rezervasyon, Konaklama, Oda, Odeme, Personel ve diğer veritabanı varlıkları.

• dto: İstek ve yanıt verilerini taşımak için kullanılan veri aktarım sınıfları.

• security: JwtService, JwtFilter ve SecurityConfig sınıfları.

### 10.2. JWT kimlik doğrulama akışı

Kullanıcı giriş isteğini AuthController üzerinden gönderir. AuthService kullanıcı bilgilerini kontrol eder ve başarılı girişte JwtService aracılığıyla imzalı JWT üretir. Token içinde kullanıcı adı (subject), rol, oluşturulma zamanı ve sona erme zamanı bulunur.

İstemci sonraki isteklerde token'ı Authorization başlığında Bearer biçiminde gönderir. JwtFilter token'ı JwtService ile doğrular, içindeki rol bilgisini Spring Security kimlik bağlamına aktarır. SecurityConfig, /api/yonetici/** yollarını YONETICI; /api/resepsiyon/** yollarını RESEPSIYON veya YONETICI; /api/misafir/** yollarını MISAFIR rolüyle sınırlar. Oturum yönetimi STATELESS olarak ayarlanmıştır.

## 11. Genel Değerlendirme

Proje kapsamında otel yönetimi için veritabanı ve bu veritabanıyla çalışan web uygulaması geliştirilmiştir. Misafir, resepsiyon ve yönetici işlemleri farklı arayüzler üzerinden yürütülmektedir. Rezervasyon, konaklama, ödeme, ek hizmet ve oda durumlarıyla ilgili işlemler API uç noktaları üzerinden gerçekleştirilmiş ve Postman ile test edilmiştir. Ayrıca indeksler kullanılarak sorgu performansı incelenmiş, rezervasyon çakışmalarının engellenmesi ve işlem bütünlüğü gibi kontroller gerçekleştirilmiştir.

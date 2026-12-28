# Turkuaz Hotel – Otel Rezervasyon ve Konaklama Yönetim Sistemi

Karadeniz Teknik Üniversitesi Yazılım Mühendisliği bölümü kapsamında geliştirilen veritabanı projesidir.

## Proje Hakkında

Turkuaz Hotel, otelin rezervasyon, oda, misafir, konaklama, ödeme ve temizlik işlemlerinin yönetilmesini sağlayan bir web uygulamasıdır.

Sistem; misafir, resepsiyon ve yönetici işlemlerini destekler.

## Proje Tanıtım Videosu

[Turkuaz Hotel tanıtım videosunu YouTube'da izleyin](https://youtu.be/8b-zksyJ5Ak)

## Kullanılan Teknolojiler

| Alan | Teknoloji |
|---|---|
| Veritabanı | MySQL 8 |
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| API testleri | Postman |
| Kimlik doğrulama | JWT |
| Sürüm kontrolü | Git, GitHub |

## Proje Yapısı

```text
otelProje/
│
├── backend/
│   ├── src/main/java/com/otel/backend/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── service/
│   │   └── security/
│   ├── src/main/resources/
│   └── pom.xml
│
├── frontend/
│   ├── css/
│   ├── js/
│   └── html dosyalari
│
├── database/
│   ├── otel_db.sql/
│   └── test_senaryolari.sql/
│
├── docs/
│   └── er_diagram.md
│
├── postman/
│
└── README.md
```

## Kurulum ve Çalıştırma

### 1. Veritabanı

`database/otel_db.sql/` klasöründeki betikleri MySQL 8 üzerinde şu sırayla çalıştırın:

`01`, `01b`, `02`, `02a`, `03`, `04a`, `04b`, `06`, `06b`, `07`, `08b`, `09`, `10`, `11`, `12`, `13`, `16`, `17`

Not: `01` numaralı betik `otel_db` veritabanını silip yeniden oluşturur.

### 2. Backend ayarı

`backend/src/main/resources/application-local.properties.example` dosyasını `application-local.properties` adıyla kopyalayın ve doldurun:

```properties
spring.datasource.username=root
spring.datasource.password=MYSQL_SIFRENIZ
jwt.secret=en-az-32-karakterlik-gizli-bir-anahtar
```

### 3. Uygulamayı başlatma

```bash
cd backend
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

Tarayıcıda `http://localhost:8080/index.html` adresini açın.

### Test hesapları

| Rol | Kullanıcı adı | Şifre |
|---|---|---|
| Yönetici | `yonetici1` | `Test123456` |
| Resepsiyon | `resepsiyon1` | `Test123456` |
| Misafir | `testmisafir01` | `Test123456` |

Yönetici paneli: `http://localhost:8080/admin-raporlar.html`

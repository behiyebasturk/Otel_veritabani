# Turkuaz Hotel – Otel Rezervasyon ve Konaklama Yönetim Sistemi

Karadeniz Teknik Üniversitesi Yazılım Mühendisliği bölümü kapsamında geliştirilen veritabanı projesidir.

## Proje Hakkında

Turkuaz Hotel, otelin rezervasyon, oda, misafir, konaklama, ödeme ve temizlik işlemlerinin yönetilmesini sağlayan bir web uygulamasıdır.

Sistem; misafir, resepsiyon ve yönetici işlemlerini destekler.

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
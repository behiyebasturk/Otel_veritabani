USE otel_db;

INSERT IGNORE INTO MISAFIR
(ad, soyad, telefon, eposta, tc_no, dogum_tarihi)
VALUES
('Test', 'Misafir', '5550001122',
 'testmisafir01@example.com', 'TEST2026122001', '2000-05-15');

INSERT IGNORE INTO KULLANICI
(kullanici_adi, sifre, rol, misafir_id, personel_id)
VALUES (
    'yonetici1',
    '$2a$10$73kRsgZBmDlH5DyKB99I1.9NXWZDel1CvrehICr0qSeEmLZPtydYe',
    'yonetici',
    NULL,
    (SELECT personel_id FROM PERSONEL
     WHERE ad = 'Mehmet' AND soyad = 'Kaya'
     AND gorev = 'yonetici' LIMIT 1)
);

INSERT IGNORE INTO KULLANICI
(kullanici_adi, sifre, rol, misafir_id, personel_id)
VALUES (
    'resepsiyon1',
    '$2a$10$daGfjwGwLy/jb8MDkCyTNOdbZDXS4lfeqcIyJXhZEMOCUwWOKderW',
    'resepsiyon',
    NULL,
    (SELECT personel_id FROM PERSONEL
     WHERE ad = 'Ayşe' AND soyad = 'Demir'
     AND gorev = 'resepsiyon' LIMIT 1)
);

INSERT IGNORE INTO KULLANICI
(kullanici_adi, sifre, rol, misafir_id, personel_id)
VALUES (
    'testmisafir01',
    '$2a$10$UYzXarvI/k4erj6Uo5mWNOp9ujSZGjVrZHS1WrX198aK99JqwMazO',
    'misafir',
    (SELECT misafir_id FROM MISAFIR
     WHERE eposta = 'testmisafir01@example.com' LIMIT 1),
    NULL
);

SELECT kullanici_id, kullanici_adi, rol,
       misafir_id, personel_id
FROM KULLANICI
WHERE kullanici_adi IN
('yonetici1', 'resepsiyon1', 'testmisafir01');

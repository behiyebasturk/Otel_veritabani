
package com.otel.backend.repository;

import com.otel.backend.dto.ResepsiyonRezervasyonCevabi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ResepsiyonRezervasyonRepository {

    private final JdbcTemplate jdbcTemplate;

    public ResepsiyonRezervasyonRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ResepsiyonRezervasyonCevabi> listele() {

        String sql = """
            SELECT
                r.rezervasyon_id,
                r.misafir_id,
                m.ad AS misafir_adi,
                m.soyad AS misafir_soyadi,
                m.telefon,
                r.oda_id,
                o.oda_no,
                r.giris_tarihi,
                r.cikis_tarihi,
                r.kisi_sayisi,
                r.durum,
                r.olusturma_tarihi
            FROM REZERVASYON r
            JOIN MISAFIR m
                ON r.misafir_id = m.misafir_id
            JOIN ODA o
                ON r.oda_id = o.oda_id
            ORDER BY
                CASE r.durum
                    WHEN 'beklemede' THEN 0
                    WHEN 'onayli' THEN 1
                    ELSE 2
                END,
                r.giris_tarihi ASC,
                r.rezervasyon_id DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new ResepsiyonRezervasyonCevabi(
                        rs.getInt("rezervasyon_id"),
                        rs.getInt("misafir_id"),
                        rs.getString("misafir_adi"),
                        rs.getString("misafir_soyadi"),
                        rs.getString("telefon"),
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getDate("giris_tarihi").toLocalDate(),
                        rs.getDate("cikis_tarihi").toLocalDate(),
                        rs.getInt("kisi_sayisi"),
                        rs.getString("durum"),
                        rs.getTimestamp("olusturma_tarihi").toLocalDateTime()
                )
        );
    }
}

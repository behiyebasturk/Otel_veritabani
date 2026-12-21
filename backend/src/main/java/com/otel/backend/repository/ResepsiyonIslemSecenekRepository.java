
package com.otel.backend.repository;

import com.otel.backend.dto.ResepsiyonKonaklamaSecenegi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class ResepsiyonIslemSecenekRepository {

    private final JdbcTemplate jdbcTemplate;

    public ResepsiyonIslemSecenekRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ResepsiyonKonaklamaSecenegi> listele() {

        String sql = """
            SELECT
                k.konaklama_id,
                k.rezervasyon_id,
                m.ad AS misafir_adi,
                m.soyad AS misafir_soyadi,
                o.oda_no,
                k.gercek_giris,
                k.gercek_cikis,
                CASE
                    WHEN od.odeme_id IS NULL THEN FALSE
                    ELSE TRUE
                END AS odeme_yapildi
            FROM KONAKLAMA k
            JOIN REZERVASYON r
                ON r.rezervasyon_id = k.rezervasyon_id
            JOIN MISAFIR m
                ON m.misafir_id = r.misafir_id
            JOIN ODA o
                ON o.oda_id = r.oda_id
            LEFT JOIN ODEME od
                ON od.konaklama_id = k.konaklama_id
            ORDER BY k.konaklama_id DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Timestamp giris = rs.getTimestamp("gercek_giris");
            Timestamp cikis = rs.getTimestamp("gercek_cikis");

            return new ResepsiyonKonaklamaSecenegi(
                    rs.getInt("konaklama_id"),
                    rs.getInt("rezervasyon_id"),
                    rs.getString("misafir_adi"),
                    rs.getString("misafir_soyadi"),
                    rs.getString("oda_no"),
                    giris == null ? null : giris.toLocalDateTime(),
                    cikis == null ? null : cikis.toLocalDateTime(),
                    rs.getBoolean("odeme_yapildi")
            );
        });
    }
}

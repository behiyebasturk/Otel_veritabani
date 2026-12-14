
package com.otel.backend.repository;

import com.otel.backend.dto.RezervasyonlarimCevabi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public class RezervasyonDetayRepository {

    private final JdbcTemplate jdbcTemplate;

    public RezervasyonDetayRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<RezervasyonlarimCevabi> rezervasyonlariGetir(Integer misafirId) {

        String sql = """
            WITH RECURSIVE rezervasyon_geceleri AS (

                SELECT
                    r.rezervasyon_id,
                    r.giris_tarihi,
                    r.cikis_tarihi,
                    r.giris_tarihi AS gece
                FROM REZERVASYON r
                WHERE r.misafir_id = ?

                UNION ALL

                SELECT
                    rg.rezervasyon_id,
                    rg.giris_tarihi,
                    rg.cikis_tarihi,
                    DATE_ADD(rg.gece, INTERVAL 1 DAY)
                FROM rezervasyon_geceleri rg
                WHERE rg.gece < DATE_SUB(
                    rg.cikis_tarihi,
                    INTERVAL 1 DAY
                )
            ),

            fiyatlar AS (

                SELECT
                    rg.rezervasyon_id,
                    SUM(
                        COALESCE(sf.gecelik_fiyat, t.temel_fiyat)
                    ) AS toplam_fiyat

                FROM rezervasyon_geceleri rg

                JOIN REZERVASYON r
                    ON r.rezervasyon_id = rg.rezervasyon_id

                JOIN ODA o
                    ON o.oda_id = r.oda_id

                JOIN ODA_TIPI t
                    ON t.oda_tipi_id = o.oda_tipi_id

                LEFT JOIN SEZON_FIYATI sf
                    ON sf.oda_tipi_id = t.oda_tipi_id
                    AND rg.gece BETWEEN sf.baslangic_tarihi
                    AND sf.bitis_tarihi

                GROUP BY rg.rezervasyon_id
            )

            SELECT
                r.rezervasyon_id,
                o.oda_no,
                o.kat,
                t.tip_adi,
                r.giris_tarihi,
                r.cikis_tarihi,
                r.kisi_sayisi,
                DATEDIFF(r.cikis_tarihi, r.giris_tarihi) AS gece_sayisi,
                f.toplam_fiyat,
                ROUND(
                    f.toplam_fiyat /
                    DATEDIFF(r.cikis_tarihi, r.giris_tarihi),
                    2
                ) AS ort_gecelik_fiyat,
                r.durum

            FROM REZERVASYON r

            JOIN ODA o
                ON o.oda_id = r.oda_id

            JOIN ODA_TIPI t
                ON t.oda_tipi_id = o.oda_tipi_id

            JOIN fiyatlar f
                ON f.rezervasyon_id = r.rezervasyon_id

            WHERE r.misafir_id = ?

            ORDER BY r.olusturma_tarihi DESC
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new RezervasyonlarimCevabi(
                        rs.getInt("rezervasyon_id"),
                        rs.getString("oda_no"),
                        rs.getInt("kat"),
                        rs.getString("tip_adi"),
                        rs.getDate("giris_tarihi").toLocalDate(),
                        rs.getDate("cikis_tarihi").toLocalDate(),
                        rs.getInt("kisi_sayisi"),
                        rs.getInt("gece_sayisi"),
                        rs.getBigDecimal("toplam_fiyat"),
                        rs.getBigDecimal("ort_gecelik_fiyat"),
                        rs.getString("durum")
                ),
                misafirId,
                misafirId
        );
    }
}

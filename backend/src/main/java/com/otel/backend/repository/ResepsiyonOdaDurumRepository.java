
package com.otel.backend.repository;

import com.otel.backend.dto.ResepsiyonOdaDurumuCevabi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public class ResepsiyonOdaDurumRepository {

    private final JdbcTemplate jdbcTemplate;

    public ResepsiyonOdaDurumRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ResepsiyonOdaDurumuCevabi> listele() {

        String sql = """
            SELECT
                o.oda_id,
                o.oda_no,
                o.kat,
                ot.tip_adi AS oda_tipi,
                o.durum,
                t.son_temizlik_tarihi,
                COALESCE(t.bekleyen_temizlik_sayisi, 0)
                    AS bekleyen_temizlik_sayisi

            FROM ODA o

            JOIN ODA_TIPI ot
                ON ot.oda_tipi_id = o.oda_tipi_id

            LEFT JOIN (
                SELECT
                    oda_id,
                    MAX(
                        CASE
                            WHEN durum = 'yapildi' THEN tarih
                        END
                    ) AS son_temizlik_tarihi,

                    SUM(
                        CASE
                            WHEN durum = 'bekliyor' THEN 1
                            ELSE 0
                        END
                    ) AS bekleyen_temizlik_sayisi

                FROM TEMIZLIK_KAYDI
                GROUP BY oda_id
            ) t
                ON t.oda_id = o.oda_id

            ORDER BY
                CAST(o.oda_no AS UNSIGNED),
                o.oda_no
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Date temizlikTarihi =
                    rs.getDate("son_temizlik_tarihi");

            return new ResepsiyonOdaDurumuCevabi(
                    rs.getInt("oda_id"),
                    rs.getString("oda_no"),
                    rs.getInt("kat"),
                    rs.getString("oda_tipi"),
                    rs.getString("durum"),
                    temizlikTarihi == null
                            ? null
                            : temizlikTarihi.toLocalDate(),
                    rs.getInt("bekleyen_temizlik_sayisi")
            );
        });
    }
}

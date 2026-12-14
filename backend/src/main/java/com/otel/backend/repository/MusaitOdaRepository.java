
package com.otel.backend.repository;

import com.otel.backend.dto.MusaitOdaCevabi;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Repository
public class MusaitOdaRepository {

    private final JdbcTemplate jdbcTemplate;

    public MusaitOdaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MusaitOdaCevabi> musaitOdalar(
            LocalDate giris,
            LocalDate cikis,
            String tip,
            int kisiSayisi) {

        String sql = "CALL sp_bos_oda_listesi(?, ?, ?, ?)";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new MusaitOdaCevabi(
                        rs.getInt("oda_id"),
                        rs.getString("oda_no"),
                        rs.getInt("kat"),
                        rs.getString("tip_adi"),
                        rs.getInt("kapasite"),
                        rs.getInt("gece_sayisi"),
                        rs.getBigDecimal("toplam_fiyat"),
                        rs.getBigDecimal("ort_gecelik_fiyat")
                ),
                Date.valueOf(giris),
                Date.valueOf(cikis),
                tip,
                kisiSayisi
        );
    }
}

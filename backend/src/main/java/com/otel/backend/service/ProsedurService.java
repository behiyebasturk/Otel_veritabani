package com.otel.backend.service;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ProsedurService {

    private final JdbcTemplate jdbc;

    public ProsedurService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    
    
    public List<Map<String, Object>> bosOdalar(LocalDate giris, LocalDate cikis,
                                               String tip, int kisi) {
        try {
            return jdbc.queryForList("CALL sp_bos_oda_listesi(?, ?, ?, ?)",
                    giris, cikis, tip, kisi);
        } catch (DataAccessException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMostSpecificCause().getMessage());
   
        }
    }

    public Map<String, Object> aylikRapor(int yil, int ay) {
        try {
            List<Map<String, Object>> sonuc =
                    jdbc.queryForList("CALL sp_aylik_rapor(?, ?)", yil, ay);
            return sonuc.isEmpty() ? Map.of() : sonuc.get(0);
        } catch (DataAccessException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMostSpecificCause().getMessage());
        }
    }
    
    public List<Map<String, Object>> bugunGirisCikis() {
        return jdbc.queryForList("SELECT * FROM vw_bugun_giris_cikis");
    }

    
    public List<Map<String, Object>> odaDurum() {
        return jdbc.queryForList("SELECT * FROM vw_oda_durum");
    }
 
}
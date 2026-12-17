package com.otel.backend.controller;

import com.otel.backend.service.ProsedurService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
public class RaporController {

    private final ProsedurService service;

    public RaporController(ProsedurService service) {
        this.service = service;
    }

      @GetMapping("/api/odalar/bos")
    public List<Map<String, Object>> bosOdalar(
            @RequestParam("giris") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam("cikis") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis,
            @RequestParam(value = "tip", required = false) String tip,
            @RequestParam(value = "kisi", defaultValue = "1") int kisi) {
        return service.bosOdalar(giris, cikis, tip, kisi);
    }
      @GetMapping("/api/yonetici/raporlar/aylik")
    public Map<String, Object> aylikRapor(@RequestParam("yil") int yil,
                                          @RequestParam("ay") int ay) {
        return service.aylikRapor(yil, ay);
    }
        @GetMapping("/api/resepsiyon/bugun-giris-cikis")
    public List<Map<String, Object>> bugunGirisCikis() {
        return service.bugunGirisCikis();
    }

    @GetMapping("/api/resepsiyon/oda-durum")
    public List<Map<String, Object>> odaDurum() {
        return service.odaDurum();
    }
}


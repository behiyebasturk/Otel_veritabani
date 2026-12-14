
package com.otel.backend.controller;

import com.otel.backend.dto.MusaitOdaCevabi;
import com.otel.backend.service.MusaitOdaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/odalar")
public class MusaitOdaController {

    private final MusaitOdaService service;

    public MusaitOdaController(MusaitOdaService service) {
        this.service = service;
    }

    @GetMapping("/musait")
    public List<MusaitOdaCevabi> musaitOdalar(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate giris,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate cikis,

            @RequestParam(required = false)
            String tip,

            @RequestParam
            int kisiSayisi) {

        return service.musaitOdalar(
                giris, cikis, tip, kisiSayisi
        );
    }
}

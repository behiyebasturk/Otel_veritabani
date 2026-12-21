
package com.otel.backend.controller;

import com.otel.backend.dto.ResepsiyonRezervasyonCevabi;
import com.otel.backend.service.ResepsiyonRezervasyonService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/rezervasyonlar")
public class ResepsiyonRezervasyonListeController {

    private final ResepsiyonRezervasyonService service;

    public ResepsiyonRezervasyonListeController(
            ResepsiyonRezervasyonService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ResepsiyonRezervasyonCevabi>> listele(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.listele(authentication.getName())
        );
    }
}

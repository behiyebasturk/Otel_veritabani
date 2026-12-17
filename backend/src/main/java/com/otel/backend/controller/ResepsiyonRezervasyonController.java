
package com.otel.backend.controller;

import com.otel.backend.entity.Rezervasyon;
import com.otel.backend.service.RezervasyonService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resepsiyon/rezervasyon")
public class ResepsiyonRezervasyonController {

    private final RezervasyonService rezervasyonService;

    public ResepsiyonRezervasyonController(
            RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    // REZERVASYON ONAYLA
    @PutMapping("/{id}/onayla")
    public ResponseEntity<?> rezervasyonOnayla(
            @PathVariable Integer id,
            Authentication authentication) {

        try {
            Rezervasyon rezervasyon =
                    rezervasyonService.rezervasyonuOnayla(
                            id,
                            authentication.getName());

            return ResponseEntity.ok(rezervasyon);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

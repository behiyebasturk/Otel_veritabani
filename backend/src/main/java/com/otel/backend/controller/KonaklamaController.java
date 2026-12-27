package com.otel.backend.controller;

import com.otel.backend.entity.Konaklama;
import com.otel.backend.service.KonaklamaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resepsiyon/konaklama")
public class KonaklamaController {

    private final KonaklamaService konaklamaService;

    public KonaklamaController(KonaklamaService konaklamaService) {
        this.konaklamaService = konaklamaService;
    }

    
    @PostMapping("/{rezervasyonId}/check-in")
    public ResponseEntity<?> checkIn(
            @PathVariable Integer rezervasyonId,
            Authentication authentication) {

        try {
            Konaklama konaklama = konaklamaService.checkIn(
                    rezervasyonId,
                    authentication.getName()
            );

            return ResponseEntity.ok(konaklama);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{rezervasyonId}/tutar")
    public ResponseEntity<?> tutar(@PathVariable Integer rezervasyonId) {
        try {
            return ResponseEntity.ok(konaklamaService.tutarHesapla(rezervasyonId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/{rezervasyonId}/check-out")
    public ResponseEntity<?> checkOut(
            @PathVariable Integer rezervasyonId,
            @RequestParam String odemeYontemi,
            Authentication authentication) {

        try {
            Konaklama konaklama = konaklamaService.checkOut(
                    rezervasyonId,
                    odemeYontemi,
                    authentication.getName()
            );

            return ResponseEntity.ok(konaklama);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
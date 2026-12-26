
package com.otel.backend.controller;

import com.otel.backend.dto.RezervasyonIstegi;
import com.otel.backend.dto.RezervasyonlarimCevabi;
import com.otel.backend.entity.Rezervasyon;
import com.otel.backend.entity.Konaklama;
import com.otel.backend.service.RezervasyonService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/misafir/rezervasyon")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;

    public RezervasyonController(
            RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    // REZERVASYON OLUŞTUR
    @PostMapping
    public ResponseEntity<?> rezervasyonOlustur(
            @RequestBody RezervasyonIstegi istek,
            Authentication authentication) {

        try {
            Rezervasyon rezervasyon =
                    rezervasyonService.rezervasyonOlustur(
                            istek,
                            authentication.getName());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(rezervasyon);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // REZERVASYONLARIMI LİSTELE
    @GetMapping
    public ResponseEntity<?> rezervasyonlarimiGetir(
            Authentication authentication) {

        try {
            List<RezervasyonlarimCevabi> rezervasyonlar =
                    rezervasyonService.rezervasyonlarimiGetir(
                            authentication.getName());

            return ResponseEntity.ok(rezervasyonlar);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // REZERVASYON İPTAL ET
    @PutMapping("/{id}/iptal")
    public ResponseEntity<?> rezervasyonIptalEt(
            @PathVariable Integer id,
            Authentication authentication) {

        try {
            rezervasyonService.rezervasyonuIptalEt(
                    id,
                    authentication.getName());

            return ResponseEntity.ok(
                    "Rezervasyon başarıyla iptal edildi.");

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GEÇMİŞ KONAKLAMALARIMI GETİR
    @GetMapping("/gecmis-konaklamalar")
    public ResponseEntity<?> gecmisKonaklamalarimiGetir(
            Authentication authentication) {

        try {
            List<RezervasyonlarimCevabi> konaklamalar =
                    rezervasyonService.gecmisKonaklamalariGetir(
                            authentication.getName());

            return ResponseEntity.ok(konaklamalar);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

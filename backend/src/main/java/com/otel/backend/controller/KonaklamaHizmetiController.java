
package com.otel.backend.controller;

import com.otel.backend.dto.KonaklamaEkHizmetIstegi;
import com.otel.backend.entity.KonaklamaHizmeti;
import com.otel.backend.service.KonaklamaHizmetiService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/konaklama")
public class KonaklamaHizmetiController {

    private final KonaklamaHizmetiService hizmetService;

    public KonaklamaHizmetiController(
            KonaklamaHizmetiService hizmetService) {
        this.hizmetService = hizmetService;
    }

    // EK HİZMET EKLEME
    @PostMapping("/{konaklamaId}/ek-hizmet")
    public ResponseEntity<?> ekHizmetEkle(
            @PathVariable Integer konaklamaId,
            @RequestBody KonaklamaEkHizmetIstegi istek,
            Authentication authentication) {

        try {
            KonaklamaHizmeti hizmet =
                    hizmetService.ekHizmetEkle(
                            konaklamaId,
                            istek,
                            authentication.getName()
                    );

            return ResponseEntity.ok(hizmet);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    // EK HİZMETLERİ LİSTELEME
    @GetMapping("/{konaklamaId}/ek-hizmetler")
    public ResponseEntity<?> ekHizmetleriGetir(
            @PathVariable Integer konaklamaId,
            Authentication authentication) {

        try {
            List<KonaklamaHizmeti> hizmetler =
                    hizmetService.ekHizmetleriGetir(
                            konaklamaId,
                            authentication.getName()
                    );

            return ResponseEntity.ok(hizmetler);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
}

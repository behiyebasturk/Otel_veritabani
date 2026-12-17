
package com.otel.backend.controller;

import com.otel.backend.entity.Odeme;
import com.otel.backend.service.OdemeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/konaklama")
public class OdemeController {

    private final OdemeService odemeService;

    public OdemeController(OdemeService odemeService) {
        this.odemeService = odemeService;
    }

    @PostMapping("/{konaklamaId}/odeme")
    public ResponseEntity<?> odemeOlustur(
            @PathVariable Integer konaklamaId,
            @RequestParam String odemeYontemi,
            Authentication authentication) {

        try {
            Odeme odeme = odemeService.odemeOlustur(
                    konaklamaId,
                    odemeYontemi,
                    authentication.getName()
            );

            return ResponseEntity.ok(odeme);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{konaklamaId}/odemeler")
    public ResponseEntity<?> odemeleriGetir(
            @PathVariable Integer konaklamaId,
            Authentication authentication) {

        try {
            List<Odeme> odemeler = odemeService.odemeleriGetir(
                    konaklamaId,
                    authentication.getName()
            );

            return ResponseEntity.ok(odemeler);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

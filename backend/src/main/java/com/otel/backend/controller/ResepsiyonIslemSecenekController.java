
package com.otel.backend.controller;

import com.otel.backend.dto.ResepsiyonKonaklamaSecenegi;
import com.otel.backend.entity.EkHizmet;
import com.otel.backend.service.ResepsiyonIslemSecenekService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/secenekler")
public class ResepsiyonIslemSecenekController {

    private final ResepsiyonIslemSecenekService service;

    public ResepsiyonIslemSecenekController(
            ResepsiyonIslemSecenekService service) {

        this.service = service;
    }

    @GetMapping("/konaklamalar")
    public ResponseEntity<List<ResepsiyonKonaklamaSecenegi>> konaklamalariGetir(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.konaklamalariGetir(authentication.getName())
        );
    }

    @GetMapping("/ek-hizmetler")
    public ResponseEntity<List<EkHizmet>> ekHizmetleriGetir(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.ekHizmetleriGetir(authentication.getName())
        );
    }
}

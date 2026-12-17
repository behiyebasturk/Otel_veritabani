
package com.otel.backend.controller;

import com.otel.backend.dto.ResepsiyonOdaDurumuCevabi;
import com.otel.backend.service.ResepsiyonOdaDurumService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/odalar")
public class ResepsiyonOdaDurumController {

    private final ResepsiyonOdaDurumService service;

    public ResepsiyonOdaDurumController(
            ResepsiyonOdaDurumService service) {

        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ResepsiyonOdaDurumuCevabi>> listele(
            Authentication authentication) {

        return ResponseEntity.ok(
                service.listele(authentication.getName())
        );
    }
}

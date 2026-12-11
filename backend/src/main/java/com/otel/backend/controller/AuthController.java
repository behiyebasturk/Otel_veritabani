package com.otel.backend.controller;

import com.otel.backend.dto.KayitIstegi;
import com.otel.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.otel.backend.dto.GirisCevabi;
import com.otel.backend.dto.GirisIstegi;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")


public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/kayit")
    public ResponseEntity<Map<String, String>> kayit (@RequestBody KayitIstegi istek) {
        authService.kayitOl(istek);
        return ResponseEntity.status(HttpStatus.CREATED)
               .body(Map.of("mesaj","Kayit basarili"));
    }
    @PostMapping("/giris")
    public GirisCevabi giris(@RequestBody GirisIstegi istek) {
        return authService.giris(istek);
    }

    
}

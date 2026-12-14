package com.otel.backend.controller;

import com.otel.backend.dto.SezonFiyatiIstegi;
import com.otel.backend.entity.SezonFiyati;
import com.otel.backend.service.SezonFiyatiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/yonetici/sezon-fiyatlari")
public class SezonFiyatiController {

    private final SezonFiyatiService service;

    public SezonFiyatiController(SezonFiyatiService service) {
        this.service = service;
    }

    @GetMapping
    public List<SezonFiyati> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public SezonFiyati getir(@PathVariable Integer id) {
        return service.getir(id);
    }

    @PostMapping
    public ResponseEntity<SezonFiyati> olustur(@RequestBody SezonFiyatiIstegi istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.olustur(istek));
    }

    @PutMapping("/{id}")
    public SezonFiyati guncelle(@PathVariable Integer id, @RequestBody SezonFiyatiIstegi istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Integer id) {
        service.sil(id);
        return ResponseEntity.noContent().build();
    }
}
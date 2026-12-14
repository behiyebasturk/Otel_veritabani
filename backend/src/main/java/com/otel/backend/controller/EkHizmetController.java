package com.otel.backend.controller;

import com.otel.backend.dto.EkHizmetIstegi;
import com.otel.backend.entity.EkHizmet;
import com.otel.backend.service.EkHizmetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/yonetici/ek-hizmetler")
public class EkHizmetController {

    private final EkHizmetService service;

    public EkHizmetController(EkHizmetService service) {
        this.service = service;
    }

    @GetMapping
    public List<EkHizmet> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public EkHizmet getir(@PathVariable Integer id) {
        return service.getir(id);
    }

    @PostMapping
    public ResponseEntity<EkHizmet> olustur(@RequestBody EkHizmetIstegi istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.olustur(istek));
    }

    @PutMapping("/{id}")
    public EkHizmet guncelle(@PathVariable Integer id, @RequestBody EkHizmetIstegi istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Integer id) {
        service.sil(id);
        return ResponseEntity.noContent().build();
    }
}
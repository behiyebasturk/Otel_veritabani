package com.otel.backend.controller;

import com.otel.backend.dto.OdaIstegi;
import com.otel.backend.entity.Oda;
import com.otel.backend.service.OdaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/yonetici/odalar")
public class OdaController {

    private final OdaService service;

    public OdaController(OdaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Oda> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public Oda getir(@PathVariable Integer id) {
        return service.getir(id);
    }

    @PostMapping
    public ResponseEntity<Oda> olustur(@RequestBody OdaIstegi istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.olustur(istek));
    }

    @PutMapping("/{id}")
    public Oda guncelle(@PathVariable Integer id, @RequestBody OdaIstegi istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Integer id) {
        service.sil(id);
        return ResponseEntity.noContent().build();
    }
}
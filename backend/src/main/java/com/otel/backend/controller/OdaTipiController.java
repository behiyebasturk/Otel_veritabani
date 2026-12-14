package com.otel.backend.controller;

import com.otel.backend.dto.OdaTipiIstegi;
import com.otel.backend.entity.OdaTipi;
import com.otel.backend.service.OdaTipiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/yonetici/oda-tipleri")
public class OdaTipiController {

    private final OdaTipiService service;

    public OdaTipiController(OdaTipiService service) {
        this.service = service;
    }

    @GetMapping
    public List<OdaTipi> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public OdaTipi getir(@PathVariable Integer id) {
        return service.getir(id);
    }

    @PostMapping
    public ResponseEntity<OdaTipi> olustur(@RequestBody OdaTipiIstegi istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.olustur(istek));
    }

    @PutMapping("/{id}")
    public OdaTipi guncelle(@PathVariable Integer id, @RequestBody OdaTipiIstegi istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Integer id) {
        service.sil(id);
        return ResponseEntity.noContent().build();
    }
}
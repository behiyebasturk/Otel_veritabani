package com.otel.backend.controller;

import com.otel.backend.dto.PersonelIstegi;
import com.otel.backend.entity.Personel;
import com.otel.backend.service.PersonelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/yonetici/personel")
public class PersonelController {

    private final PersonelService service;

    public PersonelController(PersonelService service) {
        this.service = service;
    }

    @GetMapping
    public List<Personel> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public Personel getir(@PathVariable Integer id) {
        return service.getir(id);
    }

    @PostMapping
    public ResponseEntity<Personel> olustur(@RequestBody PersonelIstegi istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.olustur(istek));
    }

    @PutMapping("/{id}")
    public Personel guncelle(@PathVariable Integer id, @RequestBody PersonelIstegi istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Integer id) {
        service.sil(id);
        return ResponseEntity.noContent().build();
    }
}
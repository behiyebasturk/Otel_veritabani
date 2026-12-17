
package com.otel.backend.controller;

import com.otel.backend.entity.TemizlikKaydi;
import com.otel.backend.service.TemizlikService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resepsiyon/temizlik")
public class TemizlikController {

    private final TemizlikService temizlikService;

    public TemizlikController(TemizlikService temizlikService) {
        this.temizlikService = temizlikService;
    }

    // TÜM TEMİZLİK KAYITLARINI GETİR
    @GetMapping
    public ResponseEntity<List<TemizlikKaydi>> listele(
            Authentication authentication) {

        return ResponseEntity.ok(
                temizlikService.listele(authentication.getName())
        );
    }

    // TEMİZLİĞİ TAMAMLA
    @PutMapping("/{id}/tamamla")
    public ResponseEntity<TemizlikKaydi> tamamla(
            @PathVariable Integer id,
            Authentication authentication) {

        return ResponseEntity.ok(
                temizlikService.tamamla(id, authentication.getName())
        );
    }
}


package com.otel.backend.service;

import com.otel.backend.dto.ResepsiyonRezervasyonCevabi;
import com.otel.backend.entity.Kullanici;
import com.otel.backend.entity.Rol;
import com.otel.backend.repository.KullaniciRepository;
import com.otel.backend.repository.ResepsiyonRezervasyonRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResepsiyonRezervasyonService {

    private final ResepsiyonRezervasyonRepository rezervasyonRepository;
    private final KullaniciRepository kullaniciRepository;

    public ResepsiyonRezervasyonService(
            ResepsiyonRezervasyonRepository rezervasyonRepository,
            KullaniciRepository kullaniciRepository) {

        this.rezervasyonRepository = rezervasyonRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Transactional(readOnly = true)
    public List<ResepsiyonRezervasyonCevabi> listele(String kullaniciAdi) {

        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kullanıcı bulunamadı"
                ));

        if (kullanici.getRol() != Rol.resepsiyon &&
            kullanici.getRol() != Rol.yonetici) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bu işlem için yetkiniz yok"
            );
        }

        return rezervasyonRepository.listele();
    }
}

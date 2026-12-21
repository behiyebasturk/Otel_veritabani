
package com.otel.backend.service;

import com.otel.backend.dto.ResepsiyonOdaDurumuCevabi;
import com.otel.backend.entity.Kullanici;
import com.otel.backend.entity.Rol;
import com.otel.backend.repository.KullaniciRepository;
import com.otel.backend.repository.ResepsiyonOdaDurumRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResepsiyonOdaDurumService {

    private final ResepsiyonOdaDurumRepository odaRepository;
    private final KullaniciRepository kullaniciRepository;

    public ResepsiyonOdaDurumService(
            ResepsiyonOdaDurumRepository odaRepository,
            KullaniciRepository kullaniciRepository) {

        this.odaRepository = odaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Transactional(readOnly = true)
    public List<ResepsiyonOdaDurumuCevabi> listele(
            String kullaniciAdi) {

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

        return odaRepository.listele();
    }
}

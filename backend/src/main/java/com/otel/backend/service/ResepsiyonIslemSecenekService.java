
package com.otel.backend.service;

import com.otel.backend.dto.ResepsiyonKonaklamaSecenegi;
import com.otel.backend.entity.EkHizmet;
import com.otel.backend.entity.Kullanici;
import com.otel.backend.entity.Rol;
import com.otel.backend.repository.EkHizmetRepository;
import com.otel.backend.repository.KullaniciRepository;
import com.otel.backend.repository.ResepsiyonIslemSecenekRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResepsiyonIslemSecenekService {

    private final ResepsiyonIslemSecenekRepository secenekRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KullaniciRepository kullaniciRepository;

    public ResepsiyonIslemSecenekService(
            ResepsiyonIslemSecenekRepository secenekRepository,
            EkHizmetRepository ekHizmetRepository,
            KullaniciRepository kullaniciRepository) {

        this.secenekRepository = secenekRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    private void yetkiKontrolEt(String kullaniciAdi) {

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
    }

    @Transactional(readOnly = true)
    public List<ResepsiyonKonaklamaSecenegi> konaklamalariGetir(
            String kullaniciAdi) {

        yetkiKontrolEt(kullaniciAdi);

        return secenekRepository.listele();
    }

    @Transactional(readOnly = true)
    public List<EkHizmet> ekHizmetleriGetir(String kullaniciAdi) {

        yetkiKontrolEt(kullaniciAdi);

        return ekHizmetRepository.findAll();
    }
}

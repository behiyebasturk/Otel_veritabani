package com.otel.backend.service;

import com.otel.backend.dto.PersonelIstegi;
import com.otel.backend.entity.Personel;
import com.otel.backend.repository.PersonelRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PersonelService {

    private final PersonelRepository repository;

    public PersonelService(PersonelRepository repository) {
        this.repository = repository;
    }

    public List<Personel> listele() {
        return repository.findAll();
    }

    public Personel getir(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Personel bulunamadi"));
    }

    public Personel olustur(PersonelIstegi istek) {
        dogrula(istek);
        Personel p = new Personel();
        doldur(p, istek);
        return repository.save(p);
    }

    public Personel guncelle(Integer id, PersonelIstegi istek) {
        dogrula(istek);
        Personel p = getir(id);
        doldur(p, istek);
        return repository.save(p);
    }

    public void sil(Integer id) {
        Personel p = getir(id);
        try {
            repository.delete(p);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu personele bagli kullanici, konaklama veya temizlik kaydi var, silinemez");
        }
    }

    private void doldur(Personel p, PersonelIstegi istek) {
        p.setAd(istek.ad().trim());
        p.setSoyad(istek.soyad().trim());
        p.setGorev(istek.gorev());
        p.setIseGirisTarihi(istek.iseGirisTarihi());
    }

    private void dogrula(PersonelIstegi istek) {
        if (istek.ad() == null || istek.ad().isBlank() || istek.ad().trim().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ad zorunludur (en fazla 50 karakter)");
        }
        if (istek.soyad() == null || istek.soyad().isBlank() || istek.soyad().trim().length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Soyad zorunludur (en fazla 50 karakter)");
        }
        if (istek.gorev() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gorev zorunludur");
        }
        if (istek.iseGirisTarihi() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ise giris tarihi zorunludur");
        }
    }
}
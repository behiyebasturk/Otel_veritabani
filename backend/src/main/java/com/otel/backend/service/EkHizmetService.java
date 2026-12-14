package com.otel.backend.service;

import com.otel.backend.dto.EkHizmetIstegi;
import com.otel.backend.entity.EkHizmet;
import com.otel.backend.repository.EkHizmetRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EkHizmetService {

    private final EkHizmetRepository repository;

    public EkHizmetService(EkHizmetRepository repository) {
        this.repository = repository;
    }

    public List<EkHizmet> listele() {
        return repository.findAll();
    }

    public EkHizmet getir(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ek hizmet bulunamadi"));
    }

    public EkHizmet olustur(EkHizmetIstegi istek) {
        dogrula(istek);
        if (repository.existsByHizmetAdi(istek.hizmetAdi().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu hizmet adi zaten var");
        }
        EkHizmet h = new EkHizmet();
        doldur(h, istek);
        return repository.save(h);
    }

    public EkHizmet guncelle(Integer id, EkHizmetIstegi istek) {
        dogrula(istek);
        EkHizmet h = getir(id);
        if (repository.existsByHizmetAdiAndIdNot(istek.hizmetAdi().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu hizmet adi baska bir kayitta var");
        }
        doldur(h, istek);
        return repository.save(h);
    }

    public void sil(Integer id) {
        EkHizmet h = getir(id);
        try {
            repository.delete(h);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu hizmet konaklama kayitlarinda kullanilmis, silinemez");
        }
    }

    private void doldur(EkHizmet h, EkHizmetIstegi istek) {
        h.setHizmetAdi(istek.hizmetAdi().trim());
        h.setBirimFiyat(istek.birimFiyat());
    }

    private void dogrula(EkHizmetIstegi istek) {
        if (istek.hizmetAdi() == null || istek.hizmetAdi().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hizmet adi zorunludur");
        }
        if (istek.hizmetAdi().trim().length() > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hizmet adi en fazla 60 karakter olabilir");
        }
        if (istek.birimFiyat() == null || istek.birimFiyat().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Birim fiyat 0 veya daha buyuk olmali");
        }
    }
}
package com.otel.backend.service;

import com.otel.backend.dto.OdaTipiIstegi;
import com.otel.backend.entity.OdaTipi;
import com.otel.backend.repository.OdaTipiRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OdaTipiService {

    private final OdaTipiRepository repository;

    public OdaTipiService(OdaTipiRepository repository) {
        this.repository = repository;
    }

    public List<OdaTipi> listele() {
        return repository.findAll();
    }

    public OdaTipi getir(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Oda tipi bulunamadi"));
    }

    public OdaTipi olustur(OdaTipiIstegi istek) {
        dogrula(istek);
        if (repository.existsByTipAdi(istek.tipAdi())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda tipi adi zaten var");
        }
        OdaTipi tip = new OdaTipi();
        doldur(tip, istek);
        return repository.save(tip);
    }

    public OdaTipi guncelle(Integer id, OdaTipiIstegi istek) {
        dogrula(istek);
        OdaTipi tip = getir(id);
        if (repository.existsByTipAdiAndIdNot(istek.tipAdi(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda tipi adi baska bir kayitta var");
        }
        doldur(tip, istek);
        return repository.save(tip);
    }

    public void sil(Integer id) {
        OdaTipi tip = getir(id);
        try {
            repository.delete(tip);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu oda tipine bagli odalar veya sezon fiyatlari var, silinemez");
        }
    }

    private void doldur(OdaTipi tip, OdaTipiIstegi istek) {
        tip.setTipAdi(istek.tipAdi().trim());
        tip.setKapasite(istek.kapasite());
        tip.setAciklama(istek.aciklama());
        tip.setTemelFiyat(istek.temelFiyat());
    }

    private void dogrula(OdaTipiIstegi istek) {
        if (istek.tipAdi() == null || istek.tipAdi().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tip adi zorunludur");
        }
        if (istek.tipAdi().trim().length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tip adi en fazla 30 karakter olabilir");
        }
        if (istek.kapasite() == null || istek.kapasite() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kapasite en az 1 olmali");
        }
        if (istek.temelFiyat() == null || istek.temelFiyat().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Temel fiyat 0 veya daha buyuk olmali");
        }
        if (istek.aciklama() != null && istek.aciklama().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aciklama en fazla 255 karakter olabilir");
        }
    }
}
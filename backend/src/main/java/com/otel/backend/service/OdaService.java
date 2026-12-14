package com.otel.backend.service;

import com.otel.backend.dto.OdaIstegi;
import com.otel.backend.entity.Oda;
import com.otel.backend.entity.OdaDurum;
import com.otel.backend.repository.OdaRepository;
import com.otel.backend.repository.OdaTipiRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OdaService {

    private final OdaRepository repository;
    private final OdaTipiRepository odaTipiRepository;

    public OdaService(OdaRepository repository, OdaTipiRepository odaTipiRepository) {
        this.repository = repository;
        this.odaTipiRepository = odaTipiRepository;
    }

    public List<Oda> listele() {
        return repository.findAll();
    }

    public Oda getir(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Oda bulunamadi"));
    }

    public Oda olustur(OdaIstegi istek) {
        dogrula(istek);
        if (repository.existsByOdaNo(istek.odaNo().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda numarasi zaten var");
        }
        Oda oda = new Oda();
        doldur(oda, istek);
        return repository.save(oda);
    }

    public Oda guncelle(Integer id, OdaIstegi istek) {
        dogrula(istek);
        Oda oda = getir(id);
        if (repository.existsByOdaNoAndIdNot(istek.odaNo().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda numarasi baska bir kayitta var");
        }
        doldur(oda, istek);
        return repository.save(oda);
    }

    public void sil(Integer id) {
        Oda oda = getir(id);
        try {
            repository.delete(oda);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu odaya bagli rezervasyon veya temizlik kaydi var, silinemez");
        }
    }

    private void doldur(Oda oda, OdaIstegi istek) {
        oda.setOdaNo(istek.odaNo().trim());
        oda.setKat(istek.kat());
        oda.setOdaTipiId(istek.odaTipiId());
        oda.setDurum(istek.durum() == null ? OdaDurum.bos : istek.durum());
    }

    private void dogrula(OdaIstegi istek) {
        if (istek.odaNo() == null || istek.odaNo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Oda numarasi zorunludur");
        }
        if (istek.odaNo().trim().length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Oda numarasi en fazla 10 karakter olabilir");
        }
        if (istek.kat() == null || istek.kat() < 0 || istek.kat() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kat 0 ile 100 arasinda olmali");
        }
        if (istek.odaTipiId() == null || !odaTipiRepository.existsById(istek.odaTipiId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz oda tipi");
        }
    }
}
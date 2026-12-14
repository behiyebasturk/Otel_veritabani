package com.otel.backend.service;

import com.otel.backend.dto.SezonFiyatiIstegi;
import com.otel.backend.entity.SezonFiyati;
import com.otel.backend.repository.OdaTipiRepository;
import com.otel.backend.repository.SezonFiyatiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SezonFiyatiService {

    private final SezonFiyatiRepository repository;
    private final OdaTipiRepository odaTipiRepository;

    public SezonFiyatiService(SezonFiyatiRepository repository,
                              OdaTipiRepository odaTipiRepository) {
        this.repository = repository;
        this.odaTipiRepository = odaTipiRepository;
    }

    public List<SezonFiyati> listele() {
        return repository.findAll();
    }

    public SezonFiyati getir(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sezon fiyati bulunamadi"));
    }

    public SezonFiyati olustur(SezonFiyatiIstegi istek) {
        dogrula(istek);
        cakismaKontrol(istek, -1);
        SezonFiyati s = new SezonFiyati();
        doldur(s, istek);
        return repository.save(s);
    }

    public SezonFiyati guncelle(Integer id, SezonFiyatiIstegi istek) {
        dogrula(istek);
        SezonFiyati s = getir(id);
        cakismaKontrol(istek, id);
        doldur(s, istek);
        return repository.save(s);
    }

    public void sil(Integer id) {
        repository.delete(getir(id));
    }

    private void cakismaKontrol(SezonFiyatiIstegi istek, Integer haricId) {
        if (repository.cakisanVarMi(istek.odaTipiId(), istek.baslangicTarihi(),
                istek.bitisTarihi(), haricId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu oda tipi icin secilen tarih araligi baska bir sezonla cakisiyor");
        }
    }

    private void doldur(SezonFiyati s, SezonFiyatiIstegi istek) {
        s.setOdaTipiId(istek.odaTipiId());
        s.setBaslangicTarihi(istek.baslangicTarihi());
        s.setBitisTarihi(istek.bitisTarihi());
        s.setGecelikFiyat(istek.gecelikFiyat());
    }

    private void dogrula(SezonFiyatiIstegi istek) {
        if (istek.odaTipiId() == null || !odaTipiRepository.existsById(istek.odaTipiId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz oda tipi");
        }
        if (istek.baslangicTarihi() == null || istek.bitisTarihi() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Baslangic ve bitis tarihi zorunludur");
        }
        if (istek.bitisTarihi().isBefore(istek.baslangicTarihi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bitis tarihi baslangictan once olamaz");
        }
        if (istek.gecelikFiyat() == null || istek.gecelikFiyat().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecelik fiyat 0 veya daha buyuk olmali");
        }
    }
}
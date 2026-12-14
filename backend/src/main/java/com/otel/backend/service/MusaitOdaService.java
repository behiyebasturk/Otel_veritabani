
package com.otel.backend.service;

import com.otel.backend.dto.MusaitOdaCevabi;
import com.otel.backend.repository.MusaitOdaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MusaitOdaService {

    private final MusaitOdaRepository repository;

    public MusaitOdaService(MusaitOdaRepository repository) {
        this.repository = repository;
    }

    public List<MusaitOdaCevabi> musaitOdalar(
            LocalDate giris,
            LocalDate cikis,
            String tip,
            int kisiSayisi) {

        return repository.musaitOdalar(
                giris, cikis, tip, kisiSayisi
        );
    }
}

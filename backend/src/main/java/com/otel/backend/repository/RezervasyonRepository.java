
package com.otel.backend.repository;

import com.otel.backend.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {

    List<Rezervasyon> findByMisafirIdOrderByOlusturmaTarihiDesc(Integer misafirId);

}

package com.otel.backend.repository;

import com.otel.backend.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaTipiRepository extends JpaRepository<OdaTipi, Integer> {

    boolean existsByTipAdi(String tipAdi);

    boolean existsByTipAdiAndIdNot(String tipAdi, Integer id);
}

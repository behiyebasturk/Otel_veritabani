package com.otel.backend.repository;

import com.otel.backend.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaRepository extends JpaRepository<Oda, Integer> {

    boolean existsByOdaNo(String odaNo);

    boolean existsByOdaNoAndIdNot(String odaNo, Integer id);
}
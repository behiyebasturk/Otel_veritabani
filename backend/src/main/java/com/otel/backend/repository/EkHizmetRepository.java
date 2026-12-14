package com.otel.backend.repository;

import com.otel.backend.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EkHizmetRepository extends JpaRepository<EkHizmet, Integer> {

    boolean existsByHizmetAdi(String hizmetAdi);

    boolean existsByHizmetAdiAndIdNot(String hizmetAdi, Integer id);
}
package com.otel.backend.repository;

import com.otel.backend.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {

    // Ayni oda tipinde, verilen araliga degen baska bir sezon var mi?
    @Query("select count(s) > 0 from SezonFiyati s " +
           "where s.odaTipiId = :tip " +
           "and s.baslangicTarihi <= :bitis " +
           "and s.bitisTarihi >= :baslangic " +
           "and s.id <> :haricId")
    boolean cakisanVarMi(@Param("tip") Integer tip,
                         @Param("baslangic") LocalDate baslangic,
                         @Param("bitis") LocalDate bitis,
                         @Param("haricId") Integer haricId);
}
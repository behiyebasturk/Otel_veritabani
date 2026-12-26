
package com.otel.backend.repository;

import com.otel.backend.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SezonFiyatiRepository
        extends JpaRepository<SezonFiyati, Integer> {

    @Query("""
        SELECT COUNT(s) > 0
        FROM SezonFiyati s
        WHERE s.odaTipiId = :tip
          AND s.baslangicTarihi <= :bitis
          AND s.bitisTarihi >= :baslangic
          AND s.id <> :haricId
    """)
    boolean cakisanVarMi(
            @Param("tip") Integer tip,
            @Param("baslangic") LocalDate baslangic,
            @Param("bitis") LocalDate bitis,
            @Param("haricId") Integer haricId
    );

    @Query("""
        SELECT s
        FROM SezonFiyati s
        WHERE s.odaTipiId = :odaTipiId
          AND s.baslangicTarihi <= :tarih
          AND s.bitisTarihi >= :tarih
    """)
    Optional<SezonFiyati> tariheGoreFiyatGetir(
            @Param("odaTipiId") Integer odaTipiId,
            @Param("tarih") LocalDate tarih
    );
}

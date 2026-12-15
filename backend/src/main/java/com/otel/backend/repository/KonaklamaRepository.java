
package com.otel.backend.repository;

import com.otel.backend.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KonaklamaRepository
        extends JpaRepository<Konaklama, Integer> {

    boolean existsByRezervasyonId(Integer rezervasyonId);

    Optional<Konaklama> findByRezervasyonIdAndGercekCikisIsNull(
            Integer rezervasyonId);

    @Query("""
        SELECT k
        FROM Konaklama k
        JOIN Rezervasyon r ON r.id = k.rezervasyonId
        WHERE r.misafirId = :misafirId
          AND k.gercekCikis IS NOT NULL
        ORDER BY k.gercekCikis DESC
    """)
    List<Konaklama> gecmisKonaklamalariGetir(
            @Param("misafirId") Integer misafirId);
}

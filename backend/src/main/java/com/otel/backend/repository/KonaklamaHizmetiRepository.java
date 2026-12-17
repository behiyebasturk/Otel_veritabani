
package com.otel.backend.repository;

import com.otel.backend.entity.KonaklamaHizmeti;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KonaklamaHizmetiRepository
        extends JpaRepository<KonaklamaHizmeti, Integer> {

    List<KonaklamaHizmeti> findByKonaklamaId(Integer konaklamaId);
}

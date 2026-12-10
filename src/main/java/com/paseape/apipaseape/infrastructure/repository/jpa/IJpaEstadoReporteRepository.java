package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.EstadoReporteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IJpaEstadoReporteRepository extends JpaRepository<EstadoReporteEntity, Integer> {

    List<EstadoReporteEntity> findAllByEstadoOrderByIdAsc(Integer estado);
}

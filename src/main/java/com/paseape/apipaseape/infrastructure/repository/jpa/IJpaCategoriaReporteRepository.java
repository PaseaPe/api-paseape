package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.CategoriaReporteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IJpaCategoriaReporteRepository extends JpaRepository<CategoriaReporteEntity, Integer> {

    List<CategoriaReporteEntity> findAllByEstadoOrderByIdAsc(Integer estado);
}

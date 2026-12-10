package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.TipoPenalidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IJpaTipoPenalidadRepository extends JpaRepository<TipoPenalidadEntity, Integer> {

    TipoPenalidadEntity findByCodigo(String codigo);

    List<TipoPenalidadEntity> findAllByEstado(Integer estado);
}

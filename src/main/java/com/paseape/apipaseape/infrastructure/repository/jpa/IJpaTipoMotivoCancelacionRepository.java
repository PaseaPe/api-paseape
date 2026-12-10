package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.TipoMotivoCancelacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IJpaTipoMotivoCancelacionRepository extends JpaRepository<TipoMotivoCancelacionEntity, Integer> {

    List<TipoMotivoCancelacionEntity> findAllByEstadoOrderByIdAsc(Integer estado);

    List<TipoMotivoCancelacionEntity> findAllByRolAplicableAndEstadoOrderByIdAsc(String rolAplicable, Integer estado);
}

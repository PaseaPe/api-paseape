package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.TipoMotivoCancelacion;

import java.util.List;

public interface ITipoMotivoCancelacionRepository {

    TipoMotivoCancelacion findById(Integer id);

    List<TipoMotivoCancelacion> findAllByEstado(Integer estado);

    List<TipoMotivoCancelacion> findAllByRolAplicableAndEstado(String rolAplicable, Integer estado);
}

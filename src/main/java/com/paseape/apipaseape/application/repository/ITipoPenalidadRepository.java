package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.TipoPenalidad;

import java.util.List;

public interface ITipoPenalidadRepository {

    TipoPenalidad findById(Integer id);

    TipoPenalidad findByCodigo(String codigo);

    List<TipoPenalidad> findAllByEstado(Integer estado);
}

package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.EstadoReporte;

import java.util.List;

public interface IEstadoReporteRepository {

    EstadoReporte findById(Integer id);

    List<EstadoReporte> findAllByEstado(Integer estado);
}

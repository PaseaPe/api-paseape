package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.CategoriaReporte;

import java.util.List;

public interface ICategoriaReporteRepository {

    CategoriaReporte findById(Integer id);

    List<CategoriaReporte> findAllByEstado(Integer estado);
}

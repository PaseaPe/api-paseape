package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IEstadoReporteRepository;
import com.paseape.apipaseape.domain.entity.EstadoReporte;
import com.paseape.apipaseape.infrastructure.entity.EstadoReporteEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IEstadoReporteDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaEstadoReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class EstadoReporteRepository implements IEstadoReporteRepository {

    private final IJpaEstadoReporteRepository jpaRepository;
    private final IEstadoReporteDboMapper mapper;

    @Override
    public EstadoReporte findById(Integer id) {
        if (id == null) {
            return null;
        }
        EstadoReporteEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public List<EstadoReporte> findAllByEstado(Integer estado) {
        if (estado == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByEstadoOrderByIdAsc(estado));
    }
}

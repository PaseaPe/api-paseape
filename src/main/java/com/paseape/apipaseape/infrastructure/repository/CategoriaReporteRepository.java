package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.ICategoriaReporteRepository;
import com.paseape.apipaseape.domain.entity.CategoriaReporte;
import com.paseape.apipaseape.infrastructure.entity.CategoriaReporteEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.ICategoriaReporteDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaCategoriaReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CategoriaReporteRepository implements ICategoriaReporteRepository {

    private final IJpaCategoriaReporteRepository jpaRepository;
    private final ICategoriaReporteDboMapper mapper;

    @Override
    public CategoriaReporte findById(Integer id) {
        if (id == null) {
            return null;
        }
        CategoriaReporteEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public List<CategoriaReporte> findAllByEstado(Integer estado) {
        if (estado == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByEstadoOrderByIdAsc(estado));
    }
}

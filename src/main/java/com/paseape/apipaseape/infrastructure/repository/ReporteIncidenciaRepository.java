package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IReporteIncidenciaRepository;
import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import com.paseape.apipaseape.infrastructure.entity.ReporteIncidenciaEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IReporteIncidenciaDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaReporteIncidenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
@RequiredArgsConstructor
public class ReporteIncidenciaRepository implements IReporteIncidenciaRepository {

    private final IJpaReporteIncidenciaRepository jpaRepository;
    private final IReporteIncidenciaDboMapper mapper;

    @Override
    public ReporteIncidencia save(ReporteIncidencia reporte) {
        if (reporte == null) {
            return null;
        }
        ReporteIncidenciaEntity saved = jpaRepository.save(mapper.toEntity(reporte));
        return mapper.toDomain(saved);
    }

    @Override
    public ReporteIncidencia findById(Long id) {
        if (id == null) {
            return null;
        }
        ReporteIncidenciaEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public ReporteIncidencia findByUuid(String uuid) {
        if (uuid == null || uuid.trim().isEmpty()) {
            return null;
        }
        ReporteIncidenciaEntity entity = jpaRepository.findByUuidWithDetails(uuid.trim());
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public Page<ReporteIncidencia> findByFiltrosPaginado(
            Integer estadoId,
            Integer categoriaId,
            LocalDateTime fechaDesdeUtc,
            LocalDateTime fechaHastaUtc,
            Pageable pageable
    ) {
        if (pageable == null) {
            return Page.empty();
        }
        return jpaRepository.findByFiltrosPaginado(estadoId, categoriaId, fechaDesdeUtc, fechaHastaUtc, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public Page<ReporteIncidencia> findByUsuarioReportanteIdPaginado(
            Long usuarioReportanteId,
            Integer estadoId,
            Pageable pageable
    ) {
        if (usuarioReportanteId == null || pageable == null) {
            return Page.empty();
        }
        return jpaRepository.findByUsuarioReportanteIdPaginado(usuarioReportanteId, estadoId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public long countByCodigoReportePrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return 0L;
        }
        return jpaRepository.countByCodigoReporteStartingWith(prefix.trim());
    }
}

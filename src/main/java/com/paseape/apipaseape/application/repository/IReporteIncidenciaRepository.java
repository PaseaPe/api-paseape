package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface IReporteIncidenciaRepository {

    ReporteIncidencia save(ReporteIncidencia reporte);

    ReporteIncidencia findById(Long id);

    ReporteIncidencia findByUuid(String uuid);

    Page<ReporteIncidencia> findByFiltrosPaginado(
            Integer estadoId,
            Integer categoriaId,
            LocalDateTime fechaDesdeUtc,
            LocalDateTime fechaHastaUtc,
            Pageable pageable
    );

    Page<ReporteIncidencia> findByUsuarioReportanteIdPaginado(
            Long usuarioReportanteId,
            Integer estadoId,
            Pageable pageable
    );

    long countByCodigoReportePrefix(String prefix);
}

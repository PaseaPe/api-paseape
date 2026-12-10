package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IReporteSeguimientoRepository;
import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;
import com.paseape.apipaseape.infrastructure.entity.ReporteSeguimientoEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IReporteSeguimientoDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaReporteSeguimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReporteSeguimientoRepository implements IReporteSeguimientoRepository {

    private final IJpaReporteSeguimientoRepository jpaRepository;
    private final IReporteSeguimientoDboMapper mapper;

    @Override
    public ReporteSeguimiento save(ReporteSeguimiento seguimiento) {
        if (seguimiento == null) {
            return null;
        }
        ReporteSeguimientoEntity saved = jpaRepository.save(mapper.toEntity(seguimiento));
        return mapper.toDomain(saved);
    }

    @Override
    public List<ReporteSeguimiento> findAllByReporteIncidenciaIdOrderByCreadoElAsc(Long reporteIncidenciaId) {
        if (reporteIncidenciaId == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByReporteIncidenciaIdOrderByCreadoElAsc(reporteIncidenciaId));
    }
}

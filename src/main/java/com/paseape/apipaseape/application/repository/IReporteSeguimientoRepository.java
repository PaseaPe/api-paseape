package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;

import java.util.List;

public interface IReporteSeguimientoRepository {

    ReporteSeguimiento save(ReporteSeguimiento seguimiento);

    List<ReporteSeguimiento> findAllByReporteIncidenciaIdOrderByCreadoElAsc(Long reporteIncidenciaId);
}

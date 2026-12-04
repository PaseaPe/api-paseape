package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.ReporteSeguimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IJpaReporteSeguimientoRepository extends JpaRepository<ReporteSeguimientoEntity, Long> {

    @Query("SELECT rs FROM ReporteSeguimientoEntity rs " +
            "JOIN FETCH rs.administrador a " +
            "LEFT JOIN FETCH a.usuario " +
            "JOIN FETCH rs.estadoNuevo " +
            "LEFT JOIN FETCH rs.estadoAnterior " +
            "WHERE rs.reporteIncidencia.id = :reporteIncidenciaId " +
            "ORDER BY rs.creadoEl ASC")
    List<ReporteSeguimientoEntity> findAllByReporteIncidenciaIdOrderByCreadoElAsc(@Param("reporteIncidenciaId") Long reporteIncidenciaId);
}

package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.ReporteIncidenciaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface IJpaReporteIncidenciaRepository extends JpaRepository<ReporteIncidenciaEntity, Long> {

    @Query("SELECT r FROM ReporteIncidenciaEntity r " +
            "JOIN FETCH r.categoriaReporte " +
            "JOIN FETCH r.estadoReporte " +
            "JOIN FETCH r.usuarioReportante " +
            "LEFT JOIN FETCH r.usuarioReportado " +
            "LEFT JOIN FETCH r.solicitudPaseo " +
            "LEFT JOIN FETCH r.administradorAsignado aa " +
            "LEFT JOIN FETCH aa.usuario " +
            "LEFT JOIN FETCH r.folderDigitalDocument " +
            "WHERE r.uuid = :uuid")
    ReporteIncidenciaEntity findByUuidWithDetails(@Param("uuid") String uuid);

    @Query(
            value = "SELECT r FROM ReporteIncidenciaEntity r " +
                    "JOIN FETCH r.categoriaReporte " +
                    "JOIN FETCH r.estadoReporte " +
                    "JOIN FETCH r.usuarioReportante " +
                    "LEFT JOIN FETCH r.usuarioReportado " +
                    "LEFT JOIN FETCH r.solicitudPaseo " +
                    "WHERE (:estadoId IS NULL OR r.estadoReporte.id = :estadoId) " +
                    "AND (:categoriaId IS NULL OR r.categoriaReporte.id = :categoriaId) " +
                    "AND (:fechaDesdeUtc IS NULL OR r.creadoEl >= :fechaDesdeUtc) " +
                    "AND (:fechaHastaUtc IS NULL OR r.creadoEl <= :fechaHastaUtc) " +
                    "ORDER BY r.creadoEl DESC",
            countQuery = "SELECT COUNT(r) FROM ReporteIncidenciaEntity r " +
                    "WHERE (:estadoId IS NULL OR r.estadoReporte.id = :estadoId) " +
                    "AND (:categoriaId IS NULL OR r.categoriaReporte.id = :categoriaId) " +
                    "AND (:fechaDesdeUtc IS NULL OR r.creadoEl >= :fechaDesdeUtc) " +
                    "AND (:fechaHastaUtc IS NULL OR r.creadoEl <= :fechaHastaUtc)"
    )
    Page<ReporteIncidenciaEntity> findByFiltrosPaginado(
            @Param("estadoId") Integer estadoId,
            @Param("categoriaId") Integer categoriaId,
            @Param("fechaDesdeUtc") LocalDateTime fechaDesdeUtc,
            @Param("fechaHastaUtc") LocalDateTime fechaHastaUtc,
            Pageable pageable
    );

    @Query(
            value = "SELECT r FROM ReporteIncidenciaEntity r " +
                    "JOIN FETCH r.categoriaReporte " +
                    "JOIN FETCH r.estadoReporte " +
                    "JOIN FETCH r.usuarioReportante " +
                    "LEFT JOIN FETCH r.usuarioReportado " +
                    "LEFT JOIN FETCH r.solicitudPaseo " +
                    "WHERE r.usuarioReportante.id = :usuarioReportanteId " +
                    "AND (:estadoId IS NULL OR r.estadoReporte.id = :estadoId) " +
                    "ORDER BY r.creadoEl DESC",
            countQuery = "SELECT COUNT(r) FROM ReporteIncidenciaEntity r " +
                    "WHERE r.usuarioReportante.id = :usuarioReportanteId " +
                    "AND (:estadoId IS NULL OR r.estadoReporte.id = :estadoId)"
    )
    Page<ReporteIncidenciaEntity> findByUsuarioReportanteIdPaginado(
            @Param("usuarioReportanteId") Long usuarioReportanteId,
            @Param("estadoId") Integer estadoId,
            Pageable pageable
    );

    long countByCodigoReporteStartingWith(String prefix);
}

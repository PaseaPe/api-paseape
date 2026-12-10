package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.UsuarioSancionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IJpaUsuarioSancionRepository extends JpaRepository<UsuarioSancionEntity, Long> {

    @Query("SELECT s FROM UsuarioSancionEntity s LEFT JOIN FETCH s.usuario WHERE s.uuid = :uuid")
    UsuarioSancionEntity findByUuidWithUsuario(@Param("uuid") String uuid);

    @Query("SELECT s FROM UsuarioSancionEntity s WHERE s.usuario.id = :usuarioId AND s.activa = true ORDER BY s.fechaInicio DESC")
    List<UsuarioSancionEntity> findActivasByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT s FROM UsuarioSancionEntity s JOIN FETCH s.usuario WHERE s.usuario.id = :usuarioId ORDER BY s.fechaInicio DESC")
    Page<UsuarioSancionEntity> findByUsuarioIdPaginado(@Param("usuarioId") Long usuarioId, Pageable pageable);

    @Query("SELECT s FROM UsuarioSancionEntity s JOIN FETCH s.usuario WHERE s.tipoSancion = 'TEMPORAL' AND s.activa = true AND s.fechaFin IS NOT NULL AND s.fechaFin <= :ahoraUtc")
    List<UsuarioSancionEntity> findSancionesTemporalesVencidas(@Param("ahoraUtc") LocalDateTime ahoraUtc);
}

package com.paseape.apipaseape.infrastructure.repository.jpa;

import com.paseape.apipaseape.infrastructure.entity.UsuarioPenalidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IJpaUsuarioPenalidadRepository extends JpaRepository<UsuarioPenalidadEntity, Long> {

    UsuarioPenalidadEntity findByUuid(String uuid);

    boolean existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(Long solicitudPaseoId, Long usuarioId, Integer tipoPenalidadId);

    @Query("SELECT p FROM UsuarioPenalidadEntity p " +
            "JOIN FETCH p.tipoPenalidad " +
            "LEFT JOIN FETCH p.solicitudPaseo " +
            "WHERE p.usuario.id = :usuarioId AND p.anulada = false AND p.fechaExpiracionPuntos > :ahoraUtc " +
            "ORDER BY p.creadoEl DESC")
    List<UsuarioPenalidadEntity> findVigentesByUsuarioId(@Param("usuarioId") Long usuarioId, @Param("ahoraUtc") LocalDateTime ahoraUtc);

    @Query("SELECT COALESCE(SUM(p.puntosAplicados), 0) FROM UsuarioPenalidadEntity p " +
            "WHERE p.usuario.id = :usuarioId AND p.anulada = false AND p.fechaExpiracionPuntos > :ahoraUtc")
    Integer sumPuntosVigentesByUsuarioId(@Param("usuarioId") Long usuarioId, @Param("ahoraUtc") LocalDateTime ahoraUtc);
}

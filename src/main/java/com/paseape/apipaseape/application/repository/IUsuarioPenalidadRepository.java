package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;

import java.time.LocalDateTime;
import java.util.List;

public interface IUsuarioPenalidadRepository {

    UsuarioPenalidad save(UsuarioPenalidad penalidad);

    UsuarioPenalidad findByUuid(String uuid);

    boolean existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(Long solicitudPaseoId, Long usuarioId, Integer tipoPenalidadId);

    List<UsuarioPenalidad> findVigentesByUsuarioId(Long usuarioId, LocalDateTime ahoraUtc);

    int sumPuntosVigentesByUsuarioId(Long usuarioId, LocalDateTime ahoraUtc);
}

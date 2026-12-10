package com.paseape.apipaseape.application.repository;

import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface IUsuarioSancionRepository {

    UsuarioSancion save(UsuarioSancion sancion);

    UsuarioSancion findById(Long id);

    UsuarioSancion findByUuid(String uuid);

    List<UsuarioSancion> findActivasByUsuarioId(Long usuarioId);

    Page<UsuarioSancion> findByUsuarioIdPaginado(Long usuarioId, Pageable pageable);

    List<UsuarioSancion> findSancionesTemporalesVencidas(LocalDateTime ahoraUtc);
}

package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IUsuarioSancionRepository;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.entity.UsuarioSancionEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IUsuarioSancionDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaUsuarioSancionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UsuarioSancionRepository implements IUsuarioSancionRepository {

    private final IJpaUsuarioSancionRepository jpaRepository;
    private final IUsuarioSancionDboMapper mapper;

    @Override
    public UsuarioSancion save(UsuarioSancion sancion) {
        if (sancion == null) {
            return null;
        }
        UsuarioSancionEntity saved = jpaRepository.save(mapper.toEntity(sancion));
        return mapper.toDomain(saved);
    }

    @Override
    public UsuarioSancion findById(Long id) {
        if (id == null) {
            return null;
        }
        UsuarioSancionEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public UsuarioSancion findByUuid(String uuid) {
        if (uuid == null || uuid.trim().isEmpty()) {
            return null;
        }
        UsuarioSancionEntity entity = jpaRepository.findByUuidWithUsuario(uuid.trim());
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public List<UsuarioSancion> findActivasByUsuarioId(Long usuarioId) {
        if (usuarioId == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findActivasByUsuarioId(usuarioId));
    }

    @Override
    public Page<UsuarioSancion> findByUsuarioIdPaginado(Long usuarioId, Pageable pageable) {
        if (usuarioId == null || pageable == null) {
            return Page.empty();
        }
        return jpaRepository.findByUsuarioIdPaginado(usuarioId, pageable).map(mapper::toDomain);
    }

    @Override
    public List<UsuarioSancion> findSancionesTemporalesVencidas(LocalDateTime ahoraUtc) {
        if (ahoraUtc == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findSancionesTemporalesVencidas(ahoraUtc));
    }
}

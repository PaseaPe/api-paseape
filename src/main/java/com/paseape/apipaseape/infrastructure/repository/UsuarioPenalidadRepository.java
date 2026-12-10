package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IUsuarioPenalidadRepository;
import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.infrastructure.entity.UsuarioPenalidadEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IUsuarioPenalidadDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaUsuarioPenalidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UsuarioPenalidadRepository implements IUsuarioPenalidadRepository {

    private final IJpaUsuarioPenalidadRepository jpaRepository;
    private final IUsuarioPenalidadDboMapper mapper;

    @Override
    public UsuarioPenalidad save(UsuarioPenalidad penalidad) {
        if (penalidad == null) {
            return null;
        }
        UsuarioPenalidadEntity saved = jpaRepository.save(mapper.toEntity(penalidad));
        return mapper.toDomain(saved);
    }

    @Override
    public UsuarioPenalidad findByUuid(String uuid) {
        if (uuid == null || uuid.trim().isEmpty()) {
            return null;
        }
        UsuarioPenalidadEntity entity = jpaRepository.findByUuid(uuid.trim());
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public boolean existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(Long solicitudPaseoId, Long usuarioId, Integer tipoPenalidadId) {
        if (solicitudPaseoId == null || usuarioId == null || tipoPenalidadId == null) {
            return false;
        }
        return jpaRepository.existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(solicitudPaseoId, usuarioId, tipoPenalidadId);
    }

    @Override
    public List<UsuarioPenalidad> findVigentesByUsuarioId(Long usuarioId, LocalDateTime ahoraUtc) {
        if (usuarioId == null || ahoraUtc == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findVigentesByUsuarioId(usuarioId, ahoraUtc));
    }

    @Override
    public int sumPuntosVigentesByUsuarioId(Long usuarioId, LocalDateTime ahoraUtc) {
        if (usuarioId == null || ahoraUtc == null) {
            return 0;
        }
        Integer total = jpaRepository.sumPuntosVigentesByUsuarioId(usuarioId, ahoraUtc);
        return total != null ? total : 0;
    }
}

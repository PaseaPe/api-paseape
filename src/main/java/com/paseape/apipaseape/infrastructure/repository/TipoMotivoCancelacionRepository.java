package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.ITipoMotivoCancelacionRepository;
import com.paseape.apipaseape.domain.entity.TipoMotivoCancelacion;
import com.paseape.apipaseape.infrastructure.entity.TipoMotivoCancelacionEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.ITipoMotivoCancelacionDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaTipoMotivoCancelacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TipoMotivoCancelacionRepository implements ITipoMotivoCancelacionRepository {

    private final IJpaTipoMotivoCancelacionRepository jpaRepository;
    private final ITipoMotivoCancelacionDboMapper mapper;

    @Override
    public TipoMotivoCancelacion findById(Integer id) {
        if (id == null) {
            return null;
        }
        TipoMotivoCancelacionEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public List<TipoMotivoCancelacion> findAllByEstado(Integer estado) {
        if (estado == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByEstadoOrderByIdAsc(estado));
    }

    @Override
    public List<TipoMotivoCancelacion> findAllByRolAplicableAndEstado(String rolAplicable, Integer estado) {
        if (rolAplicable == null || rolAplicable.trim().isEmpty() || estado == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByRolAplicableAndEstadoOrderByIdAsc(rolAplicable.trim().toUpperCase(), estado));
    }
}

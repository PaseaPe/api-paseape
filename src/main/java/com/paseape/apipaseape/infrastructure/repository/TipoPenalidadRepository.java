package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.ITipoPenalidadRepository;
import com.paseape.apipaseape.domain.entity.TipoPenalidad;
import com.paseape.apipaseape.infrastructure.entity.TipoPenalidadEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.ITipoPenalidadDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaTipoPenalidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TipoPenalidadRepository implements ITipoPenalidadRepository {

    private final IJpaTipoPenalidadRepository jpaRepository;
    private final ITipoPenalidadDboMapper mapper;

    @Override
    public TipoPenalidad findById(Integer id) {
        if (id == null) {
            return null;
        }
        TipoPenalidadEntity entity = jpaRepository.findById(id).orElse(null);
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public TipoPenalidad findByCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        TipoPenalidadEntity entity = jpaRepository.findByCodigo(codigo.trim().toUpperCase());
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public List<TipoPenalidad> findAllByEstado(Integer estado) {
        if (estado == null) {
            return List.of();
        }
        return mapper.toDomainList(jpaRepository.findAllByEstado(estado));
    }
}

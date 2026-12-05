package com.paseape.apipaseape.infrastructure.repository;

import com.paseape.apipaseape.application.repository.IApplicationParameterRepository;
import com.paseape.apipaseape.domain.entity.ApplicationParameter;
import com.paseape.apipaseape.infrastructure.entity.ApplicationParameterEntity;
import com.paseape.apipaseape.infrastructure.mapper.entity.IApplicationParameterDboMapper;
import com.paseape.apipaseape.infrastructure.repository.jpa.IJpaApplicationParameterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ApplicationParameterRepository implements IApplicationParameterRepository {

    private final IJpaApplicationParameterRepository jpaRepository;
    private final IApplicationParameterDboMapper mapper;

    @Override
    public ApplicationParameter findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        ApplicationParameterEntity entity = jpaRepository.findByName(name.trim());
        return entity != null ? mapper.toDomain(entity) : null;
    }

    @Override
    public ApplicationParameter save(ApplicationParameter parameter) {
        if (parameter == null) {
            return null;
        }
        ApplicationParameterEntity saved = jpaRepository.save(mapper.toEntity(parameter));
        return mapper.toDomain(saved);
    }
}

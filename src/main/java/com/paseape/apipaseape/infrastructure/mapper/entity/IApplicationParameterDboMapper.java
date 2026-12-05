package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.ApplicationParameter;
import com.paseape.apipaseape.infrastructure.entity.ApplicationParameterEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IApplicationParameterDboMapper {

    ApplicationParameter toDomain(ApplicationParameterEntity entity);

    ApplicationParameterEntity toEntity(ApplicationParameter domain);
}

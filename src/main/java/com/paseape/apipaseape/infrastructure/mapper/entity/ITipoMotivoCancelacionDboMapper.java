package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.TipoMotivoCancelacion;
import com.paseape.apipaseape.infrastructure.entity.TipoMotivoCancelacionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ITipoMotivoCancelacionDboMapper {

    TipoMotivoCancelacion toDomain(TipoMotivoCancelacionEntity entity);

    TipoMotivoCancelacionEntity toEntity(TipoMotivoCancelacion domain);

    List<TipoMotivoCancelacion> toDomainList(List<TipoMotivoCancelacionEntity> entities);
}

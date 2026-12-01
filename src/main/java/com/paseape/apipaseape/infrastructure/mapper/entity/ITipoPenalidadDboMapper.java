package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.TipoPenalidad;
import com.paseape.apipaseape.infrastructure.entity.TipoPenalidadEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ITipoPenalidadDboMapper {

    TipoPenalidad toDomain(TipoPenalidadEntity entity);

    TipoPenalidadEntity toEntity(TipoPenalidad domain);

    List<TipoPenalidad> toDomainList(List<TipoPenalidadEntity> entities);
}

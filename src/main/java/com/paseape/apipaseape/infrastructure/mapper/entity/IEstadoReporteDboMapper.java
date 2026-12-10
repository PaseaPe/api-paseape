package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.EstadoReporte;
import com.paseape.apipaseape.infrastructure.entity.EstadoReporteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IEstadoReporteDboMapper {

    EstadoReporte toDomain(EstadoReporteEntity entity);

    EstadoReporteEntity toEntity(EstadoReporte domain);

    List<EstadoReporte> toDomainList(List<EstadoReporteEntity> entities);
}

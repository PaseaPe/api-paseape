package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.CategoriaReporte;
import com.paseape.apipaseape.infrastructure.entity.CategoriaReporteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ICategoriaReporteDboMapper {

    CategoriaReporte toDomain(CategoriaReporteEntity entity);

    CategoriaReporteEntity toEntity(CategoriaReporte domain);

    List<CategoriaReporte> toDomainList(List<CategoriaReporteEntity> entities);
}

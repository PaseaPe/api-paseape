package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import com.paseape.apipaseape.infrastructure.entity.ReporteIncidenciaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {
                ISolicitudPaseoDboMapper.class,
                IUsuarioDboMapper.class,
                ICategoriaReporteDboMapper.class,
                IEstadoReporteDboMapper.class,
                IAdministradorDboMapper.class
        }
)
public interface IReporteIncidenciaDboMapper {

    ReporteIncidencia toDomain(ReporteIncidenciaEntity entity);

    ReporteIncidenciaEntity toEntity(ReporteIncidencia domain);
}

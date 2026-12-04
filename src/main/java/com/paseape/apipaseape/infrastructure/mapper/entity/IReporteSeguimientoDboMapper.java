package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;
import com.paseape.apipaseape.infrastructure.entity.ReporteSeguimientoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {
                IReporteIncidenciaDboMapper.class,
                IAdministradorDboMapper.class,
                IEstadoReporteDboMapper.class
        }
)
public interface IReporteSeguimientoDboMapper {

    ReporteSeguimiento toDomain(ReporteSeguimientoEntity entity);

    ReporteSeguimientoEntity toEntity(ReporteSeguimiento domain);

    List<ReporteSeguimiento> toDomainList(List<ReporteSeguimientoEntity> entities);
}

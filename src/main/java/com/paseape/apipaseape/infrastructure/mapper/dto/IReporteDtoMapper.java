package com.paseape.apipaseape.infrastructure.mapper.dto;

import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteDetalleResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteResumenResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteSeguimientoResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IReporteDtoMapper {

    @Mapping(target = "categoriaId", source = "categoriaReporte.id")
    @Mapping(target = "categoriaDescripcion", source = "categoriaReporte.descripcion")
    @Mapping(target = "prioridadSugerida", source = "categoriaReporte.prioridadSugerida")
    @Mapping(target = "estadoId", source = "estadoReporte.id")
    @Mapping(target = "estadoDescripcion", source = "estadoReporte.descripcion")
    @Mapping(target = "codigoReserva", source = "solicitudPaseo.codigoReserva")
    @Mapping(target = "reportanteNombre", expression = "java(nombreCompleto(reporte.getUsuarioReportante()))")
    @Mapping(target = "reportadoNombre", expression = "java(nombreCompleto(reporte.getUsuarioReportado()))")
    ReporteResumenResDto toResumenResDto(ReporteIncidencia reporte);

    @Mapping(target = "categoriaId", source = "categoriaReporte.id")
    @Mapping(target = "categoriaDescripcion", source = "categoriaReporte.descripcion")
    @Mapping(target = "prioridadSugerida", source = "categoriaReporte.prioridadSugerida")
    @Mapping(target = "estadoId", source = "estadoReporte.id")
    @Mapping(target = "estadoDescripcion", source = "estadoReporte.descripcion")
    @Mapping(target = "solicitudPaseoUuid", source = "solicitudPaseo.uuid")
    @Mapping(target = "codigoReserva", source = "solicitudPaseo.codigoReserva")
    @Mapping(target = "reportanteUuid", source = "usuarioReportante.uuid")
    @Mapping(target = "reportanteNombre", expression = "java(nombreCompleto(reporte.getUsuarioReportante()))")
    @Mapping(target = "reportanteCorreo", source = "usuarioReportante.correo")
    @Mapping(target = "reportadoUuid", source = "usuarioReportado.uuid")
    @Mapping(target = "reportadoNombre", expression = "java(nombreCompleto(reporte.getUsuarioReportado()))")
    @Mapping(target = "reportadoCorreo", source = "usuarioReportado.correo")
    @Mapping(target = "administradorAsignadoNombre", expression = "java(reporte.getAdministradorAsignado() != null ? nombreCompleto(reporte.getAdministradorAsignado().getUsuario()) : null)")
    @Mapping(target = "evidencias", ignore = true)
    @Mapping(target = "seguimientos", ignore = true)
    ReporteDetalleResDto toDetalleResDto(ReporteIncidencia reporte);

    @Mapping(target = "administradorNombre", expression = "java(seguimiento.getAdministrador() != null ? nombreCompleto(seguimiento.getAdministrador().getUsuario()) : null)")
    @Mapping(target = "estadoAnterior", source = "estadoAnterior.descripcion")
    @Mapping(target = "estadoNuevo", source = "estadoNuevo.descripcion")
    ReporteSeguimientoResDto toSeguimientoResDto(ReporteSeguimiento seguimiento);

    default String nombreCompleto(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        String nombres = usuario.getNombres() != null ? usuario.getNombres().trim() : "";
        String apellidos = usuario.getApellidos() != null ? usuario.getApellidos().trim() : "";
        String full = (nombres + " " + apellidos).trim();
        return full.isEmpty() ? null : full;
    }
}

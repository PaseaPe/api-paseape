package com.paseape.apipaseape.infrastructure.mapper.dto;

import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.dto.response.UsuarioPenalidadResDto;
import com.paseape.apipaseape.infrastructure.dto.response.UsuarioSancionResDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ISancionDtoMapper {

    @Mapping(target = "usuarioUuid", source = "usuario.uuid")
    @Mapping(target = "usuarioNombreCompleto", expression = "java(construirNombreUsuario(sancion))")
    UsuarioSancionResDto toSancionResDto(UsuarioSancion sancion);

    @Mapping(target = "codigoPenalidad", source = "tipoPenalidad.codigo")
    @Mapping(target = "descripcionPenalidad", source = "tipoPenalidad.descripcion")
    @Mapping(target = "gravedad", source = "tipoPenalidad.gravedad")
    @Mapping(target = "solicitudPaseoUuid", source = "solicitudPaseo.uuid")
    @Mapping(target = "codigoReserva", source = "solicitudPaseo.codigoReserva")
    UsuarioPenalidadResDto toPenalidadResDto(UsuarioPenalidad penalidad);

    default String construirNombreUsuario(UsuarioSancion sancion) {
        if (sancion == null || sancion.getUsuario() == null) {
            return "";
        }
        String nombres = sancion.getUsuario().getNombres() != null ? sancion.getUsuario().getNombres().trim() : "";
        String apellidos = sancion.getUsuario().getApellidos() != null ? sancion.getUsuario().getApellidos().trim() : "";
        return (nombres + " " + apellidos).trim();
    }
}

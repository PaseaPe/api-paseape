package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.entity.UsuarioSancionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {IUsuarioDboMapper.class, IAdministradorDboMapper.class}
)
public interface IUsuarioSancionDboMapper {

    UsuarioSancion toDomain(UsuarioSancionEntity entity);

    UsuarioSancionEntity toEntity(UsuarioSancion domain);

    List<UsuarioSancion> toDomainList(List<UsuarioSancionEntity> entities);
}

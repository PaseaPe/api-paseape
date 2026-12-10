package com.paseape.apipaseape.infrastructure.mapper.entity;

import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.infrastructure.entity.UsuarioPenalidadEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {
                IUsuarioDboMapper.class,
                ITipoPenalidadDboMapper.class,
                ISolicitudPaseoDboMapper.class,
                IUsuarioSancionDboMapper.class,
                IAdministradorDboMapper.class
        }
)
public interface IUsuarioPenalidadDboMapper {

    UsuarioPenalidad toDomain(UsuarioPenalidadEntity entity);

    UsuarioPenalidadEntity toEntity(UsuarioPenalidad domain);

    List<UsuarioPenalidad> toDomainList(List<UsuarioPenalidadEntity> entities);
}

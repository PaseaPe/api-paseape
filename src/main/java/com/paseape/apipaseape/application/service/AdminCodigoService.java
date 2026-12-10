package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IApplicationParameterRepository;
import com.paseape.apipaseape.domain.entity.ApplicationParameter;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.response.CodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ValidarCodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.util.UtilMethods;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminCodigoService {

    private final IApplicationParameterRepository applicationParameterRepository;

    private final Logger logger = LoggerFactory.getLogger(AdminCodigoService.class);

    @Transactional(readOnly = true)
    public ValidarCodigoAdminResDto validarCodigoAdmin(String codigo) throws BadRequestException {
        ApplicationParameter param = obtenerParametroAdminCode();
        if (codigo == null || !codigo.trim().equals(param.getDescription())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El código de administrador es incorrecto.");
        }
        return ValidarCodigoAdminResDto.builder().valido(Boolean.TRUE).build();
    }

    @Transactional(readOnly = true)
    public CodigoAdminResDto obtenerCodigoAdmin() throws BadRequestException {
        ApplicationParameter param = obtenerParametroAdminCode();
        return toResDtoLima(param);
    }

    @Transactional(rollbackFor = Exception.class)
    public CodigoAdminResDto actualizarCodigoAdmin(String nuevoCodigo) throws BadRequestException {
        ApplicationParameter param = obtenerParametroAdminCode();
        param.setDescription(nuevoCodigo.trim());
        ApplicationParameter actualizado = applicationParameterRepository.save(param);
        logger.info("Código general de administrador actualizado por {}", actualizado.getActualizadoPor());
        return toResDtoLima(actualizado);
    }

    private ApplicationParameter obtenerParametroAdminCode() throws BadRequestException {
        ApplicationParameter param = applicationParameterRepository.findByName(Constant.APP_PARAM_ADMIN_CODE);
        if (param == null || (param.getEstado() != null && param.getEstado() != Constant.ESTADO_LOGICO_ACTIVO)) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el parámetro de código de administrador activo.");
        }
        return param;
    }

    private CodigoAdminResDto toResDtoLima(ApplicationParameter param) {
        return CodigoAdminResDto.builder()
                .uuid(param.getUuid())
                .name(param.getName())
                .codigo(param.getDescription())
                .actualizadoPor(param.getActualizadoPor())
                .actualizadoEl(UtilMethods.convertirUtcALima(param.getActualizadoEl()))
                .build();
    }
}

package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.CodigoAdminReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

@Component
@RequiredArgsConstructor
public class AdminCodigoValidator {

    private final IUsuarioRepository usuarioRepository;
    private final IAdministradorRepository administradorRepository;

    public ResponseDto<?> validateValidarCodigo(CodigoAdminReqDto reqDto) {
        try {
            if (reqDto == null || ObjectUtils.isEmpty(reqDto.getCodigo()) || reqDto.getCodigo().trim().isEmpty()) {
                throw new BadRequestException("El código de administrador es obligatorio.");
            }
        } catch (BadRequestException brex) {
            return BuildErrorForValidation(
                    brex.statusCode != null ? brex.statusCode : StatusCodes.Code400,
                    brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01,
                    brex.getMessage()
            );
        }
        return null;
    }

    public ResponseDto<?> validateObtenerCodigo(String adminEmail) {
        try {
            validateAdminActivo(adminEmail);
        } catch (BadRequestException brex) {
            return BuildErrorForValidation(
                    brex.statusCode != null ? brex.statusCode : StatusCodes.Code400,
                    brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01,
                    brex.getMessage()
            );
        }
        return null;
    }

    public ResponseDto<?> validateActualizarCodigo(String adminEmail, CodigoAdminReqDto reqDto) {
        try {
            validateAdminActivo(adminEmail);
            if (reqDto == null || ObjectUtils.isEmpty(reqDto.getCodigo()) || reqDto.getCodigo().trim().isEmpty()) {
                throw new BadRequestException("El nuevo código de administrador es obligatorio.");
            }
            int len = reqDto.getCodigo().trim().length();
            if (len < Constant.MIN_LONGITUD_CODIGO_ADMIN || len > Constant.MAX_LONGITUD_CODIGO_ADMIN) {
                throw new BadRequestException("El código de administrador debe tener entre "
                        + Constant.MIN_LONGITUD_CODIGO_ADMIN + " y " + Constant.MAX_LONGITUD_CODIGO_ADMIN + " caracteres.");
            }
        } catch (BadRequestException brex) {
            return BuildErrorForValidation(
                    brex.statusCode != null ? brex.statusCode : StatusCodes.Code400,
                    brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01,
                    brex.getMessage()
            );
        }
        return null;
    }

    private void validateAdminActivo(String adminEmail) throws BadRequestException {
        if (ObjectUtils.isEmpty(adminEmail)) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "No se encontró una sesión activa autenticada.");
        }
        Usuario usuario = usuarioRepository.findByCorreo(adminEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }
        if (usuario.getUsuarioEstado() != null
                && !Integer.valueOf(Constant.ID_ACTIVO).equals(usuario.getUsuarioEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "La cuenta de administrador no se encuentra activa.");
        }
        if (usuario.getTipoUsuario() == null
                || !Integer.valueOf(Constant.ID_ADMINISTRADOR).equals(usuario.getTipoUsuario().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo los administradores pueden acceder al código de administrador.");
        }
        Administrador admin = administradorRepository.findByUsuarioId(usuario.getId());
        if (admin == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario autenticado no tiene perfil de administrador.");
        }
    }

    private ResponseDto<?> BuildErrorForValidation(Integer statusCode, String code, String message) {
        ResponseDto<?> error = new ResponseDto<>();
        error.setStatusCode(statusCode);
        error.setCode(code);
        error.setMessage(message);
        return error;
    }
}

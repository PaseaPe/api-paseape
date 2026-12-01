package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.LevantarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class SancionValidator {

    private final IUsuarioRepository usuarioRepository;
    private final IAdministradorRepository administradorRepository;

    private static final Pattern UUID_PATTERN = Pattern.compile(Constant.REGEX_UUID);

    public ResponseDto<?> validateAplicarSancion(
            String adminEmail,
            String usuarioUuid,
            RegistrarSancionReqDto reqDto
    ) {
        try {
            validateAdminActivo(adminEmail);
            validateUuid(usuarioUuid, "usuario");

            if (reqDto == null || ObjectUtils.isEmpty(reqDto.getTipoSancion())) {
                throw new BadRequestException("El tipo de sanción es obligatorio (TEMPORAL o PERMANENTE).");
            }
            String tipo = reqDto.getTipoSancion().trim().toUpperCase();
            if (!Constant.TIPO_SANCION_TEMPORAL.equals(tipo) && !Constant.TIPO_SANCION_PERMANENTE.equals(tipo)) {
                throw new BadRequestException("El tipo de sanción debe ser TEMPORAL o PERMANENTE.");
            }
            if (Constant.TIPO_SANCION_TEMPORAL.equals(tipo)) {
                if (reqDto.getDuracionHoras() == null || reqDto.getDuracionHoras() < 1 || reqDto.getDuracionHoras() > 8760) {
                    throw new BadRequestException("Para sanciones TEMPORAL, duracion_horas es obligatoria (entre 1 y 8760 horas).");
                }
            }
            if (ObjectUtils.isEmpty(reqDto.getMotivo()) || reqDto.getMotivo().trim().length() < 10 || reqDto.getMotivo().trim().length() > 1000) {
                throw new BadRequestException("El motivo de la sanción es obligatorio y debe tener entre 10 y 1000 caracteres.");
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

    public ResponseDto<?> validateLevantarSancion(
            String adminEmail,
            String sancionUuid,
            LevantarSancionReqDto reqDto
    ) {
        try {
            validateAdminActivo(adminEmail);
            validateUuid(sancionUuid, "sanción");

            if (reqDto == null || ObjectUtils.isEmpty(reqDto.getMotivoLevantamiento())
                    || reqDto.getMotivoLevantamiento().trim().length() < 5
                    || reqDto.getMotivoLevantamiento().trim().length() > 255) {
                throw new BadRequestException("El motivo de levantamiento es obligatorio y debe tener entre 5 y 255 caracteres.");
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

    public ResponseDto<?> validateListarSancionesUsuario(
            String adminEmail,
            String usuarioUuid,
            int page,
            int size
    ) {
        try {
            validateAdminActivo(adminEmail);
            validateUuid(usuarioUuid, "usuario");
            if (page < 0) {
                throw new BadRequestException("El parámetro page debe ser mayor o igual a 0.");
            }
            if (size < 1 || size > 50) {
                throw new BadRequestException("El parámetro size debe estar entre 1 y 50.");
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

    public ResponseDto<?> validateObtenerMiEstadoSanciones(String userEmail) {
        try {
            if (ObjectUtils.isEmpty(userEmail)) {
                throw new BadRequestException(MessageCodes.ResponseCodeE01, "No se encontró una sesión activa autenticada.");
            }
            Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
            if (usuario == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
            }
            if (usuario.getTipoUsuario() == null
                    || (!Integer.valueOf(Constant.ID_CLIENTE).equals(usuario.getTipoUsuario().getId())
                    && !Integer.valueOf(Constant.ID_PASEADOR).equals(usuario.getTipoUsuario().getId()))) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo clientes y paseadores cuentan con estado de puntos y sanciones.");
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
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo los administradores pueden ejecutar esta operación.");
        }
        Administrador admin = administradorRepository.findByUsuarioId(usuario.getId());
        if (admin == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario autenticado no tiene perfil de administrador.");
        }
    }

    private void validateUuid(String uuid, String nombreCampo) throws BadRequestException {
        if (ObjectUtils.isEmpty(uuid) || !UUID_PATTERN.matcher(uuid.trim()).matches()) {
            throw new BadRequestException("El identificador UUID de " + nombreCampo + " no es válido.");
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

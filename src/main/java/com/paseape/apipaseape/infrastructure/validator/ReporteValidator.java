package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.ICategoriaReporteRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.CategoriaReporte;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.GestionarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class ReporteValidator {

    private final IUsuarioRepository usuarioRepository;
    private final IAdministradorRepository administradorRepository;
    private final ICategoriaReporteRepository categoriaReporteRepository;

    private static final Pattern UUID_PATTERN = Pattern.compile(Constant.REGEX_UUID);

    public ResponseDto<?> validateCrearReporte(
            String userEmail,
            RegistrarReporteReqDto reqDto,
            List<MultipartFile> evidencias
    ) {
        try {
            if (ObjectUtils.isEmpty(userEmail)) {
                throw new BadRequestException(MessageCodes.ResponseCodeE01, "No se encontró una sesión activa autenticada.");
            }
            Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
            if (usuario == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
            }
            if (usuario.getUsuarioEstado() != null
                    && !Integer.valueOf(Constant.ID_ACTIVO).equals(usuario.getUsuarioEstado().getId())) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR04, "La cuenta de usuario no se encuentra activa.");
            }
            if (usuario.getTipoUsuario() == null
                    || (!Integer.valueOf(Constant.ID_CLIENTE).equals(usuario.getTipoUsuario().getId())
                    && !Integer.valueOf(Constant.ID_PASEADOR).equals(usuario.getTipoUsuario().getId()))) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo clientes y paseadores pueden registrar reportes.");
            }

            if (reqDto == null || reqDto.getCategoriaReporteId() == null) {
                throw new BadRequestException("La categoría del reporte es obligatoria.");
            }
            CategoriaReporte categoria = categoriaReporteRepository.findById(reqDto.getCategoriaReporteId());
            if (categoria == null || (categoria.getEstado() != null && categoria.getEstado() != Constant.ESTADO_LOGICO_ACTIVO)) {
                throw new BadRequestException("La categoría de reporte seleccionada no es válida.");
            }

            if (Boolean.TRUE.equals(categoria.getRequierePaseo())) {
                if (ObjectUtils.isEmpty(reqDto.getSolicitudPaseoUuid())) {
                    throw new BadRequestException("Esta categoría requiere seleccionar la solicitud de paseo relacionada.");
                }
                validateUuid(reqDto.getSolicitudPaseoUuid(), "solicitud de paseo");
            } else if (!ObjectUtils.isEmpty(reqDto.getSolicitudPaseoUuid())) {
                validateUuid(reqDto.getSolicitudPaseoUuid(), "solicitud de paseo");
            }

            if (!ObjectUtils.isEmpty(reqDto.getUsuarioReportadoUuid())) {
                validateUuid(reqDto.getUsuarioReportadoUuid(), "usuario reportado");
            }

            if (ObjectUtils.isEmpty(reqDto.getTitulo())
                    || reqDto.getTitulo().trim().length() < 5
                    || reqDto.getTitulo().trim().length() > 150) {
                throw new BadRequestException("El título del reporte es obligatorio y debe tener entre 5 y 150 caracteres.");
            }
            if (ObjectUtils.isEmpty(reqDto.getDescripcion())
                    || reqDto.getDescripcion().trim().length() < 10
                    || reqDto.getDescripcion().trim().length() > 2000) {
                throw new BadRequestException("La descripción del reporte es obligatoria y debe tener entre 10 y 2000 caracteres.");
            }

            if (evidencias != null) {
                long archivosValidos = evidencias.stream()
                        .filter(f -> f != null && !f.isEmpty())
                        .count();
                if (archivosValidos > Constant.MAX_ARCHIVOS_EVIDENCIA_REPORTE) {
                    throw new BadRequestException("Solo puedes adjuntar hasta " + Constant.MAX_ARCHIVOS_EVIDENCIA_REPORTE + " archivos de evidencia.");
                }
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

    public ResponseDto<?> validateListarSolicitudesReportables(String userEmail) {
        try {
            if (ObjectUtils.isEmpty(userEmail)) {
                throw new BadRequestException(MessageCodes.ResponseCodeE01, "No se encontró una sesión activa autenticada.");
            }
            Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
            if (usuario == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
            }
            if (usuario.getUsuarioEstado() != null
                    && !Integer.valueOf(Constant.ID_ACTIVO).equals(usuario.getUsuarioEstado().getId())) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR04, "La cuenta de usuario no se encuentra activa.");
            }
            if (usuario.getTipoUsuario() == null
                    || (!Integer.valueOf(Constant.ID_CLIENTE).equals(usuario.getTipoUsuario().getId())
                    && !Integer.valueOf(Constant.ID_PASEADOR).equals(usuario.getTipoUsuario().getId()))) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo clientes y paseadores pueden consultar sus paseos reportables.");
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

    public ResponseDto<?> validateListarMisReportes(
            String userEmail,
            Integer estadoId,
            int page,
            int size
    ) {
        try {
            validateUsuarioClienteOPaseadorActivo(userEmail);
            if (estadoId != null && estadoId < 1) {
                throw new BadRequestException("El parámetro estado_id debe ser positivo.");
            }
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

    public ResponseDto<?> validateObtenerMiDetalleReporte(String userEmail, String reporteUuid) {
        try {
            validateUsuarioClienteOPaseadorActivo(userEmail);
            validateUuid(reporteUuid, "reporte");
        } catch (BadRequestException brex) {
            return BuildErrorForValidation(
                    brex.statusCode != null ? brex.statusCode : StatusCodes.Code400,
                    brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01,
                    brex.getMessage()
            );
        }
        return null;
    }

    private void validateUsuarioClienteOPaseadorActivo(String userEmail) throws BadRequestException {
        if (ObjectUtils.isEmpty(userEmail)) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "No se encontró una sesión activa autenticada.");
        }
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }
        if (usuario.getUsuarioEstado() != null
                && !Integer.valueOf(Constant.ID_ACTIVO).equals(usuario.getUsuarioEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "La cuenta de usuario no se encuentra activa.");
        }
        if (usuario.getTipoUsuario() == null
                || (!Integer.valueOf(Constant.ID_CLIENTE).equals(usuario.getTipoUsuario().getId())
                && !Integer.valueOf(Constant.ID_PASEADOR).equals(usuario.getTipoUsuario().getId()))) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo clientes y paseadores pueden consultar sus reportes.");
        }
    }

    public ResponseDto<?> validateListarReportesAdmin(
            String adminEmail,
            Integer estadoId,
            Integer categoriaId,
            int page,
            int size
    ) {
        try {
            validateAdminActivo(adminEmail);
            if (estadoId != null && estadoId < 1) {
                throw new BadRequestException("El parámetro estado_id debe ser positivo.");
            }
            if (categoriaId != null && categoriaId < 1) {
                throw new BadRequestException("El parámetro categoria_id debe ser positivo.");
            }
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

    public ResponseDto<?> validateObtenerDetalleReporte(String adminEmail, String reporteUuid) {
        try {
            validateAdminActivo(adminEmail);
            validateUuid(reporteUuid, "reporte");
        } catch (BadRequestException brex) {
            return BuildErrorForValidation(
                    brex.statusCode != null ? brex.statusCode : StatusCodes.Code400,
                    brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01,
                    brex.getMessage()
            );
        }
        return null;
    }

    public ResponseDto<?> validateGestionarReporte(
            String adminEmail,
            String reporteUuid,
            GestionarReporteReqDto reqDto
    ) {
        try {
            validateAdminActivo(adminEmail);
            validateUuid(reporteUuid, "reporte");

            if (reqDto == null || reqDto.getEstadoNuevoId() == null) {
                throw new BadRequestException("El estado nuevo del reporte es obligatorio.");
            }
            int estadoNuevoId = reqDto.getEstadoNuevoId();
            if (estadoNuevoId != Constant.ID_ESTADO_REPORTE_EN_REVISION
                    && estadoNuevoId != Constant.ID_ESTADO_REPORTE_RESUELTO
                    && estadoNuevoId != Constant.ID_ESTADO_REPORTE_DESESTIMADO) {
                throw new BadRequestException("El estado_nuevo_id debe ser EN_REVISION (2), RESUELTO (3) o DESESTIMADO (4).");
            }
            if (ObjectUtils.isEmpty(reqDto.getComentarioInterno())
                    || reqDto.getComentarioInterno().trim().length() < 5
                    || reqDto.getComentarioInterno().trim().length() > 2000) {
                throw new BadRequestException("El comentario interno es obligatorio y debe tener entre 5 y 2000 caracteres.");
            }
            if (estadoNuevoId == Constant.ID_ESTADO_REPORTE_RESUELTO
                    || estadoNuevoId == Constant.ID_ESTADO_REPORTE_DESESTIMADO) {
                if (ObjectUtils.isEmpty(reqDto.getResolucionResumen())
                        || reqDto.getResolucionResumen().trim().length() < 5) {
                    throw new BadRequestException("El resumen de resolución es obligatorio al cerrar el reporte.");
                }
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
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "Solo los administradores pueden acceder a este módulo.");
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

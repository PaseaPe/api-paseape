package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoRepository;
import com.paseape.apipaseape.application.repository.IUsuarioPenalidadRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.application.repository.IUsuarioSancionRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoEstado;
import com.paseape.apipaseape.domain.entity.TipoNotificacion;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.request.LevantarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.AdminUsuarioSancionesResDto;
import com.paseape.apipaseape.infrastructure.dto.response.EstadoSancionesCuentaResDto;
import com.paseape.apipaseape.infrastructure.dto.response.UsuarioPenalidadResDto;
import com.paseape.apipaseape.infrastructure.dto.response.UsuarioSancionResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.ISancionDtoMapper;
import com.paseape.apipaseape.infrastructure.util.UtilMethods;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SancionService {

    private final IUsuarioSancionRepository usuarioSancionRepository;
    private final IUsuarioPenalidadRepository usuarioPenalidadRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IAdministradorRepository administradorRepository;
    private final INotificacionRepository notificacionRepository;
    private final ISolicitudPaseoRepository solicitudPaseoRepository;
    private final ISancionDtoMapper dtoMapper;

    private final Logger logger = LoggerFactory.getLogger(SancionService.class);

    @Transactional(rollbackFor = Exception.class)
    public UsuarioSancionResDto aplicarSancionManual(
            String adminEmail,
            String usuarioUuid,
            RegistrarSancionReqDto reqDto
    ) throws BadRequestException {
        Usuario adminUsuario = usuarioRepository.findByCorreo(adminEmail.trim().toLowerCase());
        if (adminUsuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el administrador autenticado.");
        }
        Administrador admin = administradorRepository.findByUsuarioId(adminUsuario.getId());
        if (admin == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario autenticado no tiene perfil de administrador.");
        }

        Usuario objetivo = usuarioRepository.findByUuid(usuarioUuid.trim());
        if (objetivo == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario especificado.");
        }
        if (objetivo.getId().equals(adminUsuario.getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No puedes aplicarte una sanción a ti mismo.");
        }
        if (objetivo.getTipoUsuario() != null
                && Integer.valueOf(Constant.ID_ADMINISTRADOR).equals(objetivo.getTipoUsuario().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No es posible sancionar a otro administrador por este módulo.");
        }

        String tipoSancion = reqDto.getTipoSancion().trim().toUpperCase();
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime fechaFin = Constant.TIPO_SANCION_TEMPORAL.equals(tipoSancion)
                ? ahoraUtc.plusHours(reqDto.getDuracionHoras())
                : null;

        UsuarioSancion nueva = UsuarioSancion.builder()
                .uuid(UUID.randomUUID().toString())
                .usuario(objetivo)
                .tipoSancion(tipoSancion)
                .origenSancion(Constant.ORIGEN_SANCION_MANUAL_ADMIN)
                .motivo(reqDto.getMotivo().trim())
                .fechaInicio(ahoraUtc)
                .fechaFin(fechaFin)
                .activa(Boolean.TRUE)
                .reporteIncidenciaId(reqDto.getReporteIncidenciaId())
                .administrador(admin)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        UsuarioSancion guardada = usuarioSancionRepository.save(nueva);

        int nuevoEstadoId = Constant.TIPO_SANCION_PERMANENTE.equals(tipoSancion)
                ? Constant.ID_BLOQUEADO
                : Constant.ID_SUSPENDIDO;
        objetivo.setUsuarioEstado(new UsuarioEstado(nuevoEstadoId));
        usuarioRepository.save(objetivo);

        notificarSancionUsuario(adminUsuario, objetivo, guardada);
        cancelarSolicitudesNoIniciadasPorSancion(objetivo);
        logger.info("Sanción manual {} ({}) aplicada al usuario {} por admin {}",
                guardada.getUuid(), tipoSancion, objetivo.getUuid(), admin.getCodigoEmpleado());

        return toSancionResDtoLima(guardada);
    }

    @Transactional(rollbackFor = Exception.class)
    public UsuarioSancion aplicarSancionAutomatica(
            Usuario usuario,
            int duracionHoras,
            String motivo,
            boolean notificarAdminsBloqueo
    ) {
        if (usuario == null) {
            return null;
        }
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime nuevaFechaFin = ahoraUtc.plusHours(duracionHoras);

        // Si ya existe una sanción activa igual o más larga, no duplicamos otra menor
        List<UsuarioSancion> activas = usuarioSancionRepository.findActivasByUsuarioId(usuario.getId());
        for (UsuarioSancion activa : activas) {
            if (Constant.TIPO_SANCION_PERMANENTE.equals(activa.getTipoSancion())) {
                return activa;
            }
            if (activa.getFechaFin() != null && !activa.getFechaFin().isBefore(nuevaFechaFin)) {
                return activa;
            }
        }

        UsuarioSancion nueva = UsuarioSancion.builder()
                .uuid(UUID.randomUUID().toString())
                .usuario(usuario)
                .tipoSancion(Constant.TIPO_SANCION_TEMPORAL)
                .origenSancion(Constant.ORIGEN_SANCION_AUTOMATICO_PENALIDAD)
                .motivo(motivo)
                .fechaInicio(ahoraUtc)
                .fechaFin(nuevaFechaFin)
                .activa(Boolean.TRUE)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        UsuarioSancion guardada = usuarioSancionRepository.save(nueva);

        if (usuario.getUsuarioEstado() == null
                || !Integer.valueOf(Constant.ID_BLOQUEADO).equals(usuario.getUsuarioEstado().getId())) {
            usuario.setUsuarioEstado(new UsuarioEstado(Constant.ID_SUSPENDIDO));
            usuarioRepository.save(usuario);
        }

        notificarSancionUsuario(null, usuario, guardada);
        cancelarSolicitudesNoIniciadasPorSancion(usuario);

        if (notificarAdminsBloqueo) {
            notificarAdminsEvaluarBloqueo(usuario, guardada);
        }

        logger.warn("Sanción automática {} ({} h) aplicada al usuario {}",
                guardada.getUuid(), duracionHoras, usuario.getUuid());
        return guardada;
    }

    @Transactional(rollbackFor = Exception.class)
    public UsuarioSancionResDto levantarSancion(
            String adminEmail,
            String sancionUuid,
            LevantarSancionReqDto reqDto
    ) throws BadRequestException {
        Usuario adminUsuario = usuarioRepository.findByCorreo(adminEmail.trim().toLowerCase());
        Administrador admin = adminUsuario != null ? administradorRepository.findByUsuarioId(adminUsuario.getId()) : null;
        if (admin == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No se encontró el perfil de administrador.");
        }

        UsuarioSancion sancion = usuarioSancionRepository.findByUuid(sancionUuid.trim());
        if (sancion == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la sanción especificada.");
        }
        if (!Boolean.TRUE.equals(sancion.getActiva())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La sanción ya fue levantada o expiró anteriormente.");
        }

        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        sancion.setActiva(Boolean.FALSE);
        sancion.setLevantadaEl(ahoraUtc);
        sancion.setLevantadaPorAdmin(admin);
        sancion.setMotivoLevantamiento(reqDto.getMotivoLevantamiento().trim());
        UsuarioSancion actualizada = usuarioSancionRepository.save(sancion);

        Usuario afectado = sancion.getUsuario();
        if (afectado != null) {
            List<UsuarioSancion> restantes = usuarioSancionRepository.findActivasByUsuarioId(afectado.getId());
            if (restantes.isEmpty()) {
                afectado.setUsuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO));
                usuarioRepository.save(afectado);
            }
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(adminUsuario)
                    .destinatarioUsuario(afectado)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_CUENTA_SANCIONADA))
                    .titulo(Constant.TITULO_NOTIF_SANCION_LEVANTADA)
                    .mensaje("Tu sanción fue levantada por administración. Motivo: " + actualizada.getMotivoLevantamiento())
                    .referenciaId(actualizada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_USUARIO_SANCION)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        logger.info("Sanción {} levantada por admin {}", actualizada.getUuid(), admin.getCodigoEmpleado());
        return toSancionResDtoLima(actualizada);
    }

    @Transactional(readOnly = true)
    public AdminUsuarioSancionesResDto listarSancionesPorUsuario(
            String usuarioUuid,
            int page,
            int size
    ) throws BadRequestException {
        Usuario objetivo = usuarioRepository.findByUuid(usuarioUuid.trim());
        if (objetivo == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario especificado.");
        }

        Page<UsuarioSancion> pageResult = usuarioSancionRepository.findByUsuarioIdPaginado(
                objetivo.getId(),
                PageRequest.of(page, size)
        );
        List<UsuarioSancionResDto> items = pageResult.getContent().stream()
                .map(this::toSancionResDtoLima)
                .toList();

        EstadoSancionesCuentaResDto estado = construirEstadoSancionesCuenta(objetivo, false);

        return AdminUsuarioSancionesResDto.builder()
                .usuarioUuid(estado.getUsuarioUuid())
                .estadoCuenta(estado.getEstadoCuenta())
                .puntosVigentes(estado.getPuntosVigentes())
                .umbralSuspension24h(estado.getUmbralSuspension24h())
                .umbralSuspension7d(estado.getUmbralSuspension7d())
                .umbralSuspension30d(estado.getUmbralSuspension30d())
                .tieneSancionActiva(estado.getTieneSancionActiva())
                .sancionActiva(estado.getSancionActiva())
                .penalidadesVigentes(estado.getPenalidadesVigentes())
                .mensajeEstado(estado.getMensajeEstado())
                .items(items)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .isFirst(pageResult.isFirst())
                .isLast(pageResult.isLast())
                .hasNext(pageResult.hasNext())
                .hasPrevious(pageResult.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public EstadoSancionesCuentaResDto obtenerMiEstadoSanciones(String userEmail) throws BadRequestException {
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        return construirEstadoSancionesCuenta(usuario, true);
    }

    private EstadoSancionesCuentaResDto construirEstadoSancionesCuenta(Usuario usuario, boolean incluirPaseosEnCurso) {
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        int puntosVigentes = usuarioPenalidadRepository.sumPuntosVigentesByUsuarioId(usuario.getId(), ahoraUtc);
        List<UsuarioPenalidad> penalidades = usuarioPenalidadRepository.findVigentesByUsuarioId(usuario.getId(), ahoraUtc);
        List<UsuarioSancion> sancionesActivas = usuarioSancionRepository.findActivasByUsuarioId(usuario.getId());

        UsuarioSancion sancionActiva = sancionesActivas.isEmpty() ? null : sancionesActivas.get(0);
        if (sancionActiva != null && sancionActiva.getUsuario() == null) {
            sancionActiva.setUsuario(usuario);
        }

        String estadoCuenta = resolverNombreEstadoCuenta(usuario);
        String mensajeEstado = construirMensajeAmigableEstado(estadoCuenta, puntosVigentes, sancionActiva != null);

        List<UsuarioPenalidadResDto> penalidadesDto = penalidades.stream()
                .map(this::toPenalidadResDtoLima)
                .toList();

        List<String> paseosEnCurso = incluirPaseosEnCurso
                ? solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(usuario.getId(), Constant.ID_ESTADO_SOLICITUD_EN_CURSO)
                : List.of();

        return EstadoSancionesCuentaResDto.builder()
                .usuarioUuid(usuario.getUuid())
                .estadoCuenta(estadoCuenta)
                .puntosVigentes(puntosVigentes)
                .umbralSuspension24h(Constant.UMBRAL_PUNTOS_SUSPENSION_24H)
                .umbralSuspension7d(Constant.UMBRAL_PUNTOS_SUSPENSION_7D)
                .umbralSuspension30d(Constant.UMBRAL_PUNTOS_SUSPENSION_30D)
                .tieneSancionActiva(sancionActiva != null)
                .sancionActiva(sancionActiva != null ? toSancionResDtoLima(sancionActiva) : null)
                .penalidadesVigentes(penalidadesDto)
                .paseoEnCursoUuid(paseosEnCurso.isEmpty() ? null : paseosEnCurso.get(0))
                .paseosEnCursoUuids(paseosEnCurso)
                .mensajeEstado(mensajeEstado)
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public int desbloquearSancionesTemporalesVencidas() {
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        List<UsuarioSancion> vencidas = usuarioSancionRepository.findSancionesTemporalesVencidas(ahoraUtc);
        if (vencidas.isEmpty()) {
            return 0;
        }

        int totalDesbloqueadas = 0;
        for (UsuarioSancion sancion : vencidas) {
            sancion.setActiva(Boolean.FALSE);
            usuarioSancionRepository.save(sancion);
            totalDesbloqueadas++;

            Usuario usuario = sancion.getUsuario();
            if (usuario != null) {
                List<UsuarioSancion> otrasActivas = usuarioSancionRepository.findActivasByUsuarioId(usuario.getId());
                if (otrasActivas.isEmpty()
                        && usuario.getUsuarioEstado() != null
                        && Integer.valueOf(Constant.ID_SUSPENDIDO).equals(usuario.getUsuarioEstado().getId())) {
                    usuario.setUsuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO));
                    usuarioRepository.save(usuario);
                    logger.info("Usuario {} reactivado automáticamente tras vencer su sanción temporal {}",
                            usuario.getUuid(), sancion.getUuid());
                }
            }
        }
        return totalDesbloqueadas;
    }

    private void cancelarSolicitudesNoIniciadasPorSancion(Usuario usuarioSancionado) {
        if (usuarioSancionado == null) {
            return;
        }
        List<Integer> estadosCancelables = List.of(
                Constant.ID_ESTADO_SOLICITUD_PENDIENTE,
                Constant.ID_ESTADO_SOLICITUD_ACEPTADA,
                Constant.ID_ESTADO_SOLICITUD_BUSCANDO
        );
        List<SolicitudPaseo> pendientes = solicitudPaseoRepository.findByUsuarioIdAndEstados(
                usuarioSancionado.getId(), estadosCancelables);

        for (SolicitudPaseo solicitud : pendientes) {
            solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_CANCELADA));
            solicitud.setMotivoRechazoCancelacion("Cancelado automáticamente debido a sanción aplicada a la cuenta.");
            SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

            Usuario clienteUsuario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
            Usuario paseadorUsuario = guardada.getPaseador() != null ? guardada.getPaseador().getUsuario() : null;

            Usuario contraparte = null;
            if (clienteUsuario != null && !usuarioSancionado.getId().equals(clienteUsuario.getId())) {
                contraparte = clienteUsuario;
            } else if (paseadorUsuario != null && !usuarioSancionado.getId().equals(paseadorUsuario.getId())) {
                contraparte = paseadorUsuario;
            }

            if (contraparte != null) {
                Notificacion notif = Notificacion.builder()
                        .uuid(UUID.randomUUID().toString())
                        .remitenteUsuario(usuarioSancionado)
                        .destinatarioUsuario(contraparte)
                        .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA))
                        .titulo("Paseo cancelado por suspensión de cuenta")
                        .mensaje("El paseo " + guardada.getCodigoReserva() + " fue cancelado automáticamente porque la otra parte fue sancionada.")
                        .referenciaId(guardada.getId())
                        .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                        .leido(false)
                        .estado(Constant.ESTADO_LOGICO_ACTIVO)
                        .build();
                notificacionRepository.save(notif);
            }
        }
    }

    private void notificarSancionUsuario(Usuario remitente, Usuario destinatario, UsuarioSancion sancion) {
        boolean esPermanente = Constant.TIPO_SANCION_PERMANENTE.equals(sancion.getTipoSancion());
        String titulo = esPermanente ? Constant.TITULO_NOTIF_CUENTA_BLOQUEADA : Constant.TITULO_NOTIF_CUENTA_SUSPENDIDA;
        String detalleVigencia = esPermanente
                ? "Tu cuenta ha sido bloqueada permanentemente."
                : "Tu cuenta ha sido suspendida temporalmente hasta "
                + UtilMethods.convertirUtcALima(sancion.getFechaFin()) + " (hora Lima).";

        Notificacion notificacion = Notificacion.builder()
                .uuid(UUID.randomUUID().toString())
                .remitenteUsuario(remitente)
                .destinatarioUsuario(destinatario)
                .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_CUENTA_SANCIONADA))
                .titulo(titulo)
                .mensaje(detalleVigencia + " Motivo: " + sancion.getMotivo())
                .referenciaId(sancion.getId())
                .referenciaTipo(Constant.REFERENCIA_TIPO_USUARIO_SANCION)
                .leido(false)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        notificacionRepository.save(notificacion);
    }

    private void notificarAdminsEvaluarBloqueo(Usuario usuarioInfractor, UsuarioSancion sancion) {
        List<Administrador> admins = administradorRepository.findAllByEstado(Constant.ESTADO_LOGICO_ACTIVO);
        for (Administrador admin : admins) {
            if (admin.getUsuario() == null) {
                continue;
            }
            Notificacion alerta = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuarioInfractor)
                    .destinatarioUsuario(admin.getUsuario())
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_CUENTA_SANCIONADA))
                    .titulo(Constant.TITULO_NOTIF_ALERTA_BLOQUEO_ADMIN)
                    .mensaje("El usuario " + usuarioInfractor.getCorreo()
                            + " acumuló 10+ puntos o cometió una falta crítica y recibió suspensión preventiva de 30 días. Evalúa bloqueo permanente en HU40.")
                    .referenciaId(sancion.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_USUARIO_SANCION)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(alerta);
        }
    }

    private String resolverNombreEstadoCuenta(Usuario usuario) {
        if (usuario.getUsuarioEstado() == null) {
            return Constant.ESTADO_ACTIVO;
        }
        return switch (usuario.getUsuarioEstado().getId()) {
            case Constant.ID_SUSPENDIDO -> Constant.ESTADO_SUSPENDIDO;
            case Constant.ID_BLOQUEADO -> Constant.ESTADO_BLOQUEADO;
            case Constant.ID_INACTIVO -> Constant.ESTADO_INACTIVO;
            case Constant.ID_PENDIENTE_ACTIVACION -> Constant.ESTADO_PENDIENTE_ACTIVACION;
            default -> Constant.ESTADO_ACTIVO;
        };
    }

    private String construirMensajeAmigableEstado(String estadoCuenta, int puntosVigentes, boolean tieneSancion) {
        if (Constant.ESTADO_BLOQUEADO.equals(estadoCuenta)) {
            return "Tu cuenta se encuentra bloqueada permanentemente. Si consideras que es un error, comunícate con soporte.";
        }
        if (tieneSancion || Constant.ESTADO_SUSPENDIDO.equals(estadoCuenta)) {
            return "Tu cuenta tiene una suspensión temporal activa. Cuando termine el plazo, se reactivará automáticamente.";
        }
        if (puntosVigentes == 0) {
            return "¡Todo en orden! No tienes puntos de penalidad ni sanciones activas.";
        }
        int faltantes = Constant.UMBRAL_PUNTOS_SUSPENSION_24H - puntosVigentes;
        if (faltantes > 0) {
            return "Tienes " + puntosVigentes + " punto(s) vigente(s). Si mantienes buen cumplimiento, vencerán automáticamente. A los 4 puntos se aplica una suspensión de 24 horas.";
        }
        return "Tienes " + puntosVigentes + " punto(s) vigente(s).";
    }

    private UsuarioSancionResDto toSancionResDtoLima(UsuarioSancion sancion) {
        UsuarioSancionResDto dto = dtoMapper.toSancionResDto(sancion);
        if (dto != null) {
            dto.setFechaInicio(UtilMethods.convertirUtcALima(dto.getFechaInicio()));
            dto.setFechaFin(UtilMethods.convertirUtcALima(dto.getFechaFin()));
            dto.setLevantadaEl(UtilMethods.convertirUtcALima(dto.getLevantadaEl()));
            dto.setCreadoEl(UtilMethods.convertirUtcALima(dto.getCreadoEl()));
        }
        return dto;
    }

    private UsuarioPenalidadResDto toPenalidadResDtoLima(UsuarioPenalidad penalidad) {
        UsuarioPenalidadResDto dto = dtoMapper.toPenalidadResDto(penalidad);
        if (dto != null) {
            dto.setFechaExpiracionPuntos(UtilMethods.convertirUtcALima(dto.getFechaExpiracionPuntos()));
            dto.setCreadoEl(UtilMethods.convertirUtcALima(dto.getCreadoEl()));
        }
        return dto;
    }
}

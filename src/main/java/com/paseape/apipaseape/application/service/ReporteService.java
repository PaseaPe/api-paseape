package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.ICategoriaReporteRepository;
import com.paseape.apipaseape.application.repository.IEstadoReporteRepository;
import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.IReporteIncidenciaRepository;
import com.paseape.apipaseape.application.repository.IReporteSeguimientoRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.CategoriaReporte;
import com.paseape.apipaseape.domain.entity.EstadoReporte;
import com.paseape.apipaseape.domain.entity.FolderDigitalDocument;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.TipoNotificacion;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.request.GestionarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.DocumentUrlResDto;
import com.paseape.apipaseape.infrastructure.dto.response.PageResponseDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteDetalleResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteResumenResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteSeguimientoResDto;
import com.paseape.apipaseape.infrastructure.dto.response.SolicitudReportableResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.IReporteDtoMapper;
import com.paseape.apipaseape.infrastructure.util.UtilMethods;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final IReporteIncidenciaRepository reporteIncidenciaRepository;
    private final IReporteSeguimientoRepository reporteSeguimientoRepository;
    private final ICategoriaReporteRepository categoriaReporteRepository;
    private final IEstadoReporteRepository estadoReporteRepository;
    private final ISolicitudPaseoRepository solicitudPaseoRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IAdministradorRepository administradorRepository;
    private final INotificacionRepository notificacionRepository;
    private final DigitalDocumentService digitalDocumentService;
    private final PenalidadService penalidadService;
    private final IReporteDtoMapper dtoMapper;

    private final Logger logger = LoggerFactory.getLogger(ReporteService.class);

    @Transactional(rollbackFor = Exception.class)
    public ReporteDetalleResDto crearReporte(
            String userEmail,
            RegistrarReporteReqDto reqDto,
            List<MultipartFile> evidencias
    ) throws BadRequestException {
        Usuario reportante = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (reportante == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        CategoriaReporte categoria = categoriaReporteRepository.findById(reqDto.getCategoriaReporteId());
        if (categoria == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la categoría de reporte.");
        }

        EstadoReporte estadoInicial = estadoReporteRepository.findById(Constant.ID_ESTADO_REPORTE_PENDIENTE);
        if (estadoInicial == null) {
            estadoInicial = EstadoReporte.builder()
                    .id(Constant.ID_ESTADO_REPORTE_PENDIENTE)
                    .descripcion("PENDIENTE")
                    .esTerminal(false)
                    .build();
        }

        SolicitudPaseo solicitud = null;
        if (StringUtils.hasText(reqDto.getSolicitudPaseoUuid())) {
            solicitud = solicitudPaseoRepository.findByUuidWithDetails(reqDto.getSolicitudPaseoUuid().trim());
            if (solicitud == null) {
                solicitud = solicitudPaseoRepository.findByUuid(reqDto.getSolicitudPaseoUuid().trim());
            }
            if (solicitud == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo especificada.");
            }
            boolean esClienteDeSolicitud = solicitud.getCliente() != null
                    && solicitud.getCliente().getUsuario() != null
                    && reportante.getId().equals(solicitud.getCliente().getUsuario().getId());
            boolean esPaseadorDeSolicitud = solicitud.getPaseador() != null
                    && solicitud.getPaseador().getUsuario() != null
                    && reportante.getId().equals(solicitud.getPaseador().getUsuario().getId());
            if (!esClienteDeSolicitud && !esPaseadorDeSolicitud) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No participaste en la solicitud de paseo especificada.");
            }
        }

        Usuario reportado = null;
        if (StringUtils.hasText(reqDto.getUsuarioReportadoUuid())) {
            reportado = usuarioRepository.findByUuid(reqDto.getUsuarioReportadoUuid().trim());
            if (reportado == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró al usuario reportado especificado.");
            }
            if (reportado.getId().equals(reportante.getId())) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No puedes reportarte a ti mismo.");
            }
        } else if (solicitud != null) {
            if (solicitud.getCliente() != null && solicitud.getCliente().getUsuario() != null
                    && reportante.getId().equals(solicitud.getCliente().getUsuario().getId())
                    && solicitud.getPaseador() != null) {
                reportado = solicitud.getPaseador().getUsuario();
            } else if (solicitud.getPaseador() != null && solicitud.getPaseador().getUsuario() != null
                    && reportante.getId().equals(solicitud.getPaseador().getUsuario().getId())
                    && solicitud.getCliente() != null) {
                reportado = solicitud.getCliente().getUsuario();
            }
        }

        String reporteUuid = UUID.randomUUID().toString();
        String codigoReporte = generarCodigoReporte();
        FolderDigitalDocument folder = digitalDocumentService.subirEvidenciasReporte(reporteUuid, evidencias);

        ReporteIncidencia nuevo = ReporteIncidencia.builder()
                .uuid(reporteUuid)
                .codigoReporte(codigoReporte)
                .solicitudPaseo(solicitud)
                .usuarioReportante(reportante)
                .usuarioReportado(reportado)
                .categoriaReporte(categoria)
                .estadoReporte(estadoInicial)
                .titulo(reqDto.getTitulo().trim())
                .descripcion(reqDto.getDescripcion().trim())
                .folderDigitalDocument(folder)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        ReporteIncidencia guardado = reporteIncidenciaRepository.save(nuevo);
        notificarNuevoReporte(reportante, guardado);

        logger.info("Reporte {} creado por usuario {} en categoría {}",
                guardado.getCodigoReporte(), reportante.getUuid(), categoria.getDescripcion());

        return construirDetalleLima(guardado, List.of());
    }

    @Transactional(readOnly = true)
    public List<SolicitudReportableResDto> listarSolicitudesReportables(String userEmail) throws BadRequestException {
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        List<Integer> estadosReportables = List.of(
                Constant.ID_ESTADO_SOLICITUD_ACEPTADA,
                Constant.ID_ESTADO_SOLICITUD_CANCELADA,
                Constant.ID_ESTADO_SOLICITUD_EN_CURSO,
                Constant.ID_ESTADO_SOLICITUD_FINALIZADA
        );

        List<SolicitudPaseo> solicitudes = solicitudPaseoRepository
                .findSolicitudesReportablesByUsuarioId(usuario.getId(), estadosReportables);

        DateTimeFormatter fechaFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return solicitudes.stream().map(s -> {
            LocalDateTime fechaLima = UtilMethods.convertirUtcALima(s.getCreadoEl());
            String fechaTexto = fechaLima != null
                    ? fechaLima.format(fechaFormatter)
                    : (s.getFechaProgramada() != null ? s.getFechaProgramada().format(fechaFormatter) : "-");

            boolean esCliente = s.getCliente() != null
                    && s.getCliente().getUsuario() != null
                    && usuario.getId().equals(s.getCliente().getUsuario().getId());

            Usuario contraparte = esCliente
                    ? (s.getPaseador() != null ? s.getPaseador().getUsuario() : null)
                    : (s.getCliente() != null ? s.getCliente().getUsuario() : null);

            String contraparteNombre = dtoMapper.nombreCompleto(contraparte);
            String estadoDesc = s.getSolicitudPaseoEstado() != null
                    ? s.getSolicitudPaseoEstado().getDescripcion()
                    : "";

            return SolicitudReportableResDto.builder()
                    .uuid(s.getUuid())
                    .codigoReserva(s.getCodigoReserva())
                    .fecha(fechaLima)
                    .estadoId(s.getSolicitudPaseoEstado() != null ? s.getSolicitudPaseoEstado().getId() : null)
                    .estadoDescripcion(estadoDesc)
                    .contraparteUuid(contraparte != null ? contraparte.getUuid() : null)
                    .contraparteNombre(contraparteNombre)
                    .etiquetaCombo(s.getCodigoReserva() + " - " + fechaTexto + " - " + estadoDesc)
                    .build();
        }).toList();
    }

    @Transactional(readOnly = true)
    public PageResponseDto<ReporteResumenResDto> listarMisReportes(
            String userEmail,
            Integer estadoId,
            int page,
            int size
    ) throws BadRequestException {
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Page<ReporteIncidencia> pageResult = reporteIncidenciaRepository.findByUsuarioReportanteIdPaginado(
                usuario.getId(), estadoId, PageRequest.of(page, size)
        );
        List<ReporteResumenResDto> items = pageResult.getContent().stream()
                .map(this::toResumenResDtoLima)
                .toList();

        return PageResponseDto.<ReporteResumenResDto>builder()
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
    public ReporteDetalleResDto obtenerMiDetalleReporte(String userEmail, String reporteUuid) throws BadRequestException {
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        ReporteIncidencia reporte = reporteIncidenciaRepository.findByUuid(reporteUuid.trim());
        if (reporte == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el reporte especificado.");
        }
        if (reporte.getUsuarioReportante() == null || !usuario.getId().equals(reporte.getUsuarioReportante().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No tiene permisos para ver este reporte.");
        }

        List<ReporteSeguimiento> seguimientosVisibles = reporteSeguimientoRepository
                .findAllByReporteIncidenciaIdOrderByCreadoElAsc(reporte.getId())
                .stream()
                .filter(s -> Boolean.TRUE.equals(s.getVisibleUsuario()))
                .toList();

        return construirDetalleLima(reporte, seguimientosVisibles);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<ReporteResumenResDto> listarReportesAdmin(
            Integer estadoId,
            Integer categoriaId,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            int page,
            int size
    ) {
        LocalDateTime fechaDesdeUtc = fechaDesde != null
                ? fechaDesde.atStartOfDay().atZone(ZoneId.of("America/Lima"))
                .withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime()
                : null;
        LocalDateTime fechaHastaUtc = fechaHasta != null
                ? fechaHasta.atTime(LocalTime.MAX).atZone(ZoneId.of("America/Lima"))
                .withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime()
                : null;

        Page<ReporteIncidencia> pageResult = reporteIncidenciaRepository.findByFiltrosPaginado(
                estadoId, categoriaId, fechaDesdeUtc, fechaHastaUtc, PageRequest.of(page, size)
        );
        List<ReporteResumenResDto> items = pageResult.getContent().stream()
                .map(this::toResumenResDtoLima)
                .toList();

        return PageResponseDto.<ReporteResumenResDto>builder()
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
    public ReporteDetalleResDto obtenerDetalleReporte(String reporteUuid) throws BadRequestException {
        ReporteIncidencia reporte = reporteIncidenciaRepository.findByUuid(reporteUuid.trim());
        if (reporte == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el reporte especificado.");
        }
        List<ReporteSeguimiento> seguimientos = reporteSeguimientoRepository
                .findAllByReporteIncidenciaIdOrderByCreadoElAsc(reporte.getId());
        return construirDetalleLima(reporte, seguimientos);
    }

    @Transactional(rollbackFor = Exception.class)
    public ReporteDetalleResDto gestionarReporte(
            String adminEmail,
            String reporteUuid,
            GestionarReporteReqDto reqDto
    ) throws BadRequestException {
        Usuario adminUsuario = usuarioRepository.findByCorreo(adminEmail.trim().toLowerCase());
        Administrador admin = adminUsuario != null ? administradorRepository.findByUsuarioId(adminUsuario.getId()) : null;
        if (admin == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario autenticado no tiene perfil de administrador.");
        }

        ReporteIncidencia reporte = reporteIncidenciaRepository.findByUuid(reporteUuid.trim());
        if (reporte == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el reporte especificado.");
        }
        if (reporte.getEstadoReporte() != null && Boolean.TRUE.equals(reporte.getEstadoReporte().getEsTerminal())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El reporte ya se encuentra cerrado y no puede volver a gestionarse.");
        }

        EstadoReporte estadoNuevo = estadoReporteRepository.findById(reqDto.getEstadoNuevoId());
        if (estadoNuevo == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el estado de reporte destino.");
        }

        EstadoReporte estadoAnterior = reporte.getEstadoReporte();
        reporte.setAdministradorAsignado(admin);
        reporte.setEstadoReporte(estadoNuevo);

        if (Boolean.TRUE.equals(estadoNuevo.getEsTerminal())) {
            reporte.setFechaResolucion(LocalDateTime.now(ZoneOffset.UTC));
            reporte.setResolucionResumen(reqDto.getResolucionResumen().trim());
        }
        ReporteIncidencia reporteActualizado = reporteIncidenciaRepository.save(reporte);

        ReporteSeguimiento seguimiento = ReporteSeguimiento.builder()
                .uuid(UUID.randomUUID().toString())
                .reporteIncidencia(reporteActualizado)
                .administrador(admin)
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(estadoNuevo)
                .comentarioInterno(reqDto.getComentarioInterno().trim())
                .visibleUsuario(Boolean.TRUE.equals(reqDto.getVisibleUsuario()))
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        reporteSeguimientoRepository.save(seguimiento);

        if (Boolean.TRUE.equals(estadoNuevo.getEsTerminal()) || Boolean.TRUE.equals(reqDto.getVisibleUsuario())) {
            notificarActualizacionReporte(adminUsuario, reporteActualizado, estadoNuevo, reqDto);
        }

        if (Boolean.TRUE.equals(reqDto.getAplicarPenalidadGrave())
                && Integer.valueOf(Constant.ID_ESTADO_REPORTE_RESUELTO).equals(estadoNuevo.getId())
                && reporteActualizado.getUsuarioReportado() != null) {
            penalidadService.registrarPenalidad(
                    reporteActualizado.getUsuarioReportado(),
                    Constant.COD_PENALIDAD_REPORTE_GRAVE,
                    reporteActualizado.getSolicitudPaseo(),
                    Constant.ORIGEN_DETECCION_REPORTE,
                    reqDto.getResolucionResumen() != null ? reqDto.getResolucionResumen().trim() : reqDto.getComentarioInterno().trim()
            );
        }

        List<ReporteSeguimiento> seguimientos = reporteSeguimientoRepository
                .findAllByReporteIncidenciaIdOrderByCreadoElAsc(reporteActualizado.getId());
        logger.info("Reporte {} gestionado a estado {} por admin {}",
                reporteActualizado.getCodigoReporte(), estadoNuevo.getDescripcion(), admin.getCodigoEmpleado());
        return construirDetalleLima(reporteActualizado, seguimientos);
    }

    private String generarCodigoReporte() {
        String periodo = YearMonth.now(ZoneId.of("America/Lima")).format(DateTimeFormatter.ofPattern("yyyyMM"));
        String prefix = "REP-" + periodo + "-";
        long correlativo = reporteIncidenciaRepository.countByCodigoReportePrefix(prefix) + 1;
        return prefix + String.format("%04d", correlativo);
    }

    private void notificarNuevoReporte(Usuario reportante, ReporteIncidencia reporte) {
        Notificacion notifUsuario = Notificacion.builder()
                .uuid(UUID.randomUUID().toString())
                .destinatarioUsuario(reportante)
                .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_REPORTE_RECIBIDO))
                .titulo(Constant.TITULO_NOTIF_REPORTE_RECIBIDO_USUARIO)
                .mensaje("Tu reporte " + reporte.getCodigoReporte() + " fue recibido y será revisado por nuestro equipo.")
                .referenciaId(reporte.getId())
                .referenciaTipo(Constant.REFERENCIA_TIPO_REPORTE_INCIDENCIA)
                .leido(false)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        notificacionRepository.save(notifUsuario);

        List<Administrador> admins = administradorRepository.findAllByEstado(Constant.ESTADO_LOGICO_ACTIVO);
        for (Administrador admin : admins) {
            if (admin.getUsuario() == null) {
                continue;
            }
            Notificacion notifAdmin = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(reportante)
                    .destinatarioUsuario(admin.getUsuario())
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_REPORTE_RECIBIDO))
                    .titulo(Constant.TITULO_NOTIF_REPORTE_RECIBIDO_ADMIN)
                    .mensaje("Nuevo reporte " + reporte.getCodigoReporte() + ": " + reporte.getTitulo())
                    .referenciaId(reporte.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_REPORTE_INCIDENCIA)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notifAdmin);
        }
    }

    private void notificarActualizacionReporte(
            Usuario adminUsuario,
            ReporteIncidencia reporte,
            EstadoReporte estadoNuevo,
            GestionarReporteReqDto reqDto
    ) {
        if (reporte.getUsuarioReportante() == null) {
            return;
        }
        String detalle = Boolean.TRUE.equals(estadoNuevo.getEsTerminal()) && StringUtils.hasText(reqDto.getResolucionResumen())
                ? reqDto.getResolucionResumen().trim()
                : reqDto.getComentarioInterno().trim();

        Notificacion notif = Notificacion.builder()
                .uuid(UUID.randomUUID().toString())
                .remitenteUsuario(adminUsuario)
                .destinatarioUsuario(reporte.getUsuarioReportante())
                .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_REPORTE_ACTUALIZADO))
                .titulo(Constant.TITULO_NOTIF_REPORTE_ACTUALIZADO)
                .mensaje("Tu reporte " + reporte.getCodigoReporte() + " pasó a estado " + estadoNuevo.getDescripcion() + ". " + detalle)
                .referenciaId(reporte.getId())
                .referenciaTipo(Constant.REFERENCIA_TIPO_REPORTE_INCIDENCIA)
                .leido(false)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        notificacionRepository.save(notif);
    }

    private ReporteResumenResDto toResumenResDtoLima(ReporteIncidencia reporte) {
        ReporteResumenResDto dto = dtoMapper.toResumenResDto(reporte);
        if (dto != null) {
            dto.setCreadoEl(UtilMethods.convertirUtcALima(dto.getCreadoEl()));
        }
        return dto;
    }

    private ReporteDetalleResDto construirDetalleLima(ReporteIncidencia reporte, List<ReporteSeguimiento> seguimientos) {
        ReporteDetalleResDto dto = dtoMapper.toDetalleResDto(reporte);
        if (dto != null) {
            dto.setCreadoEl(UtilMethods.convertirUtcALima(dto.getCreadoEl()));
            dto.setFechaResolucion(UtilMethods.convertirUtcALima(dto.getFechaResolucion()));

            List<DocumentUrlResDto> evidencias = reporte.getFolderDigitalDocument() != null
                    ? digitalDocumentService.obtenerUrlsDocumentosPorFolder(reporte.getFolderDigitalDocument().getId())
                    : List.of();
            dto.setEvidencias(evidencias);

            List<ReporteSeguimientoResDto> seguimientosDto = seguimientos.stream()
                    .map(s -> {
                        ReporteSeguimientoResDto sDto = dtoMapper.toSeguimientoResDto(s);
                        if (sDto != null) {
                            sDto.setCreadoEl(UtilMethods.convertirUtcALima(sDto.getCreadoEl()));
                        }
                        return sDto;
                    })
                    .toList();
            dto.setSeguimientos(seguimientosDto);
        }
        return dto;
    }
}

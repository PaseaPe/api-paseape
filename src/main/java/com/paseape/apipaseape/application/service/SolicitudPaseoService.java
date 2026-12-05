package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IBloqueHorarioRepository;
import com.paseape.apipaseape.application.repository.IClienteRepository;
import com.paseape.apipaseape.application.repository.IDiaSemanaRepository;
import com.paseape.apipaseape.application.repository.IDisponibilidadPaseadorRepository;
import com.paseape.apipaseape.application.repository.IMascotaRepository;
import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.IPaseadorRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoDescarteRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoMascotaRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoUbicacionEnVivoRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoRecorridoRepository;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoRecorrido;
import com.paseape.apipaseape.infrastructure.dto.response.UbicacionEnVivoResDto;
import com.paseape.apipaseape.infrastructure.dto.response.SolicitudPaseoRecorridoResDto;
import com.paseape.apipaseape.infrastructure.mapper.dto.ISolicitudPaseoUbicacionEnVivoDtoMapper;
import com.paseape.apipaseape.infrastructure.mapper.dto.ISolicitudPaseoRecorridoDtoMapper;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import com.paseape.apipaseape.domain.entity.SolicitudPaseoUbicacionEnVivo;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarUbicacionesBatchReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.UbicacionPuntoReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.BatchIngestaResDto;
import com.paseape.apipaseape.infrastructure.util.GeoDistanceCalculator;
import com.paseape.apipaseape.infrastructure.util.PolylineDeltaEncoder;
import com.paseape.apipaseape.infrastructure.util.UtilMethods;

import java.time.ZoneOffset;

import com.paseape.apipaseape.application.repository.ITipoDuracionPaseoRepository;
import com.paseape.apipaseape.application.repository.ITipoMotivoCancelacionRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.BloqueHorario;
import com.paseape.apipaseape.domain.entity.Cliente;
import com.paseape.apipaseape.domain.entity.DiaSemana;
import com.paseape.apipaseape.domain.entity.DisponibilidadPaseador;
import com.paseape.apipaseape.domain.entity.DistritoLima;
import com.paseape.apipaseape.domain.entity.Mascota;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.Paseador;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoDescarte;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoEstado;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoMascota;
import com.paseape.apipaseape.domain.entity.TipoDuracionPaseo;
import com.paseape.apipaseape.domain.entity.TipoMetodoPago;
import com.paseape.apipaseape.domain.entity.TipoModalidadPaseo;
import com.paseape.apipaseape.domain.entity.TipoMotivoCancelacion;
import com.paseape.apipaseape.domain.entity.TipoNotificacion;
import com.paseape.apipaseape.domain.entity.TipoOrigenTraza;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.request.CancelarSolicitudReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.CrearSolicitudInmediataReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RechazarSolicitudReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.PageResponseDto;
import com.paseape.apipaseape.infrastructure.dto.request.CrearSolicitudProgramadaReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.SolicitudPaseoResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.ISolicitudPaseoDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolicitudPaseoService {

    private final ISolicitudPaseoRepository solicitudPaseoRepository;
    private final ISolicitudPaseoMascotaRepository solicitudPaseoMascotaRepository;
    private final IClienteRepository clienteRepository;
    private final IPaseadorRepository paseadorRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IMascotaRepository mascotaRepository;
    private final ITipoDuracionPaseoRepository tipoDuracionPaseoRepository;
    private final IBloqueHorarioRepository bloqueHorarioRepository;
    private final IDisponibilidadPaseadorRepository disponibilidadPaseadorRepository;
    private final IDiaSemanaRepository diaSemanaRepository;
    private final INotificacionRepository notificacionRepository;
    private final ISolicitudPaseoDescarteRepository solicitudPaseoDescarteRepository;
    private final ISolicitudPaseoDtoMapper solicitudPaseoDtoMapper;
    private final ISolicitudPaseoUbicacionEnVivoRepository solicitudPaseoUbicacionEnVivoRepository;
    private final ISolicitudPaseoRecorridoRepository solicitudPaseoRecorridoRepository;
    private final ISolicitudPaseoUbicacionEnVivoDtoMapper solicitudPaseoUbicacionEnVivoDtoMapper;
    private final ISolicitudPaseoRecorridoDtoMapper solicitudPaseoRecorridoDtoMapper;
    private final PenalidadService penalidadService;
    private final ITipoMotivoCancelacionRepository tipoMotivoCancelacionRepository;

    @Value("${app.penalidades.evaluar-cancelacion-tardia:true}")
    private boolean evaluarCancelacionTardia = true;

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto crearSolicitudInmediata(String userEmail, CrearSolicitudInmediataReqDto reqDto) throws BadRequestException {
        Cliente cliente = validarYObtenerCliente(userEmail);
        List<Mascota> mascotas = validarYObtenerMascotas(cliente, reqDto.getMascotaUuids());

        TipoDuracionPaseo tipoDuracion = tipoDuracionPaseoRepository.findById(reqDto.getTipoDuracionPaseoId());
        if (tipoDuracion == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "El tipo de duración especificado no existe.");
        }

        BigDecimal tarifaSnapshot = reqDto.getTarifaHoraPen().setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = calcularMontoTotal(tarifaSnapshot, tipoDuracion.getMinutos(), mascotas.size());
        String codigoReserva = generarCodigoReserva(Constant.PREFIX_CODIGO_RESERVA_INMEDIATO);

        LocalDateTime horaVencimiento = LocalDateTime.now().plusMinutes(5);

        SolicitudPaseo solicitud = SolicitudPaseo.builder()
                .uuid(UUID.randomUUID().toString())
                .codigoReserva(codigoReserva)
                .tipoModalidadPaseo(new TipoModalidadPaseo(Constant.ID_MODALIDAD_INMEDIATO))
                .tipoMetodoPago(new TipoMetodoPago(reqDto.getTipoMetodoPagoId()))
                .cliente(cliente)
                .paseador(null)
                .distrito(new DistritoLima(reqDto.getDistritoId()))
                .direccionRecojo(reqDto.getDireccionRecojo().trim())
                .referenciaDireccion(reqDto.getReferenciaDireccion() != null ? reqDto.getReferenciaDireccion().trim() : null)
                .fechaProgramada(LocalDate.now())
                .bloqueHorario(null)
                .tipoDuracionPaseo(new TipoDuracionPaseo(reqDto.getTipoDuracionPaseoId()))
                .tarifaHoraPenSnapshot(tarifaSnapshot)
                .montoTotal(montoTotal)
                .solicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_BUSCANDO))
                .horaVencimiento(horaVencimiento)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        SolicitudPaseo solicitudGuardada = solicitudPaseoRepository.save(solicitud);

        List<SolicitudPaseoMascota> spmList = new ArrayList<>();
        for (Mascota m : mascotas) {
            SolicitudPaseoMascota spm = SolicitudPaseoMascota.builder()
                    .uuid(UUID.randomUUID().toString())
                    .solicitudPaseo(solicitudGuardada)
                    .mascota(m)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            spmList.add(spm);
        }
        solicitudPaseoMascotaRepository.saveAll(spmList);

        SolicitudPaseo solicitudCompleta = solicitudPaseoRepository.findByUuidWithDetails(solicitudGuardada.getUuid());
        if (solicitudCompleta == null) {
            solicitudCompleta = solicitudGuardada;
        }

        return solicitudPaseoDtoMapper.toResDtoFromMascotas(solicitudCompleta, mascotas);
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto crearSolicitudProgramada(String userEmail, CrearSolicitudProgramadaReqDto reqDto) throws BadRequestException {
        Cliente cliente = validarYObtenerCliente(userEmail);
        List<Mascota> mascotas = validarYObtenerMascotas(cliente, reqDto.getMascotaUuids());

        // Paseador: buscar por UUID (paseador o usuario de paseador)
        Paseador paseador = paseadorRepository.findByUuid(reqDto.getPaseadorUuid().trim());
        if (paseador == null) {
            Usuario usuarioPaseador = usuarioRepository.findByUuid(reqDto.getPaseadorUuid().trim());
            if (usuarioPaseador != null) {
                paseador = paseadorRepository.findByUsuarioId(usuarioPaseador.getId());
            }
        }
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "El paseador especificado no existe.");
        }
        if (paseador.getEstado() == null || !paseador.getEstado().equals(Constant.ESTADO_LOGICO_ACTIVO)) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "El paseador no se encuentra activo.");
        }
        if (paseador.getEstadoVerificacion() == null || !Integer.valueOf(Constant.ID_APROBADO).equals(paseador.getEstadoVerificacion().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El paseador no se encuentra verificado y aprobado.");
        }
        if (paseador.getDistritoCobertura() == null || !reqDto.getDistritoId().equals(paseador.getDistritoCobertura().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El distrito seleccionado no coincide con la zona de cobertura del paseador.");
        }
        if (paseador.getTarifaHoraPen() == null || paseador.getTarifaHoraPen().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El paseador no tiene una tarifa horaria configurada.");
        }

        // Validación temporal civil contra America/Lima
        ZoneId limaZone = ZoneId.of("America/Lima");
        LocalDate hoyLima = LocalDate.now(limaZone);
        LocalTime ahoraLima = LocalTime.now(limaZone);

        if (reqDto.getFechaProgramada().isBefore(hoyLima)) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR01, "La fecha programada no puede ser anterior a la fecha actual.");
        }

        BloqueHorario bloqueInicial = bloqueHorarioRepository.findById(reqDto.getBloqueHorarioId());
        if (bloqueInicial == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "El bloque horario especificado no existe.");
        }

        if (reqDto.getFechaProgramada().isEqual(hoyLima)) {
            if (bloqueInicial.getHoraInicio() != null && !bloqueInicial.getHoraInicio().isAfter(ahoraLima)) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR01, "No se puede programar en un bloque horario que ya inició o ha transcurrido.");
            }
        }

        // Duración y Bloques consecutivos (HU18)
        TipoDuracionPaseo tipoDuracion = tipoDuracionPaseoRepository.findById(reqDto.getTipoDuracionPaseoId());
        if (tipoDuracion == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "El tipo de duración especificado no existe.");
        }

        List<BloqueHorario> bloquesRequeridos = new ArrayList<>();
        bloquesRequeridos.add(bloqueInicial);

        if (tipoDuracion.getBloquesRequeridos() != null && tipoDuracion.getBloquesRequeridos() == 2) {
            int ordenSiguiente = bloqueInicial.getOrden() + 1;
            if (ordenSiguiente > 17) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No hay un bloque horario consecutivo disponible para la duración solicitada.");
            }
            BloqueHorario bloqueSiguiente = bloqueHorarioRepository.findByOrden(ordenSiguiente);
            if (bloqueSiguiente == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "No hay un bloque horario consecutivo disponible para la duración solicitada.");
            }
            bloquesRequeridos.add(bloqueSiguiente);
        }

        // Disponibilidad y cupos (HU13 / HU16)
        int numeroDia = reqDto.getFechaProgramada().getDayOfWeek().getValue();
        DiaSemana diaSemana = diaSemanaRepository.findByNumeroDia(numeroDia);
        Integer diaSemanaId = diaSemana != null ? diaSemana.getId() : numeroDia;

        List<Integer> estadosOcupados = List.of(
                Constant.ID_ESTADO_SOLICITUD_PENDIENTE,
                Constant.ID_ESTADO_SOLICITUD_ACEPTADA,
                Constant.ID_ESTADO_SOLICITUD_EN_CURSO
        );

        int nuevasMascotas = mascotas.size();

        for (BloqueHorario bloque : bloquesRequeridos) {
            DisponibilidadPaseador disp = disponibilidadPaseadorRepository.findByPaseadorIdAndDiaSemanaIdAndBloqueHorarioId(
                    paseador.getId(),
                    diaSemanaId,
                    bloque.getId()
            );

            if (disp == null || !Boolean.TRUE.equals(disp.getEstado())) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El paseador no tiene disponibilidad activa para el bloque horario " + bloque.getCodigo() + " en la fecha seleccionada.");
            }

            int maxMascotasBloque = disp.getMaxMascotas() != null
                    ? disp.getMaxMascotas()
                    : (paseador.getMaxMascotasPredeterminado() != null
                       ? paseador.getMaxMascotasPredeterminado()
                       : Constant.CAPACIDAD_BASE_DEFAULT);

            Integer mascotasOcupadas = solicitudPaseoRepository.countMascotasOcupadas(
                    paseador.getId(),
                    reqDto.getFechaProgramada(),
                    bloque.getId(),
                    estadosOcupados
            );
            if (mascotasOcupadas == null) {
                mascotasOcupadas = 0;
            }

            if (mascotasOcupadas + nuevasMascotas > maxMascotasBloque) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El bloque horario " + bloque.getCodigo() + " no cuenta con cupo suficiente para la cantidad de mascotas solicitadas.");
            }
        }

        // Tarifa y snapshot
        BigDecimal tarifaSnapshot = paseador.getTarifaHoraPen().setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = calcularMontoTotal(tarifaSnapshot, tipoDuracion.getMinutos(), nuevasMascotas);

        // Código de reserva
        String codigoReserva = generarCodigoReserva(Constant.PREFIX_CODIGO_RESERVA_PROGRAMADO);

        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneId.of("UTC"));

        SolicitudPaseo solicitud = SolicitudPaseo.builder()
                .uuid(UUID.randomUUID().toString())
                .codigoReserva(codigoReserva)
                .tipoModalidadPaseo(new TipoModalidadPaseo(Constant.ID_MODALIDAD_PROGRAMADO))
                .tipoMetodoPago(new TipoMetodoPago(reqDto.getTipoMetodoPagoId()))
                .cliente(cliente)
                .paseador(paseador)
                .distrito(new DistritoLima(reqDto.getDistritoId()))
                .direccionRecojo(reqDto.getDireccionRecojo().trim())
                .referenciaDireccion(StringUtils.hasText(reqDto.getReferenciaDireccion()) ? reqDto.getReferenciaDireccion().trim() : null)
                .fechaProgramada(reqDto.getFechaProgramada())
                .bloqueHorario(new BloqueHorario(bloqueInicial.getId()))
                .tipoDuracionPaseo(new TipoDuracionPaseo(tipoDuracion.getId()))
                .tarifaHoraPenSnapshot(tarifaSnapshot)
                .montoTotal(montoTotal)
                .solicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_PENDIENTE))
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .creadoEl(ahoraUtc)
                .creadoPor(userEmail.trim().toLowerCase())
                .actualizadoEl(ahoraUtc)
                .actualizadoPor(userEmail.trim().toLowerCase())
                .build();

        SolicitudPaseo solicitudGuardada = solicitudPaseoRepository.save(solicitud);

        List<SolicitudPaseoMascota> spmList = new ArrayList<>();
        for (Mascota m : mascotas) {
            SolicitudPaseoMascota spm = SolicitudPaseoMascota.builder()
                    .uuid(UUID.randomUUID().toString())
                    .solicitudPaseo(solicitudGuardada)
                    .mascota(m)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .creadoEl(ahoraUtc)
                    .creadoPor(userEmail.trim().toLowerCase())
                    .actualizadoEl(ahoraUtc)
                    .actualizadoPor(userEmail.trim().toLowerCase())
                    .build();
            spmList.add(spm);
        }
        solicitudPaseoMascotaRepository.saveAll(spmList);

        // Notificación transaccional para el paseador
        Usuario destinatario = paseador.getUsuario();

        if (destinatario != null) {
            Usuario remitente = cliente.getUsuario();
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(remitente)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_RECIBIDA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_RECIBIDA)
                    .mensaje("Has recibido una nueva solicitud de paseo programado (" + solicitudGuardada.getCodigoReserva() + ") para el " + reqDto.getFechaProgramada() + ".")
                    .referenciaId(solicitudGuardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .creadoEl(ahoraUtc)
                    .creadoPor(userEmail.trim().toLowerCase())
                    .actualizadoEl(ahoraUtc)
                    .actualizadoPor(userEmail.trim().toLowerCase())
                    .build();
            notificacionRepository.save(notificacion);
        }

        SolicitudPaseo solicitudCompleta = solicitudPaseoRepository.findByUuidWithDetails(solicitudGuardada.getUuid());
        if (solicitudCompleta == null) {
            solicitudCompleta = solicitudGuardada;
        }

        return solicitudPaseoDtoMapper.toResDtoFromMascotas(solicitudCompleta, mascotas);
    }

    private Cliente validarYObtenerCliente(String userEmail) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de cliente activo.");
        }
        return cliente;
    }

    private List<Mascota> validarYObtenerMascotas(Cliente cliente, List<String> mascotaUuids) throws BadRequestException {
        List<Mascota> mascotas = new ArrayList<>();
        for (String mascotaUuid : mascotaUuids) {
            Mascota mascota = mascotaRepository.findByUuid(mascotaUuid.trim());
            if (mascota == null) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR98, "La mascota con identificador " + mascotaUuid + " no fue encontrada.");
            }
            if (mascota.getCliente() == null || !cliente.getId().equals(mascota.getCliente().getId())) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La mascota '" + mascota.getNombre() + "' no pertenece al cliente autenticado.");
            }
            if (mascota.getEstado() == null || mascota.getEstado() != Constant.ESTADO_LOGICO_ACTIVO) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR04, "La mascota '" + mascota.getNombre() + "' no se encuentra activa.");
            }
            mascotas.add(mascota);
        }
        return mascotas;
    }

    private BigDecimal calcularMontoTotal(BigDecimal tarifaHoraPen, Integer minutosDuracion, int totalMascotas) {
        BigDecimal tarifaSnapshot = tarifaHoraPen.setScale(2, RoundingMode.HALF_UP);
        BigDecimal minutos = BigDecimal.valueOf(minutosDuracion);
        BigDecimal cantidadMascotas = BigDecimal.valueOf(totalMascotas);
        return tarifaSnapshot.multiply(minutos).multiply(cantidadMascotas)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private String generarCodigoReserva(String prefijo) {
        String yearMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String randomSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        return prefijo + yearMonth + "-" + randomSuffix;
    }

    @Transactional(readOnly = true)
    public List<SolicitudPaseoResDto> obtenerSolicitudesInmediatasDisponibles(String userEmail) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        if (paseador.getDistritoCobertura() == null || paseador.getDistritoCobertura().getId() == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El paseador no cuenta con un distrito de cobertura asignado.");
        }

        Integer distritoId = paseador.getDistritoCobertura().getId();
        List<SolicitudPaseo> solicitudes = solicitudPaseoRepository.findDisponiblesByDistrito(
                Constant.ID_MODALIDAD_INMEDIATO,
                Constant.ID_ESTADO_SOLICITUD_BUSCANDO,
                distritoId
        );

        if (solicitudes == null || solicitudes.isEmpty()) {
            return List.of();
        }

        List<Long> solicitudIds = solicitudes.stream()
                .map(SolicitudPaseo::getId)
                .toList();

        List<SolicitudPaseoMascota> todasMascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdInWithDetails(solicitudIds);
        Map<Long, List<SolicitudPaseoMascota>> mascotasPorSolicitud = todasMascotas.stream()
                .filter(spm -> spm.getSolicitudPaseo() != null && spm.getSolicitudPaseo().getId() != null)
                .collect(Collectors.groupingBy(spm -> spm.getSolicitudPaseo().getId()));

        return solicitudes.stream()
                .map(s -> {
                    List<SolicitudPaseoMascota> mascotasSolicitud = mascotasPorSolicitud.getOrDefault(s.getId(), List.of());
                    return solicitudPaseoDtoMapper.toResDto(s, mascotasSolicitud);
                })
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto tomarSolicitudInmediata(String userEmail, String solicitudUuid) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        if (paseador.getEstado() != null && paseador.getEstado() != Constant.ESTADO_LOGICO_ACTIVO) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "El paseador no se encuentra activo.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        int rowsUpdated = solicitudPaseoRepository.adjudicarSolicitudInmediata(
                solicitudUuid.trim(),
                paseador.getId(),
                Constant.ID_ESTADO_SOLICITUD_ACEPTADA,
                Constant.ID_ESTADO_SOLICITUD_BUSCANDO,
                ahora,
                userEmail.trim().toLowerCase()
        );

        if (rowsUpdated == 0) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_DISPONIBLE);
        }

        SolicitudPaseo solicitudActualizada = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitudActualizada == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        String paseadorNombre = "";
        if (usuario.getNombres() != null) {
            paseadorNombre = (usuario.getNombres() + " " + (usuario.getApellidos() != null ? usuario.getApellidos() : "")).trim();
        } else if (paseador.getUsuario() != null) {
            paseadorNombre = (paseador.getUsuario().getNombres() + " " + (paseador.getUsuario().getApellidos() != null ? paseador.getUsuario().getApellidos() : "")).trim();
        }
        if (paseadorNombre.isEmpty()) {
            paseadorNombre = "Un paseador";
        }

        Usuario destinatario = solicitudActualizada.getCliente() != null ? solicitudActualizada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_ACEPTADA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_ACEPTADA)
                    .mensaje("¡Buenas noticias! El paseador " + paseadorNombre + " ha aceptado tu solicitud de paseo inmediato " + solicitudActualizada.getCodigoReserva() + ".")
                    .referenciaId(solicitudActualizada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(solicitudActualizada.getId());

        return solicitudPaseoDtoMapper.toResDto(solicitudActualizada, mascotas);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SolicitudPaseoResDto> obtenerBandejaPaseador(String userEmail, String tab, int page, int size) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        if (paseador.getEstado() != null && paseador.getEstado() != Constant.ESTADO_LOGICO_ACTIVO) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "El paseador no se encuentra activo.");
        }

        String tabUpper = tab != null ? tab.trim().toUpperCase() : Constant.TAB_INMEDIATAS;
        Page<SolicitudPaseo> pageResult;

        if (Constant.TAB_INMEDIATAS.equals(tabUpper)) {
            if (paseador.getDistritoCobertura() == null || paseador.getDistritoCobertura().getId() == null) {
                return PageResponseDto.<SolicitudPaseoResDto>builder()
                        .items(List.of())
                        .page(page)
                        .size(size)
                        .totalElements(0L)
                        .totalPages(0)
                        .isFirst(true)
                        .isLast(true)
                        .hasNext(false)
                        .hasPrevious(false)
                        .build();
            }

            Integer distritoId = paseador.getDistritoCobertura().getId();
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.DESC, "creadoEl")
            );

            pageResult = solicitudPaseoRepository.findInmediatasDisponiblesPaginado(
                    Constant.ID_MODALIDAD_INMEDIATO,
                    Constant.ID_ESTADO_SOLICITUD_BUSCANDO,
                    distritoId,
                    paseador.getId(),
                    pageable
            );
        } else if (Constant.TAB_MIS_PASEOS.equals(tabUpper)) {
            List<Integer> estados = List.of(
                    Constant.ID_ESTADO_SOLICITUD_PENDIENTE,
                    Constant.ID_ESTADO_SOLICITUD_ACEPTADA
            );
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.ASC, "fechaProgramada")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByPaseadorIdAndEstadosPaginado(paseador.getId(), estados, pageable);
        } else if (Constant.TAB_EN_CURSO.equals(tabUpper)) {
            List<Integer> estados = List.of(Constant.ID_ESTADO_SOLICITUD_EN_CURSO);
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.DESC, "fechaHoraInicioReal")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByPaseadorIdAndEstadosPaginado(paseador.getId(), estados, pageable);
        } else if (Constant.TAB_HISTORIAL.equals(tabUpper)) {
            List<Integer> estados = List.of(
                    Constant.ID_ESTADO_SOLICITUD_RECHAZADA,
                    Constant.ID_ESTADO_SOLICITUD_CANCELADA,
                    Constant.ID_ESTADO_SOLICITUD_FINALIZADA,
                    Constant.ID_ESTADO_SOLICITUD_VENCIDA
            );
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.DESC, "actualizadoEl")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByPaseadorIdAndEstadosPaginado(paseador.getId(), estados, pageable);
        } else {
            throw new BadRequestException(MessageCodes.ResponseCodeBR01, Constant.MSJ_ERROR_TAB_INVALIDO);
        }

        List<SolicitudPaseo> content = pageResult.getContent();
        if (content.isEmpty()) {
            return PageResponseDto.<SolicitudPaseoResDto>builder()
                    .items(List.of())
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

        List<Long> solicitudIds = content.stream().map(SolicitudPaseo::getId).toList();
        List<SolicitudPaseoMascota> todasMascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdInWithDetails(solicitudIds);
        Map<Long, List<SolicitudPaseoMascota>> mascotasPorSolicitud = todasMascotas.stream()
                .filter(spm -> spm.getSolicitudPaseo() != null && spm.getSolicitudPaseo().getId() != null)
                .collect(Collectors.groupingBy(spm -> spm.getSolicitudPaseo().getId()));

        List<SolicitudPaseoResDto> dtoList = content.stream()
                .map(s -> toResDtoConHoraLima(s, mascotasPorSolicitud.getOrDefault(s.getId(), List.of())))
                .toList();

        return PageResponseDto.<SolicitudPaseoResDto>builder()
                .items(dtoList)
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

    @Transactional(rollbackFor = Exception.class)
    public void descartarSolicitudInmediata(String userEmail, String solicitudUuid) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuid(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo especificada.");
        }

        if (solicitud.getTipoModalidadPaseo() == null
                || !Integer.valueOf(Constant.ID_MODALIDAD_INMEDIATO).equals(solicitud.getTipoModalidadPaseo().getId())
                || solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_BUSCANDO).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_DESCARTABLE);
        }

        if (solicitudPaseoDescarteRepository.existsBySolicitudPaseoIdAndPaseadorId(solicitud.getId(), paseador.getId())) {
            return;
        }

        SolicitudPaseoDescarte descarte = SolicitudPaseoDescarte.builder()
                .uuid(UUID.randomUUID().toString())
                .solicitudPaseo(solicitud)
                .paseador(paseador)
                .motivoDescarte(null)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();

        solicitudPaseoDescarteRepository.save(descarte);
    }

    @Transactional(rollbackFor = Exception.class)
    public int expirarSolicitudesInmediatasVencidas() {
        LocalDateTime ahora = LocalDateTime.now();
        return solicitudPaseoRepository.expirarSolicitudesInmediatasVencidas(
                Constant.ID_MODALIDAD_INMEDIATO,
                Constant.ID_ESTADO_SOLICITUD_BUSCANDO,
                Constant.ID_ESTADO_SOLICITUD_VENCIDA,
                ahora
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto aceptarSolicitudProgramada(String userEmail, String solicitudUuid) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        if (solicitud.getPaseador() == null || !paseador.getId().equals(solicitud.getPaseador().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La solicitud no pertenece al paseador autenticado.");
        }

        if (solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_PENDIENTE).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_PENDIENTE);
        }

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_ACEPTADA));
        solicitud.setFechaHoraAceptada(LocalDateTime.now());
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        String paseadorNombre = obtenerNombreCompletoPaseador(usuario, paseador);
        Usuario destinatario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_ACEPTADA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_PROGRAMADA_ACEPTADA)
                    .mensaje("¡Buenas noticias! El paseador " + paseadorNombre + " ha confirmado tu solicitud de paseo programado " + guardada.getCodigoReserva() + ".")
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotas);
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto rechazarSolicitudProgramada(String userEmail, String solicitudUuid, RechazarSolicitudReqDto reqDto) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        if (solicitud.getPaseador() == null || !paseador.getId().equals(solicitud.getPaseador().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La solicitud no pertenece al paseador autenticado.");
        }

        if (solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_PENDIENTE).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_PENDIENTE);
        }

        String motivo = (reqDto != null && StringUtils.hasText(reqDto.getMotivoRechazo()))
                ? reqDto.getMotivoRechazo().trim()
                : Constant.MOTIVO_RECHAZO_DEFAULT;

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_RECHAZADA));
        solicitud.setMotivoRechazoCancelacion(motivo);
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        String paseadorNombre = obtenerNombreCompletoPaseador(usuario, paseador);
        Usuario destinatario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_RECHAZADA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_PROGRAMADA_RECHAZADA)
                    .mensaje("El paseador " + paseadorNombre + " no pudo aceptar tu solicitud de paseo programado " + guardada.getCodigoReserva() + ". Motivo: " + motivo)
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotas);
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto cancelarPaseoAceptado(String userEmail, String solicitudUuid, CancelarSolicitudReqDto reqDto) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        if (solicitud.getPaseador() == null || !paseador.getId().equals(solicitud.getPaseador().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La solicitud no pertenece al paseador autenticado.");
        }

        if (solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_ACEPTADA).equals(solicitud.getSolicitudPaseoEstado().getId())
                || solicitud.getFechaHoraInicioReal() != null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_CANCELABLE);
        }

        TipoMotivoCancelacion motivoCatalogo = resolverMotivoCancelacion(
                reqDto != null ? reqDto.getMotivoCancelacionId() : null,
                Constant.ROL_PASEADOR
        );

        String motivo = (reqDto != null && StringUtils.hasText(reqDto.getMotivo()))
                ? reqDto.getMotivo().trim()
                : "";

        if (motivo.length() < 10) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR01, Constant.MSJ_ERROR_MOTIVO_CANCELACION_OBLIGATORIO);
        }

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_CANCELADA));
        solicitud.setMotivoRechazoCancelacion(motivo);
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        // Evaluar penalidad según catálogo de motivo o ventana de tiempo
        if (motivoCatalogo != null && Integer.valueOf(4).equals(motivoCatalogo.getTipoPenalidadId())) {
            Usuario clienteUsuario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
            penalidadService.registrarPenalidad(
                    clienteUsuario,
                    Constant.COD_PENALIDAD_NO_SHOW_CLIENTE,
                    guardada,
                    Constant.ORIGEN_DETECCION_CANCELACION,
                    motivo
            );
        } else if (motivoCatalogo == null || motivoCatalogo.getTipoPenalidadId() != null) {
            if (!evaluarCancelacionTardia || esCancelacionTardia(guardada, 120, 3)) {
                penalidadService.registrarPenalidad(
                        usuario,
                        Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR,
                        guardada,
                        Constant.ORIGEN_DETECCION_CANCELACION,
                        motivo
                );
            }
        }

        String paseadorNombre = obtenerNombreCompletoPaseador(usuario, paseador);
        Usuario destinatario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_CANCELADA_PASEADOR)
                    .mensaje("Lamentamos informarte que el paseador " + paseadorNombre + " ha cancelado el paseo " + guardada.getCodigoReserva() + ". Motivo: " + motivo)
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotas);
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto iniciarPaseo(String userEmail, String solicitudUuid) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        if (paseador == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de paseador registrado.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        if (solicitud.getPaseador() == null || !paseador.getId().equals(solicitud.getPaseador().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La solicitud no pertenece al paseador autenticado.");
        }

        if (solicitud.getSolicitudPaseoEstado() != null
                && Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_EN_CURSO).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_PASEO_YA_EN_CURSO);
        }

        if (solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_ACEPTADA).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_INICIABLE);
        }

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_EN_CURSO));
        solicitud.setFechaHoraInicioReal(LocalDateTime.now());
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        String paseadorNombre = obtenerNombreCompletoPaseador(usuario, paseador);
        Usuario destinatario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_PASEO_INICIADO))
                    .titulo(Constant.TITULO_NOTIF_PASEO_INICIADO)
                    .mensaje("¡Buenas noticias! El paseador " + paseadorNombre + " ha iniciado el paseo " + guardada.getCodigoReserva() + " de tus mascotas.")
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotas);
    }

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto finalizarPaseo(String userEmail, String solicitudUuid) throws BadRequestException {
        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        Paseador paseador = paseadorRepository.findByUsuarioId(usuario.getId());
        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            solicitud = solicitudPaseoRepository.findByUuid(solicitudUuid.trim());
        }

        if (solicitud.getSolicitudPaseoEstado() != null
                && Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_FINALIZADA).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_PASEO_YA_FINALIZADO);
        }

        if (solicitud.getSolicitudPaseoEstado() == null
                || !Integer.valueOf(Constant.ID_ESTADO_SOLICITUD_EN_CURSO).equals(solicitud.getSolicitudPaseoEstado().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_FINALIZABLE);
        }

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_FINALIZADA));
        solicitud.setFechaHoraFinReal(LocalDateTime.now());
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        // Consolidación de recorrido Strava-like
        SolicitudPaseoUbicacionEnVivo enVivo = solicitudPaseoUbicacionEnVivoRepository.findBySolicitudPaseoId(guardada.getId());

        long duracionCalc = 0;
        if (guardada.getFechaHoraInicioReal() != null && guardada.getFechaHoraFinReal() != null) {
            duracionCalc = ChronoUnit.SECONDS.between(guardada.getFechaHoraInicioReal(), guardada.getFechaHoraFinReal());
            if (duracionCalc < 0) {
                duracionCalc = 0;
            }
        }
        int duracionSegundos = (int) duracionCalc;

        BigDecimal distanciaMetros = BigDecimal.ZERO;
        int totalPuntos = 0;
        String coordenadasCodificadas = "";
        BigDecimal velocidadPromedioKmh = BigDecimal.ZERO;

        if (enVivo != null) {
            if (enVivo.getDistanciaMetrosAcumulada() != null) {
                distanciaMetros = enVivo.getDistanciaMetrosAcumulada();
            }
            if (enVivo.getTotalPuntos() != null) {
                totalPuntos = enVivo.getTotalPuntos();
            }
            if (enVivo.getCoordenadasCodificadas() != null) {
                coordenadasCodificadas = enVivo.getCoordenadasCodificadas();
            }
        }

        if (duracionSegundos > 0 && distanciaMetros.compareTo(BigDecimal.ZERO) > 0) {
            velocidadPromedioKmh = distanciaMetros.divide(BigDecimal.valueOf(duracionSegundos), 6, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(3.6))
                    .setScale(2, RoundingMode.HALF_UP);
            if (velocidadPromedioKmh.compareTo(BigDecimal.valueOf(999.99)) > 0) {
                velocidadPromedioKmh = BigDecimal.valueOf(999.99);
            }
        }

        SolicitudPaseoRecorrido recorrido = SolicitudPaseoRecorrido.builder()
                .uuid(UUID.randomUUID().toString())
                .solicitudPaseo(guardada)
                .tipoOrigenTraza(new TipoOrigenTraza(Constant.ID_ORIGEN_TRAZA_GPS_TIEMPO_REAL))
                .distanciaMetros(distanciaMetros)
                .duracionSegundos(duracionSegundos)
                .velocidadPromedioKmh(velocidadPromedioKmh)
                .coordenadasCodificadas(coordenadasCodificadas)
                .coordenadasTotalPuntos(totalPuntos)
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
        solicitudPaseoRecorridoRepository.save(recorrido);

        if (enVivo != null) {
            solicitudPaseoUbicacionEnVivoRepository.deleteBySolicitudPaseoId(guardada.getId());
        }

        paseador.incrementarPaseosCompletados();
        paseadorRepository.save(paseador);

        // Evaluación automática de cumplimiento en finalización (HU28 / Sprint 4)
        if (guardada.getTipoDuracionPaseo() != null && guardada.getTipoDuracionPaseo().getMinutos() != null) {
            int duracionContratadaSeg = guardada.getTipoDuracionPaseo().getMinutos() * 60;
            if (duracionSegundos < (int) Math.floor(duracionContratadaSeg * 0.80)) {
                penalidadService.registrarPenalidad(
                        usuario,
                        Constant.COD_PENALIDAD_FINALIZACION_ANTICIPADA,
                        guardada,
                        Constant.ORIGEN_DETECCION_FINALIZACION,
                        "Duración real: " + duracionSegundos + "s de " + duracionContratadaSeg + "s contratados"
                );
            }
        }
        if (duracionSegundos >= 900 && (totalPuntos == 0 || distanciaMetros.compareTo(BigDecimal.valueOf(50)) < 0)) {
            penalidadService.registrarPenalidad(
                    usuario,
                    Constant.COD_PENALIDAD_TELEMETRIA_INSUFICIENTE,
                    guardada,
                    Constant.ORIGEN_DETECCION_FINALIZACION,
                    "Puntos GPS: " + totalPuntos + ", distancia: " + distanciaMetros + " m"
            );
        }


        // Notificación interna para el cliente
        Usuario destinatario = guardada.getCliente() != null ? guardada.getCliente().getUsuario() : null;
        if (destinatario != null) {
            String paseadorNombre = obtenerNombreCompletoPaseador(usuario, paseador);
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatario)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_PASEO_FINALIZADO))
                    .titulo(Constant.TITULO_NOTIF_PASEO_FINALIZADO)
                    .mensaje("El paseador " + paseadorNombre + " ha finalizado el paseo " + guardada.getCodigoReserva() + " de tus mascotas. Ya puedes revisar el recorrido y calificar el servicio.")
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotasFinal = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotasFinal);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SolicitudPaseoResDto> obtenerBandejaCliente(String userEmail, String tab, int page, int size) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de cliente registrado.");
        }

        if (cliente.getEstado() != null && cliente.getEstado() != Constant.ESTADO_LOGICO_ACTIVO) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "El cliente no se encuentra activo.");
        }

        String tabUpper = tab != null ? tab.trim().toUpperCase() : Constant.TAB_CLIENTE_PENDIENTES;
        Page<SolicitudPaseo> pageResult;

        if (Constant.TAB_CLIENTE_ACTIVOS.equals(tabUpper)) {
            List<Integer> estados = List.of(Constant.ID_ESTADO_SOLICITUD_EN_CURSO);
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.DESC, "fechaHoraInicioReal")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByClienteIdAndEstadosPaginado(cliente.getId(), estados, pageable);
        } else if (Constant.TAB_CLIENTE_PENDIENTES.equals(tabUpper)) {
            List<Integer> estados = List.of(
                    Constant.ID_ESTADO_SOLICITUD_BUSCANDO,
                    Constant.ID_ESTADO_SOLICITUD_PENDIENTE,
                    Constant.ID_ESTADO_SOLICITUD_ACEPTADA
            );
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.ASC, "fechaProgramada")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByClienteIdAndEstadosPaginado(cliente.getId(), estados, pageable);
        } else if (Constant.TAB_CLIENTE_HISTORIAL.equals(tabUpper)) {
            List<Integer> estados = List.of(
                    Constant.ID_ESTADO_SOLICITUD_RECHAZADA,
                    Constant.ID_ESTADO_SOLICITUD_CANCELADA,
                    Constant.ID_ESTADO_SOLICITUD_FINALIZADA,
                    Constant.ID_ESTADO_SOLICITUD_VENCIDA
            );
            Pageable pageable = PageRequest.of(
                    page,
                    size,
                    Sort.by(Sort.Direction.DESC, "actualizadoEl")
                            .and(Sort.by(Sort.Direction.DESC, "creadoEl"))
            );
            pageResult = solicitudPaseoRepository.findByClienteIdAndEstadosPaginado(cliente.getId(), estados, pageable);
        } else {
            throw new BadRequestException(MessageCodes.ResponseCodeBR01, Constant.MSJ_ERROR_TAB_CLIENTE_INVALIDO);
        }

        List<SolicitudPaseo> content = pageResult.getContent();
        if (content.isEmpty()) {
            return PageResponseDto.<SolicitudPaseoResDto>builder()
                    .items(List.of())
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

        List<Long> solicitudIds = content.stream().map(SolicitudPaseo::getId).toList();
        List<SolicitudPaseoMascota> todasMascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdInWithDetails(solicitudIds);
        Map<Long, List<SolicitudPaseoMascota>> mascotasPorSolicitud = todasMascotas.stream()
                .filter(spm -> spm.getSolicitudPaseo() != null && spm.getSolicitudPaseo().getId() != null)
                .collect(Collectors.groupingBy(spm -> spm.getSolicitudPaseo().getId()));

        List<SolicitudPaseoResDto> dtoList = content.stream()
                .map(s -> toResDtoConHoraLima(s, mascotasPorSolicitud.getOrDefault(s.getId(), List.of())))
                .toList();

        return PageResponseDto.<SolicitudPaseoResDto>builder()
                .items(dtoList)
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

    @Transactional(rollbackFor = Exception.class)
    public SolicitudPaseoResDto cancelarSolicitudCliente(String userEmail, String solicitudUuid, CancelarSolicitudReqDto reqDto) throws BadRequestException {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new BadRequestException(MessageCodes.ResponseCodeE01, "Usuario no autenticado.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(userEmail.trim().toLowerCase());
        if (usuario == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el usuario autenticado.");
        }

        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El usuario no cuenta con un perfil de cliente registrado.");
        }

        if (cliente.getEstado() != null && cliente.getEstado() != Constant.ESTADO_LOGICO_ACTIVO) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR04, "El cliente no se encuentra activo.");
        }

        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }

        if (solicitud.getCliente() == null || !cliente.getId().equals(solicitud.getCliente().getId())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "La solicitud no pertenece al cliente autenticado.");
        }

        if (solicitud.getSolicitudPaseoEstado() == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_CANCELABLE);
        }

        int estadoId = solicitud.getSolicitudPaseoEstado().getId();

        if (estadoId == Constant.ID_ESTADO_SOLICITUD_EN_CURSO || solicitud.getFechaHoraInicioReal() != null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_EN_CURSO_NO_CANCELABLE);
        }

        if (estadoId == Constant.ID_ESTADO_SOLICITUD_RECHAZADA ||
                estadoId == Constant.ID_ESTADO_SOLICITUD_CANCELADA ||
                estadoId == Constant.ID_ESTADO_SOLICITUD_FINALIZADA ||
                estadoId == Constant.ID_ESTADO_SOLICITUD_VENCIDA) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, Constant.MSJ_ERROR_SOLICITUD_NO_CANCELABLE);
        }

        String motivo = (reqDto != null && StringUtils.hasText(reqDto.getMotivo()))
                ? reqDto.getMotivo().trim()
                : null;

        TipoMotivoCancelacion motivoCatalogo = null;
        if (estadoId == Constant.ID_ESTADO_SOLICITUD_ACEPTADA) {
            motivoCatalogo = resolverMotivoCancelacion(
                    reqDto != null ? reqDto.getMotivoCancelacionId() : null,
                    Constant.ROL_CLIENTE
            );
            if (motivo == null || motivo.length() < 10) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR01, Constant.MSJ_ERROR_MOTIVO_CANCELACION_OBLIGATORIO);
            }
        }

        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_CANCELADA));
        solicitud.setMotivoRechazoCancelacion(motivo);
        SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

        if (estadoId == Constant.ID_ESTADO_SOLICITUD_ACEPTADA
                && (motivoCatalogo == null || motivoCatalogo.getTipoPenalidadId() != null)
                && (!evaluarCancelacionTardia || esCancelacionTardia(guardada, 60, 3))) {
            penalidadService.registrarPenalidad(
                    usuario,
                    Constant.COD_PENALIDAD_CANCELACION_TARDIA_CLIENTE,
                    guardada,
                    Constant.ORIGEN_DETECCION_CANCELACION,
                    motivo
            );
        }

        if (guardada.getPaseador() != null && guardada.getPaseador().getUsuario() != null) {
            Usuario destinatarioPaseador = guardada.getPaseador().getUsuario();
            String nombreCliente = obtenerNombreCompletoCliente(usuario, cliente);
            Notificacion notificacion = Notificacion.builder()
                    .uuid(UUID.randomUUID().toString())
                    .remitenteUsuario(usuario)
                    .destinatarioUsuario(destinatarioPaseador)
                    .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA))
                    .titulo(Constant.TITULO_NOTIF_SOLICITUD_CANCELADA_CLIENTE)
                    .mensaje("El cliente " + nombreCliente + " ha cancelado el paseo con código " + guardada.getCodigoReserva() + ".")
                    .referenciaId(guardada.getId())
                    .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                    .leido(false)
                    .fechaLeido(null)
                    .estado(1)
                    .build();
            notificacionRepository.save(notificacion);
        }

        List<SolicitudPaseoMascota> mascotas = solicitudPaseoMascotaRepository.findAllBySolicitudPaseoIdWithDetails(guardada.getId());
        return solicitudPaseoDtoMapper.toResDto(guardada, mascotas);
    }

    private String obtenerNombreCompletoCliente(Usuario usuario, Cliente cliente) {
        if (usuario != null && StringUtils.hasText(usuario.getNombres())) {
            String apellidos = StringUtils.hasText(usuario.getApellidos()) ? " " + usuario.getApellidos().trim() : "";
            return usuario.getNombres().trim() + apellidos;
        }
        return "Cliente";
    }

    @Transactional(rollbackFor = Exception.class)
    public int procesarNoShowPaseadores() {
        return expirarSolicitudesPendientesYAceptadasVencidas();
    }

    @Transactional(rollbackFor = Exception.class)
    public int expirarSolicitudesPendientesYAceptadasVencidas() {
        List<SolicitudPaseo> candidatas = solicitudPaseoRepository.findSolicitudesSinInicioRealByEstados(
                List.of(Constant.ID_ESTADO_SOLICITUD_PENDIENTE, Constant.ID_ESTADO_SOLICITUD_ACEPTADA)
        );
        if (candidatas.isEmpty()) {
            return 0;
        }

        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        ZoneId zonaLima = ZoneId.of(Constant.ZONE_ID_LIMA);
        LocalDateTime ahoraLima = ahoraUtc.atZone(ZoneOffset.UTC).withZoneSameInstant(zonaLima).toLocalDateTime();
        LocalDate hoyLima = ahoraLima.toLocalDate();
        int procesadas = 0;

        for (SolicitudPaseo solicitud : candidatas) {
            if (solicitud.getSolicitudPaseoEstado() == null || solicitud.getSolicitudPaseoEstado().getId() == null) {
                continue;
            }
            int estadoId = solicitud.getSolicitudPaseoEstado().getId();
            boolean esInmediato = solicitud.getTipoModalidadPaseo() != null
                    && Integer.valueOf(Constant.ID_MODALIDAD_INMEDIATO).equals(solicitud.getTipoModalidadPaseo().getId());

            if (estadoId == Constant.ID_ESTADO_SOLICITUD_PENDIENTE) {
                boolean vencidaPendiente = false;
                if (solicitud.getFechaProgramada() != null && solicitud.getFechaProgramada().isBefore(hoyLima)) {
                    vencidaPendiente = true;
                } else if (solicitud.getFechaProgramada() != null
                        && solicitud.getBloqueHorario() != null
                        && solicitud.getBloqueHorario().getHoraInicio() != null) {
                    LocalDateTime inicioProgramadoLima = solicitud.getFechaProgramada()
                            .atTime(solicitud.getBloqueHorario().getHoraInicio());
                    if (!ahoraLima.isBefore(inicioProgramadoLima)) {
                        vencidaPendiente = true;
                    }
                }
                if (!vencidaPendiente) {
                    continue;
                }

                solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_VENCIDA));
                solicitud.setMotivoRechazoCancelacion("Solicitud vencida automáticamente al superar la fecha y hora programada sin confirmación.");
                SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

                if (guardada.getCliente() != null && guardada.getCliente().getUsuario() != null) {
                    Notificacion notifCliente = Notificacion.builder()
                            .uuid(UUID.randomUUID().toString())
                            .destinatarioUsuario(guardada.getCliente().getUsuario())
                            .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA))
                            .titulo("Tu solicitud de paseo ha vencido")
                            .mensaje("La solicitud " + guardada.getCodigoReserva() + " venció automáticamente porque superó su hora programada sin ser confirmada.")
                            .referenciaId(guardada.getId())
                            .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                            .leido(false)
                            .estado(Constant.ESTADO_LOGICO_ACTIVO)
                            .build();
                    notificacionRepository.save(notifCliente);
                }
                procesadas++;
                continue;
            }

            if (estadoId == Constant.ID_ESTADO_SOLICITUD_ACEPTADA) {
                boolean esNoShow = false;
                if (esInmediato) {
                    if (solicitud.getFechaHoraAceptada() != null
                            && ahoraUtc.isAfter(solicitud.getFechaHoraAceptada().plusMinutes(25))) {
                        esNoShow = true;
                    }
                } else if (solicitud.getFechaProgramada() != null && solicitud.getFechaProgramada().isBefore(hoyLima)) {
                    esNoShow = true;
                } else if (solicitud.getFechaProgramada() != null
                        && solicitud.getBloqueHorario() != null
                        && solicitud.getBloqueHorario().getHoraInicio() != null) {
                    LocalDateTime inicioProgramadoUtc = solicitud.getFechaProgramada()
                            .atTime(solicitud.getBloqueHorario().getHoraInicio())
                            .atZone(zonaLima)
                            .withZoneSameInstant(ZoneOffset.UTC)
                            .toLocalDateTime();
                    if (ahoraUtc.isAfter(inicioProgramadoUtc.plusMinutes(15))) {
                        esNoShow = true;
                    }
                }

                if (!esNoShow) {
                    continue;
                }

                solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_VENCIDA));
                solicitud.setMotivoRechazoCancelacion("Vencido automáticamente por inasistencia del paseador (no-show).");
                SolicitudPaseo guardada = solicitudPaseoRepository.save(solicitud);

                if (guardada.getCliente() != null && guardada.getCliente().getUsuario() != null) {
                    Notificacion notifCliente = Notificacion.builder()
                            .uuid(UUID.randomUUID().toString())
                            .destinatarioUsuario(guardada.getCliente().getUsuario())
                            .tipoNotificacion(new TipoNotificacion(Constant.ID_TIPO_NOTIFICACION_SOLICITUD_CANCELADA))
                            .titulo("Tu paseo ha vencido por inasistencia del paseador")
                            .mensaje("El paseo " + guardada.getCodigoReserva() + " venció automáticamente porque el paseador no inició el servicio dentro del tiempo de tolerancia.")
                            .referenciaId(guardada.getId())
                            .referenciaTipo(Constant.REFERENCIA_TIPO_SOLICITUD_PASEO)
                            .leido(false)
                            .estado(Constant.ESTADO_LOGICO_ACTIVO)
                            .build();
                    notificacionRepository.save(notifCliente);
                }

                if (guardada.getPaseador() != null && guardada.getPaseador().getUsuario() != null) {
                    penalidadService.registrarPenalidad(
                            guardada.getPaseador().getUsuario(),
                            Constant.COD_PENALIDAD_NO_SHOW_PASEADOR,
                            guardada,
                            Constant.ORIGEN_DETECCION_SCHEDULER,
                            "No inició el paseo dentro de la ventana de tolerancia."
                    );
                }
                procesadas++;
            }
        }
        return procesadas;
    }

    private TipoMotivoCancelacion resolverMotivoCancelacion(Integer motivoCancelacionId, String rolEsperado) throws BadRequestException {
        if (motivoCancelacionId == null) {
            return null;
        }
        TipoMotivoCancelacion catalogo = tipoMotivoCancelacionRepository.findById(motivoCancelacionId);
        if (catalogo == null || (catalogo.getEstado() != null && catalogo.getEstado() != Constant.ESTADO_LOGICO_ACTIVO)) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR01, "El motivo de cancelación seleccionado no es válido.");
        }
        if (!rolEsperado.equalsIgnoreCase(catalogo.getRolAplicable())
                && !Constant.ROL_APLICABLE_AMBOS.equalsIgnoreCase(catalogo.getRolAplicable())) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR03, "El motivo de cancelación no corresponde a tu rol.");
        }
        return catalogo;
    }

    private boolean esCancelacionTardia(SolicitudPaseo solicitud, int minutosAntesProgramado, int minutosGraciaInmediato) {
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);
        boolean esInmediato = solicitud.getTipoModalidadPaseo() != null
                && Integer.valueOf(Constant.ID_MODALIDAD_INMEDIATO).equals(solicitud.getTipoModalidadPaseo().getId());

        if (esInmediato) {
            return solicitud.getFechaHoraAceptada() != null
                    && ahoraUtc.isAfter(solicitud.getFechaHoraAceptada().plusMinutes(minutosGraciaInmediato));
        }

        if (solicitud.getFechaProgramada() != null
                && solicitud.getBloqueHorario() != null
                && solicitud.getBloqueHorario().getHoraInicio() != null) {
            LocalDateTime inicioProgramadoUtc = solicitud.getFechaProgramada()
                    .atTime(solicitud.getBloqueHorario().getHoraInicio())
                    .atZone(ZoneId.of("America/Lima"))
                    .withZoneSameInstant(ZoneOffset.UTC)
                    .toLocalDateTime();
            return ahoraUtc.isAfter(inicioProgramadoUtc.minusMinutes(minutosAntesProgramado));
        }
        return false;
    }

    private String obtenerNombreCompletoPaseador(Usuario usuario, Paseador paseador) {
        String paseadorNombre = "";
        if (usuario != null && usuario.getNombres() != null) {
            paseadorNombre = (usuario.getNombres() + " " + (usuario.getApellidos() != null ? usuario.getApellidos() : "")).trim();
        } else if (paseador != null && paseador.getUsuario() != null) {
            paseadorNombre = (paseador.getUsuario().getNombres() + " " + (paseador.getUsuario().getApellidos() != null ? paseador.getUsuario().getApellidos() : "")).trim();
        }
        return !paseadorNombre.isEmpty() ? paseadorNombre : "Un paseador";
    }

    @Transactional(rollbackFor = Exception.class)
    public BatchIngestaResDto registrarUbicacionesTelemetria(String userEmail, String solicitudUuid, RegistrarUbicacionesBatchReqDto reqDto) {
        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuid(solicitudUuid.trim());
        List<UbicacionPuntoReqDto> puntos = reqDto.getUbicaciones();
        SolicitudPaseoUbicacionEnVivo ubicacionEnVivo = solicitudPaseoUbicacionEnVivoRepository.findBySolicitudPaseoId(solicitud.getId());
        LocalDateTime ahoraUtc = LocalDateTime.now(ZoneOffset.UTC);

        if (ubicacionEnVivo == null) {
            UbicacionPuntoReqDto p0 = puntos.get(0);
            String initialEncoded = PolylineDeltaEncoder.codificarPuntoInicial(p0.getLatitud(), p0.getLongitud());
            StringBuilder polylineBuilder = new StringBuilder(initialEncoded);

            BigDecimal refLat = p0.getLatitud();
            BigDecimal refLng = p0.getLongitud();
            double distanciaAcumulada = 0.0;
            int totalPuntos = 1;

            for (int i = 1; i < puntos.size(); i++) {
                UbicacionPuntoReqDto pi = puntos.get(i);
                double dist = GeoDistanceCalculator.calcularDistanciaMetros(refLat, refLng, pi.getLatitud(), pi.getLongitud());
                if (dist >= 3.0) {
                    polylineBuilder.append(PolylineDeltaEncoder.concatenarPuntoDelta(refLat, refLng, pi.getLatitud(), pi.getLongitud()));
                    distanciaAcumulada += dist;
                    totalPuntos++;
                    refLat = pi.getLatitud();
                    refLng = pi.getLongitud();
                }
            }

            UbicacionPuntoReqDto pUltimo = puntos.get(puntos.size() - 1);

            ubicacionEnVivo = SolicitudPaseoUbicacionEnVivo.builder()
                    .uuid(UUID.randomUUID().toString())
                    .solicitudPaseo(solicitud)
                    .latitudActual(pUltimo.getLatitud())
                    .longitudActual(pUltimo.getLongitud())
                    .precisionM(pUltimo.getPrecisionM())
                    .velocidadMs(pUltimo.getVelocidadMs())
                    .rumboGrados(pUltimo.getRumboGrados())
                    .fechaHoraGps(pUltimo.getFechaHoraGps())
                    .coordenadasCodificadas(polylineBuilder.toString())
                    .distanciaMetrosAcumulada(BigDecimal.valueOf(distanciaAcumulada).setScale(2, RoundingMode.HALF_UP))
                    .totalPuntos(totalPuntos)
                    .estado(Constant.ESTADO_LOGICO_ACTIVO)
                    .creadoEl(ahoraUtc)
                    .creadoPor(userEmail.trim().toLowerCase())
                    .actualizadoEl(ahoraUtc)
                    .actualizadoPor(userEmail.trim().toLowerCase())
                    .build();
        } else {
            StringBuilder polylineBuilder = new StringBuilder(
                    ubicacionEnVivo.getCoordenadasCodificadas() != null ? ubicacionEnVivo.getCoordenadasCodificadas() : ""
            );
            BigDecimal refLat = ubicacionEnVivo.getLatitudActual();
            BigDecimal refLng = ubicacionEnVivo.getLongitudActual();
            double distanciaAcumulada = ubicacionEnVivo.getDistanciaMetrosAcumulada() != null
                    ? ubicacionEnVivo.getDistanciaMetrosAcumulada().doubleValue()
                    : 0.0;
            int totalPuntos = ubicacionEnVivo.getTotalPuntos() != null ? ubicacionEnVivo.getTotalPuntos() : 0;

            for (UbicacionPuntoReqDto pi : puntos) {
                double dist = GeoDistanceCalculator.calcularDistanciaMetros(refLat, refLng, pi.getLatitud(), pi.getLongitud());
                if (dist >= 3.0) {
                    polylineBuilder.append(PolylineDeltaEncoder.concatenarPuntoDelta(refLat, refLng, pi.getLatitud(), pi.getLongitud()));
                    distanciaAcumulada += dist;
                    totalPuntos++;
                    refLat = pi.getLatitud();
                    refLng = pi.getLongitud();
                }
            }

            UbicacionPuntoReqDto pUltimo = puntos.get(puntos.size() - 1);

            ubicacionEnVivo.setLatitudActual(pUltimo.getLatitud());
            ubicacionEnVivo.setLongitudActual(pUltimo.getLongitud());
            ubicacionEnVivo.setPrecisionM(pUltimo.getPrecisionM());
            ubicacionEnVivo.setVelocidadMs(pUltimo.getVelocidadMs());
            ubicacionEnVivo.setRumboGrados(pUltimo.getRumboGrados());
            ubicacionEnVivo.setFechaHoraGps(pUltimo.getFechaHoraGps());
            ubicacionEnVivo.setCoordenadasCodificadas(polylineBuilder.toString());
            ubicacionEnVivo.setDistanciaMetrosAcumulada(BigDecimal.valueOf(distanciaAcumulada).setScale(2, RoundingMode.HALF_UP));
            ubicacionEnVivo.setTotalPuntos(totalPuntos);
            ubicacionEnVivo.setActualizadoEl(ahoraUtc);
            ubicacionEnVivo.setActualizadoPor(userEmail.trim().toLowerCase());
        }

        solicitudPaseoUbicacionEnVivoRepository.save(ubicacionEnVivo);

        return BatchIngestaResDto.builder()
                .puntosProcesados(puntos.size())
                .paseoActivo(true)
                .build();
    }

    @Transactional(readOnly = true)
    public UbicacionEnVivoResDto obtenerUbicacionEnVivo(String solicitudUuid) {
        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuid(solicitudUuid.trim());
        if (solicitud == null) {
            return null;
        }
        SolicitudPaseoUbicacionEnVivo ubicacionEnVivo = solicitudPaseoUbicacionEnVivoRepository.findBySolicitudPaseoId(solicitud.getId());
        if (ubicacionEnVivo == null) {
            return null;
        }
        long retrasoSegundos = 0L;
        if (ubicacionEnVivo.getFechaHoraGps() != null) {
            retrasoSegundos = Math.abs(Duration.between(ubicacionEnVivo.getFechaHoraGps(), LocalDateTime.now(ZoneOffset.UTC)).getSeconds());
        }
        boolean senalDegradada = retrasoSegundos > 45;
        return solicitudPaseoUbicacionEnVivoDtoMapper.toResDto(ubicacionEnVivo, senalDegradada);
    }

    @Transactional(readOnly = true)
    public SolicitudPaseoRecorridoResDto obtenerRecorridoConsolidado(String solicitudUuid) throws BadRequestException {
        SolicitudPaseo solicitud = solicitudPaseoRepository.findByUuidWithDetails(solicitudUuid.trim());
        if (solicitud == null) {
            solicitud = solicitudPaseoRepository.findByUuid(solicitudUuid.trim());
        }
        if (solicitud == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró la solicitud de paseo.");
        }
        SolicitudPaseoRecorrido recorrido = solicitudPaseoRecorridoRepository.findBySolicitudPaseoId(solicitud.getId());
        if (recorrido == null) {
            throw new BadRequestException(MessageCodes.ResponseCodeBR98, "No se encontró el recorrido histórico consolidado para este paseo.");
        }
        return solicitudPaseoRecorridoDtoMapper.toResDto(recorrido);
    }

    private SolicitudPaseoResDto toResDtoConHoraLima(SolicitudPaseo solicitud, List<SolicitudPaseoMascota> mascotas) {
        SolicitudPaseoResDto dto = solicitudPaseoDtoMapper.toResDto(solicitud, mascotas);
        dto.setHoraVencimiento(UtilMethods.convertirUtcALima(dto.getHoraVencimiento()));
        dto.setCreadoEl(UtilMethods.convertirUtcALima(dto.getCreadoEl()));
        return dto;
    }
}

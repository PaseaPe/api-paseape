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
import com.paseape.apipaseape.domain.entity.Cliente;
import com.paseape.apipaseape.domain.entity.EstadoReporte;
import com.paseape.apipaseape.domain.entity.FolderDigitalDocument;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.Paseador;
import com.paseape.apipaseape.domain.entity.ReporteIncidencia;
import com.paseape.apipaseape.domain.entity.ReporteSeguimiento;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.SolicitudPaseoEstado;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.request.GestionarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.DocumentUrlResDto;
import com.paseape.apipaseape.infrastructure.dto.response.PageResponseDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteDetalleResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteResumenResDto;
import com.paseape.apipaseape.infrastructure.dto.response.SolicitudReportableResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.IReporteDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private IReporteIncidenciaRepository reporteIncidenciaRepository;
    @Mock
    private IReporteSeguimientoRepository reporteSeguimientoRepository;
    @Mock
    private ICategoriaReporteRepository categoriaReporteRepository;
    @Mock
    private IEstadoReporteRepository estadoReporteRepository;
    @Mock
    private ISolicitudPaseoRepository solicitudPaseoRepository;
    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IAdministradorRepository administradorRepository;
    @Mock
    private INotificacionRepository notificacionRepository;
    @Mock
    private DigitalDocumentService digitalDocumentService;
    @Mock
    private PenalidadService penalidadService;

    private IReporteDtoMapper dtoMapper;
    private ReporteService service;

    private Usuario clienteUsuario;
    private Usuario paseadorUsuario;
    private Usuario adminUsuario;
    private Administrador admin;
    private SolicitudPaseo solicitud;
    private CategoriaReporte categoriaMaltrato;
    private EstadoReporte estadoPendiente;
    private EstadoReporte estadoResuelto;

    @BeforeEach
    void setUp() {
        dtoMapper = Mappers.getMapper(IReporteDtoMapper.class);
        service = new ReporteService(
                reporteIncidenciaRepository,
                reporteSeguimientoRepository,
                categoriaReporteRepository,
                estadoReporteRepository,
                solicitudPaseoRepository,
                usuarioRepository,
                administradorRepository,
                notificacionRepository,
                digitalDocumentService,
                penalidadService,
                dtoMapper
        );

        clienteUsuario = Usuario.builder()
                .id(10L).uuid(UUID.randomUUID().toString())
                .nombres("Diego").apellidos("Aparicio").correo("cliente@paseape.com").build();
        paseadorUsuario = Usuario.builder()
                .id(20L).uuid(UUID.randomUUID().toString())
                .nombres("Carlos").apellidos("Pérez").correo("paseador@paseape.com").build();
        adminUsuario = Usuario.builder()
                .id(1L).uuid(UUID.randomUUID().toString())
                .nombres("Admin").apellidos("PaseaPe").correo("admin@paseape.com").build();
        admin = Administrador.builder()
                .id(5L).uuid(UUID.randomUUID().toString()).codigoEmpleado("ADM-001").usuario(adminUsuario).build();

        solicitud = SolicitudPaseo.builder()
                .id(100L).uuid(UUID.randomUUID().toString()).codigoReserva("PAS-PROG-202612-0001")
                .cliente(Cliente.builder().id(1L).usuario(clienteUsuario).build())
                .paseador(Paseador.builder().id(2L).usuario(paseadorUsuario).build())
                .build();

        categoriaMaltrato = CategoriaReporte.builder()
                .id(Constant.ID_CATEGORIA_REPORTE_MALTRATO)
                .descripcion("MALTRATO_O_RIESGO_MASCOTA")
                .requierePaseo(true)
                .prioridadSugerida(1)
                .estado(1)
                .build();

        estadoPendiente = EstadoReporte.builder()
                .id(Constant.ID_ESTADO_REPORTE_PENDIENTE)
                .descripcion("PENDIENTE")
                .esTerminal(false)
                .build();
        estadoResuelto = EstadoReporte.builder()
                .id(Constant.ID_ESTADO_REPORTE_RESUELTO)
                .descripcion("RESUELTO")
                .esTerminal(true)
                .build();
    }

    @Test
    @DisplayName("crearReporte - Deduce reportado de solicitud, sube evidencias y notifica a reportante y admins")
    void testCrearReporte_ConEvidencias_Exito() throws BadRequestException {
        MockMultipartFile foto = new MockMultipartFile("evidencias", "foto.jpg", "image/jpeg", "bytes".getBytes());
        FolderDigitalDocument folder = FolderDigitalDocument.builder().id(88L).uuid(UUID.randomUUID().toString()).build();

        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(categoriaReporteRepository.findById(1)).thenReturn(categoriaMaltrato);
        when(estadoReporteRepository.findById(1)).thenReturn(estadoPendiente);
        when(solicitudPaseoRepository.findByUuidWithDetails(solicitud.getUuid())).thenReturn(solicitud);
        when(reporteIncidenciaRepository.countByCodigoReportePrefix(anyString())).thenReturn(0L);
        when(digitalDocumentService.subirEvidenciasReporte(anyString(), anyList())).thenReturn(folder);
        when(digitalDocumentService.obtenerUrlsDocumentosPorFolder(88L)).thenReturn(
                List.of(DocumentUrlResDto.builder().url("https://oci/foto.jpg").build())
        );
        when(administradorRepository.findAllByEstado(Constant.ESTADO_LOGICO_ACTIVO)).thenReturn(List.of(admin));
        when(reporteIncidenciaRepository.save(any(ReporteIncidencia.class))).thenAnswer(inv -> {
            ReporteIncidencia r = inv.getArgument(0);
            r.setId(500L);
            r.setCreadoEl(LocalDateTime.of(2026, 12, 2, 16, 0, 0));
            return r;
        });

        ReporteDetalleResDto res = service.crearReporte(
                "cliente@paseape.com",
                RegistrarReporteReqDto.builder()
                        .solicitudPaseoUuid(solicitud.getUuid())
                        .categoriaReporteId(1)
                        .titulo("Trato inadecuado durante el paseo")
                        .descripcion("El paseador jaló fuertemente la correa de mi mascota.")
                        .build(),
                List.of(foto)
        );

        assertNotNull(res);
        assertTrue(res.getCodigoReporte().startsWith("REP-"));
        assertEquals(paseadorUsuario.getUuid(), res.getReportadoUuid());
        assertEquals(1, res.getEvidencias().size());
        verify(notificacionRepository, times(2)).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("gestionarReporte - Resuelve con penalidad grave, crea seguimiento y notifica")
    void testGestionarReporte_ResueltoConPenalidadGrave() throws BadRequestException {
        ReporteIncidencia reporte = ReporteIncidencia.builder()
                .id(500L).uuid(UUID.randomUUID().toString()).codigoReporte("REP-202612-0001")
                .solicitudPaseo(solicitud).usuarioReportante(clienteUsuario).usuarioReportado(paseadorUsuario)
                .categoriaReporte(categoriaMaltrato).estadoReporte(estadoPendiente)
                .titulo("Incidente grave").descripcion("Detalle")
                .creadoEl(LocalDateTime.of(2026, 12, 2, 15, 0, 0))
                .build();

        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);
        when(reporteIncidenciaRepository.findByUuid(reporte.getUuid())).thenReturn(reporte);
        when(estadoReporteRepository.findById(Constant.ID_ESTADO_REPORTE_RESUELTO)).thenReturn(estadoResuelto);
        when(reporteIncidenciaRepository.save(any(ReporteIncidencia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reporteSeguimientoRepository.findAllByReporteIncidenciaIdOrderByCreadoElAsc(500L)).thenReturn(List.of());

        ReporteDetalleResDto res = service.gestionarReporte(
                "admin@paseape.com",
                reporte.getUuid(),
                GestionarReporteReqDto.builder()
                        .estadoNuevoId(Constant.ID_ESTADO_REPORTE_RESUELTO)
                        .comentarioInterno("Evidencia confirmada tras revisión.")
                        .resolucionResumen("Se confirma falta grave y se sanciona al paseador.")
                        .visibleUsuario(true)
                        .aplicarPenalidadGrave(true)
                        .build()
        );

        assertNotNull(res);
        assertEquals("RESUELTO", res.getEstadoDescripcion());
        assertNotNull(res.getFechaResolucion());
        verify(reporteSeguimientoRepository).save(any(ReporteSeguimiento.class));
        verify(notificacionRepository).save(any(Notificacion.class));
        verify(penalidadService).registrarPenalidad(
                eq(paseadorUsuario),
                eq(Constant.COD_PENALIDAD_REPORTE_GRAVE),
                eq(solicitud),
                eq(Constant.ORIGEN_DETECCION_REPORTE),
                anyString()
        );
    }

    @Test
    @DisplayName("gestionarReporte - Falla si el reporte ya está en estado terminal")
    void testGestionarReporte_YaCerrado() {
        ReporteIncidencia reporteCerrado = ReporteIncidencia.builder()
                .id(500L).uuid(UUID.randomUUID().toString()).estadoReporte(estadoResuelto).build();

        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);
        when(reporteIncidenciaRepository.findByUuid(reporteCerrado.getUuid())).thenReturn(reporteCerrado);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                service.gestionarReporte("admin@paseape.com", reporteCerrado.getUuid(),
                        GestionarReporteReqDto.builder()
                                .estadoNuevoId(Constant.ID_ESTADO_REPORTE_EN_REVISION)
                                .comentarioInterno("Intento reabrir")
                                .build()));

        assertEquals(MessageCodes.ResponseCodeBR03, ex.code);
        verify(reporteSeguimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("listarSolicitudesReportables - Retorna paseos filtrados con etiqueta y contraparte")
    void testListarSolicitudesReportables() throws BadRequestException {
        solicitud.setSolicitudPaseoEstado(new SolicitudPaseoEstado(Constant.ID_ESTADO_SOLICITUD_FINALIZADA, null, "FINALIZADA", null, null, null, null, null, null));
        solicitud.setCreadoEl(LocalDateTime.of(2026, 12, 2, 16, 0, 0));

        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(solicitudPaseoRepository.findSolicitudesReportablesByUsuarioId(eq(10L), anyList()))
                .thenReturn(List.of(solicitud));

        List<SolicitudReportableResDto> res = service.listarSolicitudesReportables("cliente@paseape.com");

        assertEquals(1, res.size());
        assertEquals(paseadorUsuario.getUuid(), res.get(0).getContraparteUuid());
        assertEquals("Carlos Pérez", res.get(0).getContraparteNombre());
        assertTrue(res.get(0).getEtiquetaCombo().contains("PAS-PROG-202612-0001"));
        assertTrue(res.get(0).getEtiquetaCombo().contains("FINALIZADA"));
    }

    @Test
    @DisplayName("listarMisReportes - Retorna página de reportes propios en hora Lima")
    void testListarMisReportes() throws BadRequestException {
        ReporteIncidencia reporte = ReporteIncidencia.builder()
                .id(500L).uuid(UUID.randomUUID().toString()).codigoReporte("REP-202612-0001")
                .usuarioReportante(clienteUsuario).usuarioReportado(paseadorUsuario)
                .categoriaReporte(categoriaMaltrato).estadoReporte(estadoPendiente)
                .titulo("Incidente").creadoEl(LocalDateTime.of(2026, 12, 2, 16, 0, 0))
                .build();
        org.springframework.data.domain.Page<ReporteIncidencia> page = new org.springframework.data.domain.PageImpl<>(List.of(reporte));

        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(reporteIncidenciaRepository.findByUsuarioReportanteIdPaginado(eq(10L), isNull(), any()))
                .thenReturn(page);

        PageResponseDto<ReporteResumenResDto> res = service.listarMisReportes("cliente@paseape.com", null, 0, 10);

        assertEquals(1, res.getItems().size());
        assertEquals("REP-202612-0001", res.getItems().get(0).getCodigoReporte());
        assertEquals(LocalDateTime.of(2026, 12, 2, 11, 0, 0), res.getItems().get(0).getCreadoEl());
    }

    @Test
    @DisplayName("obtenerMiDetalleReporte - Filtra seguimientos visibles y rechaza si pertenece a otro usuario")
    void testObtenerMiDetalleReporte_SoloSeguimientosVisiblesYRechazaAjeno() throws BadRequestException {
        ReporteIncidencia reporte = ReporteIncidencia.builder()
                .id(500L).uuid(UUID.randomUUID().toString()).codigoReporte("REP-202612-0001")
                .usuarioReportante(clienteUsuario).usuarioReportado(paseadorUsuario)
                .categoriaReporte(categoriaMaltrato).estadoReporte(estadoResuelto)
                .titulo("Incidente").descripcion("Detalle")
                .creadoEl(LocalDateTime.of(2026, 12, 2, 16, 0, 0))
                .build();

        ReporteSeguimiento segInterno = ReporteSeguimiento.builder()
                .uuid(UUID.randomUUID().toString()).administrador(admin)
                .estadoNuevo(estadoResuelto).comentarioInterno("Nota interna oculta")
                .visibleUsuario(false).creadoEl(LocalDateTime.of(2026, 12, 2, 17, 0, 0)).build();
        ReporteSeguimiento segVisible = ReporteSeguimiento.builder()
                .uuid(UUID.randomUUID().toString()).administrador(admin)
                .estadoNuevo(estadoResuelto).comentarioInterno("Respuesta visible al usuario")
                .visibleUsuario(true).creadoEl(LocalDateTime.of(2026, 12, 2, 18, 0, 0)).build();

        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(reporteIncidenciaRepository.findByUuid(reporte.getUuid())).thenReturn(reporte);
        when(reporteSeguimientoRepository.findAllByReporteIncidenciaIdOrderByCreadoElAsc(500L))
                .thenReturn(List.of(segInterno, segVisible));

        ReporteDetalleResDto res = service.obtenerMiDetalleReporte("cliente@paseape.com", reporte.getUuid());

        assertEquals(1, res.getSeguimientos().size());
        assertEquals("Respuesta visible al usuario", res.getSeguimientos().get(0).getComentarioInterno());

        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(paseadorUsuario);
        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                service.obtenerMiDetalleReporte("paseador@paseape.com", reporte.getUuid()));
        assertEquals(MessageCodes.ResponseCodeBR03, ex.code);
    }
}

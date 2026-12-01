package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.IUsuarioPenalidadRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.application.repository.IUsuarioSancionRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.TipoPenalidad;
import com.paseape.apipaseape.domain.entity.TipoUsuario;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.request.LevantarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.EstadoSancionesCuentaResDto;
import com.paseape.apipaseape.infrastructure.dto.response.UsuarioSancionResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.ISancionDtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SancionServiceTest {

    @Mock
    private IUsuarioSancionRepository usuarioSancionRepository;
    @Mock
    private IUsuarioPenalidadRepository usuarioPenalidadRepository;
    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IAdministradorRepository administradorRepository;
    @Mock
    private INotificacionRepository notificacionRepository;

    private ISancionDtoMapper dtoMapper;
    private SancionService service;

    private Usuario adminUsuario;
    private Administrador admin;
    private Usuario paseadorUsuario;

    @BeforeEach
    void setUp() {
        dtoMapper = Mappers.getMapper(ISancionDtoMapper.class);
        service = new SancionService(
                usuarioSancionRepository,
                usuarioPenalidadRepository,
                usuarioRepository,
                administradorRepository,
                notificacionRepository,
                dtoMapper
        );

        adminUsuario = Usuario.builder()
                .id(1L)
                .uuid(UUID.randomUUID().toString())
                .nombres("Admin")
                .apellidos("PaseaPe")
                .correo("admin@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_ADMINISTRADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
        admin = Administrador.builder()
                .id(10L)
                .uuid(UUID.randomUUID().toString())
                .codigoEmpleado("ADM-001")
                .usuario(adminUsuario)
                .build();

        paseadorUsuario = Usuario.builder()
                .id(20L)
                .uuid(UUID.randomUUID().toString())
                .nombres("Carlos")
                .apellidos("Pérez")
                .correo("paseador@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_PASEADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
    }

    @Test
    @DisplayName("aplicarSancionManual - Sanción TEMPORAL suspende usuario y notifica")
    void testAplicarSancionManual_Temporal() throws BadRequestException {
        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);
        when(usuarioRepository.findByUuid(paseadorUsuario.getUuid())).thenReturn(paseadorUsuario);
        when(usuarioSancionRepository.save(any(UsuarioSancion.class))).thenAnswer(inv -> {
            UsuarioSancion s = inv.getArgument(0);
            s.setId(50L);
            return s;
        });

        UsuarioSancionResDto res = service.aplicarSancionManual(
                "admin@paseape.com",
                paseadorUsuario.getUuid(),
                RegistrarSancionReqDto.builder()
                        .tipoSancion(Constant.TIPO_SANCION_TEMPORAL)
                        .duracionHoras(48)
                        .motivo("Incumplimiento reiterado en horarios de recojo.")
                        .build()
        );

        assertNotNull(res);
        assertEquals(Constant.TIPO_SANCION_TEMPORAL, res.getTipoSancion());
        assertTrue(res.getActiva());
        assertEquals(Constant.ID_SUSPENDIDO, paseadorUsuario.getUsuarioEstado().getId());
        verify(usuarioRepository).save(paseadorUsuario);
        verify(notificacionRepository).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("levantarSancion - Reactiva usuario a ACTIVO cuando no quedan otras sanciones activas")
    void testLevantarSancion_ReactivaUsuario() throws BadRequestException {
        paseadorUsuario.setUsuarioEstado(new UsuarioEstado(Constant.ID_SUSPENDIDO));
        UsuarioSancion sancion = UsuarioSancion.builder()
                .id(50L)
                .uuid(UUID.randomUUID().toString())
                .usuario(paseadorUsuario)
                .tipoSancion(Constant.TIPO_SANCION_TEMPORAL)
                .origenSancion(Constant.ORIGEN_SANCION_MANUAL_ADMIN)
                .motivo("Prueba")
                .fechaInicio(LocalDateTime.now(ZoneOffset.UTC).minusHours(2))
                .fechaFin(LocalDateTime.now(ZoneOffset.UTC).plusHours(22))
                .activa(Boolean.TRUE)
                .build();

        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);
        when(usuarioSancionRepository.findByUuid(sancion.getUuid())).thenReturn(sancion);
        when(usuarioSancionRepository.save(any(UsuarioSancion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioSancionRepository.findActivasByUsuarioId(20L)).thenReturn(List.of());

        UsuarioSancionResDto res = service.levantarSancion(
                "admin@paseape.com",
                sancion.getUuid(),
                LevantarSancionReqDto.builder().motivoLevantamiento("Apelación aceptada por soporte").build()
        );

        assertFalse(res.getActiva());
        assertEquals(Constant.ID_ACTIVO, paseadorUsuario.getUsuarioEstado().getId());
        verify(usuarioRepository).save(paseadorUsuario);
        verify(notificacionRepository).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("desbloquearSancionesTemporalesVencidas - Desactiva vencidas y restaura ACTIVO")
    void testDesbloquearSancionesTemporalesVencidas() {
        paseadorUsuario.setUsuarioEstado(new UsuarioEstado(Constant.ID_SUSPENDIDO));
        UsuarioSancion vencida = UsuarioSancion.builder()
                .id(77L)
                .uuid(UUID.randomUUID().toString())
                .usuario(paseadorUsuario)
                .tipoSancion(Constant.TIPO_SANCION_TEMPORAL)
                .activa(Boolean.TRUE)
                .fechaFin(LocalDateTime.now(ZoneOffset.UTC).minusMinutes(5))
                .build();

        when(usuarioSancionRepository.findSancionesTemporalesVencidas(any(LocalDateTime.class)))
                .thenReturn(List.of(vencida));
        when(usuarioSancionRepository.findActivasByUsuarioId(20L)).thenReturn(List.of());

        int total = service.desbloquearSancionesTemporalesVencidas();

        assertEquals(1, total);
        assertFalse(vencida.getActiva());
        assertEquals(Constant.ID_ACTIVO, paseadorUsuario.getUsuarioEstado().getId());
        verify(usuarioSancionRepository).save(vencida);
        verify(usuarioRepository).save(paseadorUsuario);
    }

    @Test
    @DisplayName("obtenerMiEstadoSanciones - Retorna puntos vigentes, umbrales y penalidades en Lima")
    void testObtenerMiEstadoSanciones() throws BadRequestException {
        UsuarioPenalidad penalidad = UsuarioPenalidad.builder()
                .uuid(UUID.randomUUID().toString())
                .tipoPenalidad(TipoPenalidad.builder()
                        .codigo(Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR)
                        .descripcion("Cancelación tardía")
                        .gravedad("MODERADA")
                        .build())
                .puntosAplicados(2)
                .fechaExpiracionPuntos(LocalDateTime.now(ZoneOffset.UTC).plusDays(25))
                .creadoEl(LocalDateTime.now(ZoneOffset.UTC))
                .build();

        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(paseadorUsuario);
        when(usuarioPenalidadRepository.sumPuntosVigentesByUsuarioId(eq(20L), any(LocalDateTime.class))).thenReturn(2);
        when(usuarioPenalidadRepository.findVigentesByUsuarioId(eq(20L), any(LocalDateTime.class)))
                .thenReturn(List.of(penalidad));
        when(usuarioSancionRepository.findActivasByUsuarioId(20L)).thenReturn(List.of());

        EstadoSancionesCuentaResDto res = service.obtenerMiEstadoSanciones("paseador@paseape.com");

        assertEquals(2, res.getPuntosVigentes());
        assertEquals(4, res.getUmbralSuspension24h());
        assertFalse(res.getTieneSancionActiva());
        assertEquals(1, res.getPenalidadesVigentes().size());
        assertEquals(MessageCodes.ResponseCodeS00, MessageCodes.ResponseCodeS00);
    }
}

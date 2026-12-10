package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.INotificacionRepository;
import com.paseape.apipaseape.application.repository.ITipoPenalidadRepository;
import com.paseape.apipaseape.application.repository.IUsuarioPenalidadRepository;
import com.paseape.apipaseape.domain.entity.Notificacion;
import com.paseape.apipaseape.domain.entity.SolicitudPaseo;
import com.paseape.apipaseape.domain.entity.TipoPenalidad;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioPenalidad;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PenalidadServiceTest {

    @Mock
    private ITipoPenalidadRepository tipoPenalidadRepository;
    @Mock
    private IUsuarioPenalidadRepository usuarioPenalidadRepository;
    @Mock
    private INotificacionRepository notificacionRepository;
    @Mock
    private SancionService sancionService;

    private PenalidadService service;
    private Usuario usuario;
    private SolicitudPaseo solicitud;

    @BeforeEach
    void setUp() {
        service = new PenalidadService(
                tipoPenalidadRepository,
                usuarioPenalidadRepository,
                notificacionRepository,
                sancionService
        );
        usuario = Usuario.builder().id(20L).uuid(UUID.randomUUID().toString()).correo("paseador@paseape.com").build();
        solicitud = SolicitudPaseo.builder().id(100L).uuid(UUID.randomUUID().toString()).codigoReserva("PAS-001").build();
    }

    @Test
    @DisplayName("registrarPenalidad - Idempotente si ya existe para misma solicitud, usuario y tipo")
    void testRegistrarPenalidad_Idempotencia() {
        TipoPenalidad tipo = TipoPenalidad.builder()
                .id(1).codigo(Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR)
                .puntos(2).diasVigenciaPuntos(30).estado(1).build();
        when(tipoPenalidadRepository.findByCodigo(Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR)).thenReturn(tipo);
        when(usuarioPenalidadRepository.existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(100L, 20L, 1)).thenReturn(true);

        UsuarioPenalidad res = service.registrarPenalidad(
                usuario, Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR, solicitud,
                Constant.ORIGEN_DETECCION_CANCELACION, "Motivo");

        assertNull(res);
        verify(usuarioPenalidadRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrarPenalidad - 4 puntos dispara suspensión automática de 24 horas")
    void testRegistrarPenalidad_Escalamiento24h() {
        TipoPenalidad tipo = TipoPenalidad.builder()
                .id(1).codigo(Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR)
                .descripcion("Cancelación tardía").puntos(2).diasVigenciaPuntos(30)
                .disparaSancionInmediata(false).estado(1).build();
        UsuarioSancion sancion24h = UsuarioSancion.builder().id(9L).uuid(UUID.randomUUID().toString()).build();

        when(tipoPenalidadRepository.findByCodigo(Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR)).thenReturn(tipo);
        when(usuarioPenalidadRepository.existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(100L, 20L, 1)).thenReturn(false);
        when(usuarioPenalidadRepository.save(any(UsuarioPenalidad.class))).thenAnswer(inv -> {
            UsuarioPenalidad p = inv.getArgument(0);
            p.setId(55L);
            return p;
        });
        when(usuarioPenalidadRepository.sumPuntosVigentesByUsuarioId(eq(20L), any(LocalDateTime.class))).thenReturn(4);
        when(sancionService.aplicarSancionAutomatica(eq(usuario), eq(24), anyString(), eq(false))).thenReturn(sancion24h);

        UsuarioPenalidad res = service.registrarPenalidad(
                usuario, Constant.COD_PENALIDAD_CANCELACION_TARDIA_PASEADOR, solicitud,
                Constant.ORIGEN_DETECCION_CANCELACION, "Motivo");

        assertNotNull(res);
        assertEquals(sancion24h, res.getUsuarioSancion());
        verify(notificacionRepository).save(any(Notificacion.class));
        verify(sancionService).aplicarSancionAutomatica(eq(usuario), eq(24), anyString(), eq(false));
    }

    @Test
    @DisplayName("registrarPenalidad - >=10 puntos dispara suspensión 30 días y alerta a admins")
    void testRegistrarPenalidad_Escalamiento30d() {
        TipoPenalidad tipo = TipoPenalidad.builder()
                .id(3).codigo(Constant.COD_PENALIDAD_NO_SHOW_PASEADOR)
                .descripcion("No show").puntos(3).diasVigenciaPuntos(30)
                .disparaSancionInmediata(false).estado(1).build();
        UsuarioSancion sancion30d = UsuarioSancion.builder().id(12L).uuid(UUID.randomUUID().toString()).build();

        when(tipoPenalidadRepository.findByCodigo(Constant.COD_PENALIDAD_NO_SHOW_PASEADOR)).thenReturn(tipo);
        when(usuarioPenalidadRepository.existsBySolicitudPaseoIdAndUsuarioIdAndTipoPenalidadId(100L, 20L, 3)).thenReturn(false);
        when(usuarioPenalidadRepository.save(any(UsuarioPenalidad.class))).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioPenalidadRepository.sumPuntosVigentesByUsuarioId(eq(20L), any(LocalDateTime.class))).thenReturn(10);
        when(sancionService.aplicarSancionAutomatica(eq(usuario), eq(720), anyString(), eq(true))).thenReturn(sancion30d);

        UsuarioPenalidad res = service.registrarPenalidad(
                usuario, Constant.COD_PENALIDAD_NO_SHOW_PASEADOR, solicitud,
                Constant.ORIGEN_DETECCION_SCHEDULER, "No inició");

        assertNotNull(res);
        verify(sancionService).aplicarSancionAutomatica(eq(usuario), eq(720), anyString(), eq(true));
    }
}

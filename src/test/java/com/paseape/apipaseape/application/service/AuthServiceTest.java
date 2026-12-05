package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IClienteRepository;
import com.paseape.apipaseape.application.repository.IPaseadorRepository;
import com.paseape.apipaseape.application.repository.ISolicitudPaseoRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.application.repository.IUsuarioSancionRepository;
import com.paseape.apipaseape.domain.entity.TipoUsuario;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.domain.entity.UsuarioSancion;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.dto.request.LoginReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.AuthResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.mapper.dto.IPerfilDtoMapper;
import com.paseape.apipaseape.infrastructure.repository.http.BrevoEmailHttpRepository;
import com.paseape.apipaseape.infrastructure.repository.http.GoogleTokenVerifierHttpRepository;
import com.paseape.apipaseape.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private GoogleTokenVerifierHttpRepository googleTokenVerifier;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private MascotaService mascotaService;
    @Mock
    private BrevoEmailHttpRepository brevoEmailHttpRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IClienteRepository clienteRepository;
    @Mock
    private IPaseadorRepository paseadorRepository;
    @Mock
    private IUsuarioSancionRepository usuarioSancionRepository;
    @Mock
    private ISolicitudPaseoRepository solicitudPaseoRepository;
    @Mock
    private IPerfilDtoMapper perfilDtoMapper;

    private AuthService authService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                googleTokenVerifier,
                jwtTokenProvider,
                passwordEncoder,
                mascotaService,
                brevoEmailHttpRepository,
                eventPublisher,
                usuarioRepository,
                clienteRepository,
                paseadorRepository,
                usuarioSancionRepository,
                solicitudPaseoRepository,
                perfilDtoMapper
        );

        usuario = Usuario.builder()
                .id(20L)
                .uuid(UUID.randomUUID().toString())
                .nombres("Carlos")
                .apellidos("Pérez")
                .correo("paseador@paseape.com")
                .contrasenaHash("hash")
                .tipoUsuario(new TipoUsuario(Constant.ID_PASEADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_SUSPENDIDO))
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .build();
    }

    @Test
    @DisplayName("loginLocal - Usuario SUSPENDIDO sin paseo EN_CURSO devuelve motivo y fechaFinSuspension en Lima")
    void testLoginLocal_SuspendidoSinPaseoEnCurso() throws BadRequestException {
        LocalDateTime fechaFinUtc = LocalDateTime.of(2026, 12, 6, 3, 0, 0);
        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(usuario);
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);
        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of());
        when(usuarioSancionRepository.findActivasByUsuarioId(20L)).thenReturn(List.of(
                UsuarioSancion.builder()
                        .motivo("Acumulación de 4 puntos de penalidad.")
                        .fechaFin(fechaFinUtc)
                        .build()
        ));
        when(jwtTokenProvider.generateToken(20L, "paseador@paseape.com", Constant.ROL_PASEADOR)).thenReturn("jwt-token");

        LoginReqDto req = new LoginReqDto();
        req.setCorreo("paseador@paseape.com");
        req.setContrasena("123456");

        AuthResDto res = authService.loginLocal(req);

        assertTrue(res.getSuspendido());
        assertEquals("Acumulación de 4 puntos de penalidad.", res.getMotivoSuspension());
        assertEquals(LocalDateTime.of(2026, 12, 5, 22, 0, 0), res.getFechaFinSuspension());
    }

    @Test
    @DisplayName("loginLocal - Usuario SUSPENDIDO CON paseo EN_CURSO devuelve suspendido=false sin datos de suspensión")
    void testLoginLocal_SuspendidoConPaseoEnCurso() throws BadRequestException {
        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(usuario);
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);
        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of("uuid-paseo-activo"));
        when(jwtTokenProvider.generateToken(20L, "paseador@paseape.com", Constant.ROL_PASEADOR)).thenReturn("jwt-token");

        LoginReqDto req = new LoginReqDto();
        req.setCorreo("paseador@paseape.com");
        req.setContrasena("123456");

        AuthResDto res = authService.loginLocal(req);

        assertFalse(res.getSuspendido());
        assertNull(res.getMotivoSuspension());
        assertNull(res.getFechaFinSuspension());
    }

    @Test
    @DisplayName("loginLocal - Usuario BLOQUEADO sin paseo EN_CURSO falla y CON paseo EN_CURSO permite ingresar")
    void testLoginLocal_BloqueadoConYSinPaseoEnCurso() throws BadRequestException {
        usuario.setUsuarioEstado(new UsuarioEstado(Constant.ID_BLOQUEADO));
        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(usuario);
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);

        LoginReqDto req = new LoginReqDto();
        req.setCorreo("paseador@paseape.com");
        req.setContrasena("123456");

        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of());
        assertThrows(BadRequestException.class, () -> authService.loginLocal(req));

        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of("uuid-paseo-activo"));
        when(jwtTokenProvider.generateToken(20L, "paseador@paseape.com", Constant.ROL_PASEADOR)).thenReturn("jwt-token");

        AuthResDto res = authService.loginLocal(req);
        assertFalse(res.getSuspendido());
    }
}

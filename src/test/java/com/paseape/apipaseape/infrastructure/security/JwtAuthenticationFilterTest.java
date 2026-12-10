package com.paseape.apipaseape.infrastructure.security;

import com.paseape.apipaseape.application.repository.ISolicitudPaseoRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private ISolicitudPaseoRepository solicitudPaseoRepository;
    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(jwtTokenProvider, usuarioRepository, solicitudPaseoRepository);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockValidJwt(String email, String role, int estadoId) {
        when(jwtTokenProvider.validateToken("tok")).thenReturn(true);
        when(jwtTokenProvider.getEmailFromToken("tok")).thenReturn(email);
        when(jwtTokenProvider.getRoleFromToken("tok")).thenReturn(role);
        when(usuarioRepository.findByCorreo(email)).thenReturn(
                Usuario.builder().id(20L).correo(email).usuarioEstado(new UsuarioEstado(estadoId)).build()
        );
    }

    @Test
    @DisplayName("Usuario SUSPENDIDO sin paseo EN_CURSO es bloqueado (403) en otros endpoints y permitido en estado-sanciones")
    void testSuspendidoSinPaseoEnCurso() throws Exception {
        mockValidJwt("paseador@paseape.com", "PASEADOR", Constant.ID_SUSPENDIDO);
        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of());

        MockHttpServletRequest reqBloqueado = new MockHttpServletRequest("GET", "/api-paseape/paseador/solicitudes/disponibles");
        reqBloqueado.addHeader("Authorization", "Bearer tok");
        MockHttpServletResponse resBloqueado = new MockHttpServletResponse();
        filter.doFilter(reqBloqueado, resBloqueado, filterChain);
        assertEquals(403, resBloqueado.getStatus());
        verify(filterChain, never()).doFilter(reqBloqueado, resBloqueado);

        MockHttpServletRequest reqEstado = new MockHttpServletRequest("GET", "/api-paseape/mi-cuenta/estado-sanciones");
        reqEstado.addHeader("Authorization", "Bearer tok");
        MockHttpServletResponse resEstado = new MockHttpServletResponse();
        filter.doFilter(reqEstado, resEstado, filterChain);
        verify(filterChain, times(1)).doFilter(reqEstado, resEstado);
    }

    @Test
    @DisplayName("Usuario SUSPENDIDO o BLOQUEADO con paseo EN_CURSO solo puede acceder a ese paseo específico")
    void testSancionadoConPaseoEnCurso() throws Exception {
        String uuidEnCurso = "a1b2c3d4-e5f6-4a8b-9c0d-1e2f3a4b5c6d";
        String otroUuid = "b2c3d4e5-f6a7-4b8c-9d0e-1f2a3b4c5d6e";
        mockValidJwt("paseador@paseape.com", "PASEADOR", Constant.ID_BLOQUEADO);
        when(solicitudPaseoRepository.findUuidsEnCursoByUsuarioId(20L, Constant.ID_ESTADO_SOLICITUD_EN_CURSO))
                .thenReturn(List.of(uuidEnCurso));

        // Permitido: finalizar su paseo EN_CURSO
        MockHttpServletRequest reqFinalizar = new MockHttpServletRequest("PATCH", "/api-paseape/paseador/solicitudes/" + uuidEnCurso + "/finalizar");
        reqFinalizar.addHeader("Authorization", "Bearer tok");
        MockHttpServletResponse resFinalizar = new MockHttpServletResponse();
        filter.doFilter(reqFinalizar, resFinalizar, filterChain);
        verify(filterChain, times(1)).doFilter(reqFinalizar, resFinalizar);

        // Bloqueado: otro UUID diferente
        MockHttpServletRequest reqOtro = new MockHttpServletRequest("PATCH", "/api-paseape/paseador/solicitudes/" + otroUuid + "/finalizar");
        reqOtro.addHeader("Authorization", "Bearer tok");
        MockHttpServletResponse resOtro = new MockHttpServletResponse();
        filter.doFilter(reqOtro, resOtro, filterChain);
        assertEquals(403, resOtro.getStatus());

        // Bloqueado: listar disponibles
        MockHttpServletRequest reqDisp = new MockHttpServletRequest("GET", "/api-paseape/paseador/solicitudes/disponibles");
        reqDisp.addHeader("Authorization", "Bearer tok");
        MockHttpServletResponse resDisp = new MockHttpServletResponse();
        filter.doFilter(reqDisp, resDisp, filterChain);
        assertEquals(403, resDisp.getStatus());
    }
}

package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.TipoUsuario;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.LevantarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarSancionReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SancionValidatorTest {

    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IAdministradorRepository administradorRepository;

    @InjectMocks
    private SancionValidator validator;

    private Usuario adminUsuario;
    private Administrador admin;
    private Usuario paseadorSuspendido;

    @BeforeEach
    void setUp() {
        adminUsuario = Usuario.builder()
                .id(1L)
                .correo("admin@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_ADMINISTRADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
        admin = Administrador.builder().id(10L).usuario(adminUsuario).build();

        paseadorSuspendido = Usuario.builder()
                .id(20L)
                .correo("paseador@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_PASEADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_SUSPENDIDO))
                .build();
    }

    @Test
    @DisplayName("validateAplicarSancion - Rechaza TEMPORAL sin duracion_horas válida")
    void testValidateAplicarSancion_TemporalSinDuracion() {
        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);

        ResponseDto<?> err = validator.validateAplicarSancion(
                "admin@paseape.com",
                UUID.randomUUID().toString(),
                RegistrarSancionReqDto.builder()
                        .tipoSancion("TEMPORAL")
                        .duracionHoras(0)
                        .motivo("Incumplimiento reiterado en servicio.")
                        .build()
        );

        assertNotNull(err);
        assertEquals(StatusCodes.Code400, err.getStatusCode());
    }

    @Test
    @DisplayName("validateLevantarSancion - Válido retorna null")
    void testValidateLevantarSancion_Valido() {
        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);

        ResponseDto<?> err = validator.validateLevantarSancion(
                "admin@paseape.com",
                UUID.randomUUID().toString(),
                LevantarSancionReqDto.builder().motivoLevantamiento("Aclarado con soporte").build()
        );

        assertNull(err);
    }

    @Test
    @DisplayName("validateObtenerMiEstadoSanciones - Permite consultar incluso a usuario SUSPENDIDO")
    void testValidateObtenerMiEstadoSanciones_UsuarioSuspendidoPermitido() {
        when(usuarioRepository.findByCorreo("paseador@paseape.com")).thenReturn(paseadorSuspendido);

        ResponseDto<?> err = validator.validateObtenerMiEstadoSanciones("paseador@paseape.com");

        assertNull(err);
    }
}

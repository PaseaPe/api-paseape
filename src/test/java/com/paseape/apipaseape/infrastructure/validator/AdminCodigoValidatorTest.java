package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.TipoUsuario;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.CodigoAdminReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCodigoValidatorTest {

    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IAdministradorRepository administradorRepository;

    @InjectMocks
    private AdminCodigoValidator validator;

    private Usuario adminUsuario;
    private Usuario clienteUsuario;
    private Administrador admin;

    @BeforeEach
    void setUp() {
        adminUsuario = Usuario.builder()
                .id(1L).correo("admin@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_ADMINISTRADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
        admin = Administrador.builder().id(10L).usuario(adminUsuario).build();

        clienteUsuario = Usuario.builder()
                .id(2L).correo("cliente@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_CLIENTE))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
    }

    @Test
    @DisplayName("validateActualizarCodigo - Rechaza longitud menor a 6 y acepta código válido de admin")
    void testValidateActualizarCodigo() {
        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);

        ResponseDto<?> errCorto = validator.validateActualizarCodigo(
                "admin@paseape.com", CodigoAdminReqDto.builder().codigo("12345").build());
        assertNotNull(errCorto);
        assertEquals(StatusCodes.Code400, errCorto.getStatusCode());

        ResponseDto<?> ok = validator.validateActualizarCodigo(
                "admin@paseape.com", CodigoAdminReqDto.builder().codigo("admin2026").build());
        assertNull(ok);
    }

    @Test
    @DisplayName("validateObtenerCodigo - Rechaza usuario sin rol ADMINISTRADOR")
    void testValidateObtenerCodigo_NoAdmin() {
        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);

        ResponseDto<?> err = validator.validateObtenerCodigo("cliente@paseape.com");

        assertNotNull(err);
        assertEquals(StatusCodes.Code400, err.getStatusCode());
    }
}

package com.paseape.apipaseape.infrastructure.validator;

import com.paseape.apipaseape.application.repository.IAdministradorRepository;
import com.paseape.apipaseape.application.repository.ICategoriaReporteRepository;
import com.paseape.apipaseape.application.repository.IUsuarioRepository;
import com.paseape.apipaseape.domain.entity.Administrador;
import com.paseape.apipaseape.domain.entity.CategoriaReporte;
import com.paseape.apipaseape.domain.entity.TipoUsuario;
import com.paseape.apipaseape.domain.entity.Usuario;
import com.paseape.apipaseape.domain.entity.UsuarioEstado;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.GestionarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteValidatorTest {

    @Mock
    private IUsuarioRepository usuarioRepository;
    @Mock
    private IAdministradorRepository administradorRepository;
    @Mock
    private ICategoriaReporteRepository categoriaReporteRepository;

    @InjectMocks
    private ReporteValidator validator;

    private Usuario clienteUsuario;
    private Usuario adminUsuario;
    private Administrador admin;
    private CategoriaReporte categoriaConPaseo;

    @BeforeEach
    void setUp() {
        clienteUsuario = Usuario.builder()
                .id(10L).correo("cliente@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_CLIENTE))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
        adminUsuario = Usuario.builder()
                .id(1L).correo("admin@paseape.com")
                .tipoUsuario(new TipoUsuario(Constant.ID_ADMINISTRADOR))
                .usuarioEstado(new UsuarioEstado(Constant.ID_ACTIVO))
                .build();
        admin = Administrador.builder().id(5L).usuario(adminUsuario).build();
        categoriaConPaseo = CategoriaReporte.builder()
                .id(1).descripcion("MALTRATO_O_RIESGO_MASCOTA").requierePaseo(true).estado(1).build();
    }

    @Test
    @DisplayName("validateCrearReporte - Rechaza si categoría requiere paseo y falta solicitudPaseoUuid")
    void testValidateCrearReporte_RequierePaseo() {
        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(categoriaReporteRepository.findById(1)).thenReturn(categoriaConPaseo);

        ResponseDto<?> err = validator.validateCrearReporte(
                "cliente@paseape.com",
                RegistrarReporteReqDto.builder()
                        .categoriaReporteId(1)
                        .titulo("Problema en paseo")
                        .descripcion("El paseador llegó muy tarde al recojo.")
                        .build(),
                null
        );

        assertNotNull(err);
        assertEquals(StatusCodes.Code400, err.getStatusCode());
    }

    @Test
    @DisplayName("validateCrearReporte - Rechaza más de 5 archivos de evidencia")
    void testValidateCrearReporte_ExcedeEvidencias() {
        when(usuarioRepository.findByCorreo("cliente@paseape.com")).thenReturn(clienteUsuario);
        when(categoriaReporteRepository.findById(1)).thenReturn(categoriaConPaseo);
        MockMultipartFile f = new MockMultipartFile("evidencias", "f.jpg", "image/jpeg", "123".getBytes());
        List<MultipartFile> seis = List.of(f, f, f, f, f, f);

        ResponseDto<?> err = validator.validateCrearReporte(
                "cliente@paseape.com",
                RegistrarReporteReqDto.builder()
                        .solicitudPaseoUuid(UUID.randomUUID().toString())
                        .categoriaReporteId(1)
                        .titulo("Problema en paseo")
                        .descripcion("El paseador llegó muy tarde al recojo.")
                        .build(),
                seis
        );

        assertNotNull(err);
        assertEquals(StatusCodes.Code400, err.getStatusCode());
    }

    @Test
    @DisplayName("validateGestionarReporte - Exige resolucionResumen cuando estado es RESUELTO")
    void testValidateGestionarReporte_ExigeResolucion() {
        when(usuarioRepository.findByCorreo("admin@paseape.com")).thenReturn(adminUsuario);
        when(administradorRepository.findByUsuarioId(1L)).thenReturn(admin);

        ResponseDto<?> err = validator.validateGestionarReporte(
                "admin@paseape.com",
                UUID.randomUUID().toString(),
                GestionarReporteReqDto.builder()
                        .estadoNuevoId(Constant.ID_ESTADO_REPORTE_RESUELTO)
                        .comentarioInterno("Revisado correctamente.")
                        .build()
        );

        assertNotNull(err);
        assertEquals(StatusCodes.Code400, err.getStatusCode());
    }
}

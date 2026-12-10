package com.paseape.apipaseape.application.service;

import com.paseape.apipaseape.application.repository.IApplicationParameterRepository;
import com.paseape.apipaseape.domain.entity.ApplicationParameter;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.dto.response.CodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ValidarCodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCodigoServiceTest {

    @Mock
    private IApplicationParameterRepository applicationParameterRepository;

    private AdminCodigoService service;
    private ApplicationParameter adminCodeParam;

    @BeforeEach
    void setUp() {
        service = new AdminCodigoService(applicationParameterRepository);
        adminCodeParam = ApplicationParameter.builder()
                .id(1)
                .uuid(UUID.randomUUID().toString())
                .name(Constant.APP_PARAM_ADMIN_CODE)
                .description("admin123456")
                .estado(Constant.ESTADO_LOGICO_ACTIVO)
                .actualizadoPor("admin@paseape.com")
                .actualizadoEl(LocalDateTime.of(2026, 12, 5, 0, 0, 0))
                .build();
    }

    @Test
    @DisplayName("validarCodigoAdmin - Valida código correcto y rechaza código incorrecto")
    void testValidarCodigoAdmin() throws BadRequestException {
        when(applicationParameterRepository.findByName(Constant.APP_PARAM_ADMIN_CODE)).thenReturn(adminCodeParam);

        ValidarCodigoAdminResDto res = service.validarCodigoAdmin("  admin123456  ");
        assertTrue(res.getValido());

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.validarCodigoAdmin("incorrecto"));
        assertEquals(MessageCodes.ResponseCodeBR03, ex.code);
    }

    @Test
    @DisplayName("obtenerCodigoAdmin - Retorna código actual y fecha en hora Lima")
    void testObtenerCodigoAdmin() throws BadRequestException {
        when(applicationParameterRepository.findByName(Constant.APP_PARAM_ADMIN_CODE)).thenReturn(adminCodeParam);

        CodigoAdminResDto res = service.obtenerCodigoAdmin();

        assertEquals(Constant.APP_PARAM_ADMIN_CODE, res.getName());
        assertEquals("admin123456", res.getCodigo());
        assertEquals(LocalDateTime.of(2026, 12, 4, 19, 0, 0), res.getActualizadoEl());
    }

    @Test
    @DisplayName("actualizarCodigoAdmin - Actualiza description y guarda parámetro")
    void testActualizarCodigoAdmin() throws BadRequestException {
        when(applicationParameterRepository.findByName(Constant.APP_PARAM_ADMIN_CODE)).thenReturn(adminCodeParam);
        when(applicationParameterRepository.save(any(ApplicationParameter.class))).thenAnswer(inv -> inv.getArgument(0));

        CodigoAdminResDto res = service.actualizarCodigoAdmin("  nuevoAdmin2026  ");

        assertEquals("nuevoAdmin2026", res.getCodigo());
        verify(applicationParameterRepository).save(adminCodeParam);
    }
}

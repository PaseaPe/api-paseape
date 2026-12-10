package com.paseape.apipaseape.infrastructure.controller;

import com.paseape.apipaseape.application.service.SancionService;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.response.EstadoSancionesCuentaResDto;
import com.paseape.apipaseape.infrastructure.dto.response.HeaderDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.security.JwtTokenProvider;
import com.paseape.apipaseape.infrastructure.shared.RequestService;
import com.paseape.apipaseape.infrastructure.validator.SancionValidator;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Calendar;
import java.util.Date;

@RestController
@RequestMapping(path = "mi-cuenta", produces = "application/json")
@RequiredArgsConstructor
public class MiCuentaSancionController {

    private final SancionService sancionService;
    private final SancionValidator sancionValidator;
    private final RequestService requestService;
    private final JwtTokenProvider jwtTokenProvider;

    private final Logger logger = LoggerFactory.getLogger(MiCuentaSancionController.class);

    @Operation(summary = "Consultar puntos vigentes, penalidades activas y estado de sanciones del usuario autenticado")
    @GetMapping("estado-sanciones")
    public ResponseEntity<ResponseDto<EstadoSancionesCuentaResDto>> obtenerMiEstadoSanciones(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        var response = new ResponseDto<EstadoSancionesCuentaResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String userEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(userEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    userEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = sancionValidator.validateObtenerMiEstadoSanciones(userEmail);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            EstadoSancionesCuentaResDto data = sancionService.obtenerMiEstadoSanciones(userEmail);

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_ESTADO_SANCIONES_OBTENIDO_EXITO);
            response.setHeader(headerDto);
            response.setResponse(data);
            return ResponseEntity.status(response.getStatusCode()).body(response);

        } catch (BadRequestException brex) {
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(brex.statusCode != null ? brex.statusCode : StatusCodes.Code400);
            response.setCode(brex.code != null ? brex.code : MessageCodes.ResponseCodeBR01);
            response.setMessage(brex.getMessage());
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(response.getStatusCode()).body(response);

        } catch (Exception ex) {
            logger.error("Error no controlado en obtenerMiEstadoSanciones | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al consultar el estado de sanciones");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }
}

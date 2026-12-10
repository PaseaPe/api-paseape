package com.paseape.apipaseape.infrastructure.controller;

import com.paseape.apipaseape.application.service.AdminCodigoService;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.CodigoAdminReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.CodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.dto.response.HeaderDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.dto.response.ValidarCodigoAdminResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.security.JwtTokenProvider;
import com.paseape.apipaseape.infrastructure.shared.RequestService;
import com.paseape.apipaseape.infrastructure.validator.AdminCodigoValidator;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Calendar;
import java.util.Date;

@RestController
@RequestMapping(path = "admin/codigo", produces = "application/json")
@RequiredArgsConstructor
public class AdminCodigoController {

    private final AdminCodigoService adminCodigoService;
    private final AdminCodigoValidator adminCodigoValidator;
    private final RequestService requestService;
    private final JwtTokenProvider jwtTokenProvider;

    private final Logger logger = LoggerFactory.getLogger(AdminCodigoController.class);

    @Operation(summary = "Validar el código general de administrador antes de mostrar el formulario de registro")
    @PostMapping("validar")
    public ResponseEntity<ResponseDto<ValidarCodigoAdminResDto>> validarCodigoAdmin(
            @RequestBody CodigoAdminReqDto reqDto
    ) {
        var response = new ResponseDto<ValidarCodigoAdminResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            ResponseDto<?> validationError = adminCodigoValidator.validateValidarCodigo(reqDto);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            ValidarCodigoAdminResDto data = adminCodigoService.validarCodigoAdmin(reqDto.getCodigo());

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_CODIGO_ADMIN_VALIDO);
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
            logger.error("Error no controlado en validarCodigoAdmin | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al validar el código de administrador");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }

    @Operation(summary = "Consultar el código general actual de administrador")
    @GetMapping
    public ResponseEntity<ResponseDto<CodigoAdminResDto>> obtenerCodigoAdmin(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        var response = new ResponseDto<CodigoAdminResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String adminEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(adminEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    adminEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = adminCodigoValidator.validateObtenerCodigo(adminEmail);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            CodigoAdminResDto data = adminCodigoService.obtenerCodigoAdmin();

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_CODIGO_ADMIN_OBTENIDO);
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
            logger.error("Error no controlado en obtenerCodigoAdmin | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al consultar el código de administrador");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }

    @Operation(summary = "Actualizar el código general de administrador")
    @PatchMapping
    public ResponseEntity<ResponseDto<CodigoAdminResDto>> actualizarCodigoAdmin(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody CodigoAdminReqDto reqDto
    ) {
        var response = new ResponseDto<CodigoAdminResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String adminEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(adminEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    adminEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = adminCodigoValidator.validateActualizarCodigo(adminEmail, reqDto);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            CodigoAdminResDto data = adminCodigoService.actualizarCodigoAdmin(reqDto.getCodigo());

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_CODIGO_ADMIN_ACTUALIZADO);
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
            logger.error("Error no controlado en actualizarCodigoAdmin | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al actualizar el código de administrador");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }
}

package com.paseape.apipaseape.infrastructure.controller;

import com.paseape.apipaseape.application.service.ReporteService;
import com.paseape.apipaseape.infrastructure.constant.Constant;
import com.paseape.apipaseape.infrastructure.constant.MessageCodes;
import com.paseape.apipaseape.infrastructure.constant.StatusCodes;
import com.paseape.apipaseape.infrastructure.dto.request.RegistrarReporteReqDto;
import com.paseape.apipaseape.infrastructure.dto.response.HeaderDto;
import com.paseape.apipaseape.infrastructure.dto.response.PageResponseDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteDetalleResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ReporteResumenResDto;
import com.paseape.apipaseape.infrastructure.dto.response.ResponseDto;
import com.paseape.apipaseape.infrastructure.dto.response.SolicitudReportableResDto;
import com.paseape.apipaseape.infrastructure.exception.BadRequestException;
import com.paseape.apipaseape.infrastructure.security.JwtTokenProvider;
import com.paseape.apipaseape.infrastructure.shared.RequestService;
import com.paseape.apipaseape.infrastructure.validator.ReporteValidator;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.security.Principal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(path = "reportes", produces = "application/json")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;
    private final ReporteValidator reporteValidator;
    private final RequestService requestService;
    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    private final Logger logger = LoggerFactory.getLogger(ReporteController.class);

    @Operation(summary = "Listar mis reportes generados (paginado)")
    @GetMapping
    public ResponseEntity<ResponseDto<PageResponseDto<ReporteResumenResDto>>> listarMisReportes(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(value = "estado_id", required = false) Integer estadoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        var response = new ResponseDto<PageResponseDto<ReporteResumenResDto>>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String userEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(userEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    userEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = reporteValidator.validateListarMisReportes(userEmail, estadoId, page, size);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            PageResponseDto<ReporteResumenResDto> data = reporteService.listarMisReportes(userEmail, estadoId, page, size);

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_REPORTES_OBTENIDOS_EXITO);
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
            logger.error("Error no controlado en listarMisReportes | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al consultar tus reportes");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }

    @Operation(summary = "Consultar detalle de un reporte propio con evidencias y seguimientos visibles")
    @GetMapping("{uuid}")
    public ResponseEntity<ResponseDto<ReporteDetalleResDto>> obtenerMiDetalleReporte(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String uuid
    ) {
        var response = new ResponseDto<ReporteDetalleResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String userEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(userEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    userEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = reporteValidator.validateObtenerMiDetalleReporte(userEmail, uuid);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            ReporteDetalleResDto data = reporteService.obtenerMiDetalleReporte(userEmail, uuid);

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_REPORTE_DETALLE_OBTENIDO_EXITO);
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
            logger.error("Error no controlado en obtenerMiDetalleReporte | uuid: {} | Causa: {}", uuid, ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al consultar el detalle de tu reporte");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }

    @Operation(summary = "Listar paseos reportables del usuario autenticado (ACEPTADA, CANCELADA, EN_CURSO, FINALIZADA)")
    @GetMapping("solicitudes-disponibles")
    public ResponseEntity<ResponseDto<List<SolicitudReportableResDto>>> listarSolicitudesReportables(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        var response = new ResponseDto<List<SolicitudReportableResDto>>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            String userEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(userEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    userEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = reporteValidator.validateListarSolicitudesReportables(userEmail);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            List<SolicitudReportableResDto> data = reporteService.listarSolicitudesReportables(userEmail);

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code200);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage("Solicitudes reportables obtenidas exitosamente");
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
            logger.error("Error no controlado en listarSolicitudesReportables | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al consultar las solicitudes reportables");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }

    @Operation(summary = "Registrar reporte de incidencia con evidencias opcionales (HU35/HU36)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDto<ReporteDetalleResDto>> crearReporte(
            Principal principal,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestPart(value = "data", required = false) String dataJson,
            @RequestPart(value = "evidencias", required = false) List<MultipartFile> evidencias
    ) {
        var response = new ResponseDto<ReporteDetalleResDto>();
        Date startDatetime = Calendar.getInstance().getTime();
        try {
            if (!StringUtils.hasText(dataJson)) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR01, "La parte 'data' (JSON del reporte) es obligatoria.");
            }
            RegistrarReporteReqDto reqDto;
            try {
                reqDto = objectMapper.readValue(dataJson, RegistrarReporteReqDto.class);
            } catch (Exception parseEx) {
                throw new BadRequestException(MessageCodes.ResponseCodeBR01, "El JSON enviado en la parte 'data' no tiene un formato válido.");
            }

            String userEmail = principal != null ? principal.getName() : null;
            if (!StringUtils.hasText(userEmail) && StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7).trim();
                if (jwtTokenProvider.validateToken(token)) {
                    userEmail = jwtTokenProvider.getEmailFromToken(token);
                }
            }

            ResponseDto<?> validationError = reporteValidator.validateCrearReporte(userEmail, reqDto, evidencias);
            if (validationError != null) {
                Date endDatetime = Calendar.getInstance().getTime();
                response.setStatusCode(validationError.getStatusCode());
                response.setCode(validationError.getCode());
                response.setMessage(validationError.getMessage());
                response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
                return ResponseEntity.status(response.getStatusCode()).body(response);
            }

            ReporteDetalleResDto data = reporteService.crearReporte(userEmail, reqDto, evidencias);

            Date endDatetime = Calendar.getInstance().getTime();
            HeaderDto headerDto = requestService.getResponseHeader(startDatetime, endDatetime);

            response.setStatusCode(StatusCodes.Code201);
            response.setCode(MessageCodes.ResponseCodeS00);
            response.setMessage(Constant.MSJ_REPORTE_REGISTRADO_EXITO);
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
            logger.error("Error no controlado en crearReporte | Causa: {}", ex.getMessage(), ex);
            Date endDatetime = Calendar.getInstance().getTime();
            response.setStatusCode(StatusCodes.Code500);
            response.setCode(MessageCodes.ResponseCodeE99);
            response.setMessage("Ocurrió un error interno al registrar el reporte");
            response.setHeader(requestService.getResponseHeader(startDatetime, endDatetime));
            return ResponseEntity.status(StatusCodes.Code500).body(response);
        }
    }
}

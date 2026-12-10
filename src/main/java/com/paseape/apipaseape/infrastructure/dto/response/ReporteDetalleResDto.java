package com.paseape.apipaseape.infrastructure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ReporteDetalleResDto {

    private String uuid;
    private String codigoReporte;
    private String titulo;
    private String descripcion;
    private Integer categoriaId;
    private String categoriaDescripcion;
    private Integer prioridadSugerida;
    private Integer estadoId;
    private String estadoDescripcion;
    private String resolucionResumen;
    private LocalDateTime fechaResolucion;
    private String solicitudPaseoUuid;
    private String codigoReserva;
    private String reportanteUuid;
    private String reportanteNombre;
    private String reportanteCorreo;
    private String reportadoUuid;
    private String reportadoNombre;
    private String reportadoCorreo;
    private String administradorAsignadoNombre;
    private LocalDateTime creadoEl;
    private List<DocumentUrlResDto> evidencias;
    private List<ReporteSeguimientoResDto> seguimientos;
}

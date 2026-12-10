package com.paseape.apipaseape.infrastructure.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ReporteResumenResDto {

    private String uuid;
    private String codigoReporte;
    private String titulo;
    private Integer categoriaId;
    private String categoriaDescripcion;
    private Integer prioridadSugerida;
    private Integer estadoId;
    private String estadoDescripcion;
    private String reportanteNombre;
    private String reportadoNombre;
    private String codigoReserva;
    private LocalDateTime creadoEl;
}

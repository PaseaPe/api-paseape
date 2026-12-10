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
public class SolicitudReportableResDto {

    private String uuid;
    private String codigoReserva;
    private LocalDateTime fecha;
    private Integer estadoId;
    private String estadoDescripcion;
    private String contraparteUuid;
    private String contraparteNombre;
    private String etiquetaCombo;
}

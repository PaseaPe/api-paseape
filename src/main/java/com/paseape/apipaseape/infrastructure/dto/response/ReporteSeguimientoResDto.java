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
public class ReporteSeguimientoResDto {

    private String uuid;
    private String administradorNombre;
    private String estadoAnterior;
    private String estadoNuevo;
    private String comentarioInterno;
    private Boolean visibleUsuario;
    private LocalDateTime creadoEl;
}

package com.paseape.apipaseape.infrastructure.dto.response.parameter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CategoriaReporteItemResDto {

    private Integer id;
    private String uuid;
    private String descripcion;
    private String detalle;
    private Boolean requierePaseo;
    private Integer prioridadSugerida;
}

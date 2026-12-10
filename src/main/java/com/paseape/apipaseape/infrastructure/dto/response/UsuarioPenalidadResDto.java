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
public class UsuarioPenalidadResDto {

    private String uuid;
    private String codigoPenalidad;
    private String descripcionPenalidad;
    private String gravedad;
    private Integer puntosAplicados;
    private LocalDateTime fechaExpiracionPuntos;
    private String origenDeteccion;
    private String detalleEvidencia;
    private String solicitudPaseoUuid;
    private String codigoReserva;
    private LocalDateTime creadoEl;
}

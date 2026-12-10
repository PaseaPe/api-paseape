package com.paseape.apipaseape.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoPenalidad {

    private Integer id;
    private String uuid;
    private String codigo;
    private String descripcion;
    private String rolAplicable;
    private String gravedad;
    private Integer puntos;
    private Integer diasVigenciaPuntos;
    private Boolean disparaSancionInmediata;
    private Integer horasSuspensionInmediata;
    private Integer estado;
    private LocalDateTime creadoEl;
    private LocalDateTime actualizadoEl;
    private String creadoPor;
    private String actualizadoPor;
}

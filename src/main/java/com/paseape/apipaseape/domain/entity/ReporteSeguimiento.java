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
public class ReporteSeguimiento {

    private Long id;
    private String uuid;
    private ReporteIncidencia reporteIncidencia;
    private Administrador administrador;
    private EstadoReporte estadoAnterior;
    private EstadoReporte estadoNuevo;
    private String comentarioInterno;
    private Boolean visibleUsuario;
    private Integer estado;
    private LocalDateTime creadoEl;
    private LocalDateTime actualizadoEl;
    private String creadoPor;
    private String actualizadoPor;
}

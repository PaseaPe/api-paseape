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
public class UsuarioSancion {

    private Long id;
    private String uuid;
    private Usuario usuario;
    private String tipoSancion;
    private String origenSancion;
    private String motivo;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Boolean activa;
    private Long reporteIncidenciaId;
    private Administrador administrador;
    private LocalDateTime levantadaEl;
    private Administrador levantadaPorAdmin;
    private String motivoLevantamiento;
    private Integer estado;
    private LocalDateTime creadoEl;
    private LocalDateTime actualizadoEl;
    private String creadoPor;
    private String actualizadoPor;
}

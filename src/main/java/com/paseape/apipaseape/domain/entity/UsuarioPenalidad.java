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
public class UsuarioPenalidad {

    private Long id;
    private String uuid;
    private Usuario usuario;
    private TipoPenalidad tipoPenalidad;
    private SolicitudPaseo solicitudPaseo;
    private UsuarioSancion usuarioSancion;
    private Integer puntosAplicados;
    private LocalDateTime fechaExpiracionPuntos;
    private String origenDeteccion;
    private String detalleEvidencia;
    private Boolean anulada;
    private LocalDateTime anuladaEl;
    private Administrador anuladaPorAdmin;
    private String motivoAnulacion;
    private Integer estado;
    private LocalDateTime creadoEl;
    private LocalDateTime actualizadoEl;
    private String creadoPor;
    private String actualizadoPor;
}

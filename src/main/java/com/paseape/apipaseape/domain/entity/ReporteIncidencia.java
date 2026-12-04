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
public class ReporteIncidencia {

    private Long id;
    private String uuid;
    private String codigoReporte;
    private SolicitudPaseo solicitudPaseo;
    private Usuario usuarioReportante;
    private Usuario usuarioReportado;
    private CategoriaReporte categoriaReporte;
    private EstadoReporte estadoReporte;
    private Administrador administradorAsignado;
    private String titulo;
    private String descripcion;
    private String resolucionResumen;
    private LocalDateTime fechaResolucion;
    private FolderDigitalDocument folderDigitalDocument;
    private Integer estado;
    private LocalDateTime creadoEl;
    private LocalDateTime actualizadoEl;
    private String creadoPor;
    private String actualizadoPor;
}

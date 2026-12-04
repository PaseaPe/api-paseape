package com.paseape.apipaseape.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Table(name = "reporte_incidencia")
@SQLRestriction("estado = 1")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteIncidenciaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @Column(name = "codigo_reporte", nullable = false, length = 30, unique = true)
    private String codigoReporte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_paseo_id")
    private SolicitudPaseoEntity solicitudPaseo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_reportante_id", nullable = false)
    private UsuarioEntity usuarioReportante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_reportado_id")
    private UsuarioEntity usuarioReportado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_reporte_id", nullable = false)
    private CategoriaReporteEntity categoriaReporte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_reporte_id", nullable = false)
    private EstadoReporteEntity estadoReporte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrador_asignado_id")
    private AdministradorEntity administradorAsignado;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "resolucion_resumen", columnDefinition = "TEXT")
    private String resolucionResumen;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_digital_document_id")
    private FolderDigitalDocumentEntity folderDigitalDocument;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

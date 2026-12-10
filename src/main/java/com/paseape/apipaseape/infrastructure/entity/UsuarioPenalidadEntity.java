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
@Table(name = "usuario_penalidad")
@SQLRestriction("estado = 1")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioPenalidadEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_penalidad_id", nullable = false)
    private TipoPenalidadEntity tipoPenalidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_paseo_id")
    private SolicitudPaseoEntity solicitudPaseo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_sancion_id")
    private UsuarioSancionEntity usuarioSancion;

    @Column(name = "puntos_aplicados", nullable = false)
    private Integer puntosAplicados;

    @Column(name = "fecha_expiracion_puntos", nullable = false)
    private LocalDateTime fechaExpiracionPuntos;

    @Column(name = "origen_deteccion", nullable = false, length = 30)
    private String origenDeteccion;

    @Column(name = "detalle_evidencia", columnDefinition = "TEXT")
    private String detalleEvidencia;

    @Column(name = "anulada", nullable = false)
    private Boolean anulada;

    @Column(name = "anulada_el")
    private LocalDateTime anuladaEl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anulada_por_admin_id")
    private AdministradorEntity anuladaPorAdmin;

    @Column(name = "motivo_anulacion", length = 255)
    private String motivoAnulacion;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

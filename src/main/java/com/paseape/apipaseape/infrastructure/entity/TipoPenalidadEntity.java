package com.paseape.apipaseape.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tipo_penalidad")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoPenalidadEntity extends Auditable {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @Column(name = "codigo", nullable = false, length = 50, unique = true)
    private String codigo;

    @Column(name = "descripcion", nullable = false, length = 150)
    private String descripcion;

    @Column(name = "rol_aplicable", nullable = false, length = 20)
    private String rolAplicable;

    @Column(name = "gravedad", nullable = false, length = 20)
    private String gravedad;

    @Column(name = "puntos", nullable = false)
    private Integer puntos;

    @Column(name = "dias_vigencia_puntos", nullable = false)
    private Integer diasVigenciaPuntos;

    @Column(name = "dispara_sancion_inmediata", nullable = false)
    private Boolean disparaSancionInmediata;

    @Column(name = "horas_suspension_inmediata")
    private Integer horasSuspensionInmediata;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

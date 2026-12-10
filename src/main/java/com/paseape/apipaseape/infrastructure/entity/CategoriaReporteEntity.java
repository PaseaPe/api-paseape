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
@Table(name = "categoria_reporte")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaReporteEntity extends Auditable {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @Column(name = "descripcion", nullable = false, length = 60, unique = true)
    private String descripcion;

    @Column(name = "detalle", length = 255)
    private String detalle;

    @Column(name = "requiere_paseo", nullable = false)
    private Boolean requierePaseo;

    @Column(name = "prioridad_sugerida", nullable = false)
    private Integer prioridadSugerida;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

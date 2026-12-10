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
@Table(name = "tipo_motivo_cancelacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoMotivoCancelacionEntity extends Auditable {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @Column(name = "descripcion", nullable = false, length = 120)
    private String descripcion;

    @Column(name = "rol_aplicable", nullable = false, length = 20)
    private String rolAplicable;

    @Column(name = "tipo_penalidad_id")
    private Integer tipoPenalidadId;

    @Column(name = "requiere_comentario", nullable = false)
    private Boolean requiereComentario;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

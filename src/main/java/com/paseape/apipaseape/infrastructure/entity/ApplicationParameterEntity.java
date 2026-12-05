package com.paseape.apipaseape.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "application_parameter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationParameterEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "uuid", nullable = false, length = 36, unique = true)
    private String uuid;

    @Column(name = "name", length = 50, unique = true)
    private String name;

    @Column(name = "description", length = 100)
    private String description;

    @Column(name = "min_value", precision = 16, scale = 4)
    private BigDecimal minValue;

    @Column(name = "default_value", precision = 16, scale = 4)
    private BigDecimal defaultValue;

    @Column(name = "max_value", precision = 16, scale = 4)
    private BigDecimal maxValue;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}

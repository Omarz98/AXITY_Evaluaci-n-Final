package com.axity.proyectofinal.entity;

import com.axity.proyectofinal.enums.EstadoVehiculo;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "vehiculos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 80)
    private String marca;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Column(nullable = false)
    private Integer anio;

    @Column(nullable = false, unique = true, length = 20)
    private String placa;

    @Column(
            name = "tarifa_diaria",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal tarifaDiaria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoVehiculo estado =
            EstadoVehiculo.DISPONIBLE;

    @Column(
            name = "fecha_creacion",
            nullable = false,
            updatable = false
    )
    private OffsetDateTime fechaCreacion;

    public boolean estaDisponible() {
        return estado == EstadoVehiculo.DISPONIBLE;
    }

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }

    @Builder.Default
    @Column(
            name = "condicion_actual",
            nullable = false,
            length = 500
    )
    private String condicionActual = "Pendiente de inspección";
}

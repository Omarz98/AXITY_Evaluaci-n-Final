package com.axity.proyectofinal.entity;

import com.axity.proyectofinal.enums.EstadoVehiculo;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "devoluciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Devolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "renta_id",
            nullable = false,
            unique = true
    )
    private Renta renta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion;

    @Column(name = "presenta_fallas", nullable = false)
    private Boolean presentaFallas;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "estado_vehiculo",
            nullable = false,
            length = 20
    )
    private EstadoVehiculo estadoVehiculo;

    @Column(length = 500)
    private String observaciones;

    @Column(
            name = "fecha_creacion",
            nullable = false,
            updatable = false
    )
    private OffsetDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }

    @Builder.Default
    @Column(
            name = "condicion_recepcion",
            nullable = false,
            length = 500
    )
    private String condicionRecepcion = "Sin registro histórico";
}

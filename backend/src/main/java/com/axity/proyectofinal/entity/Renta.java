package com.axity.proyectofinal.entity;

import com.axity.proyectofinal.enums.EstadoRenta;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "rentas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Renta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(
            name = "tarifa_diaria",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal tarifaDiaria;

    @Column(
            name = "importe_total",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal importeTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoRenta estado = EstadoRenta.ACTIVA;

    @Column(
            name = "fecha_creacion",
            nullable = false,
            updatable = false
    )
    private OffsetDateTime fechaCreacion;

    public boolean estaActiva() {
        return estado == EstadoRenta.ACTIVA;
    }

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }

    @Builder.Default
    @Column(
            name = "condicion_entrega",
            nullable = false,
            length = 500
    )
    private String condicionEntrega = "Sin registro histórico";
}
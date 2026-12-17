package com.axity.proyectofinal.entity;

import com.axity.proyectofinal.enums.Rol;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "empleados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "numero_empleado",
            nullable = false,
            unique = true,
            length = 30
    )
    private String numeroEmpleado;

    @Column(
            name = "nombre_completo",
            nullable = false,
            length = 150
    )
    private String nombreCompleto;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false, length = 25)
    private String telefono;

    @Column(
            name = "password_hash",
            nullable = false,
            length = 255
    )
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Rol rol = Rol.EMPLOYEE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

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
}

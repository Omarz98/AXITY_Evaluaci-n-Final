package com.axity.proyectofinal.config;

import com.axity.proyectofinal.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class DatabaseCheckConfig {

    private static final Logger log =
            LoggerFactory.getLogger(DatabaseCheckConfig.class);

    @Bean
    public CommandLineRunner verificarBaseDatos(
            EmpleadoRepository empleadoRepository,
            ClienteRepository clienteRepository,
            CategoriaRepository categoriaRepository,
            VehiculoRepository vehiculoRepository,
            RentaRepository rentaRepository,
            DevolucionRepository devolucionRepository
    ) {

        return args -> {

            log.info("================================");
            log.info("       BASE DE DATOS");
            log.info("================================");

            log.info("Empleados: {}",
                    empleadoRepository.count());

            log.info("Clientes: {}",
                    clienteRepository.count());

            log.info("Categorias: {}",
                    categoriaRepository.count());

            log.info("Vehiculos: {}",
                    vehiculoRepository.count());

            log.info("Rentas: {}",
                    rentaRepository.count());

            log.info("Devoluciones: {}",
                    devolucionRepository.count());

            log.info("Conexion validada correctamente");
            log.info("================================");
        };
    }
}

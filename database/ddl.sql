BEGIN;
CREATE TABLE empleados (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero_empleado VARCHAR(30) NOT NULL UNIQUE,
    nombre_completo VARCHAR(150) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE' CHECK (rol = 'EMPLOYEE'),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE clientes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    direccion VARCHAR(300) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE categorias (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(250),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE vehiculos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    categoria_id BIGINT NOT NULL REFERENCES categorias(id),
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    anio INTEGER NOT NULL CHECK (anio >= 1900),
    placa VARCHAR(20) NOT NULL UNIQUE CHECK (placa = upper(trim(placa)) AND placa <> ''),
    tarifa_diaria NUMERIC(12,2) NOT NULL CHECK (tarifa_diaria > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE' CHECK (estado IN ('DISPONIBLE','RENTADO','MANTENIMIENTO')),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE rentas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id),
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    tarifa_diaria NUMERIC(12,2) NOT NULL CHECK (tarifa_diaria > 0),
    importe_total NUMERIC(12,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA' CHECK (estado IN ('ACTIVA','FINALIZADA')),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_renta_fechas CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_renta_importe CHECK (importe_total = (fecha_fin - fecha_inicio) * tarifa_diaria)
);
CREATE TABLE devoluciones (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    renta_id BIGINT NOT NULL UNIQUE REFERENCES rentas(id),
    empleado_id BIGINT NOT NULL REFERENCES empleados(id),
    fecha_devolucion DATE NOT NULL,
    presenta_fallas BOOLEAN NOT NULL,
    estado_vehiculo VARCHAR(20) NOT NULL,
    observaciones VARCHAR(500),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_devolucion_estado CHECK ((presenta_fallas AND estado_vehiculo = 'MANTENIMIENTO') OR (NOT presenta_fallas AND estado_vehiculo = 'DISPONIBLE'))
);
CREATE UNIQUE INDEX ux_rentas_vehiculo_activo ON rentas(vehiculo_id) WHERE estado = 'ACTIVA';
CREATE INDEX ix_vehiculos_categoria ON vehiculos(categoria_id);
CREATE INDEX ix_vehiculos_estado ON vehiculos(estado);
CREATE INDEX ix_rentas_cliente ON rentas(cliente_id);
CREATE INDEX ix_rentas_empleado ON rentas(empleado_id);
CREATE INDEX ix_rentas_fecha ON rentas(fecha_inicio);
CREATE INDEX ix_devoluciones_empleado ON devoluciones(empleado_id);
COMMIT;

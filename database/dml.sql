BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- Usuario ficticio local: EMP001
INSERT INTO empleados (numero_empleado,nombre_completo,fecha_nacimiento,telefono,password_hash)
VALUES ('EMP001','Empleado de prueba','1998-12-01','5510203040',crypt('Demo123*',gen_salt('bf',12)))
ON CONFLICT (numero_empleado) DO NOTHING;
INSERT INTO categorias (nombre,descripcion) VALUES
('Económico','Vehículos compactos'),('Sedán','Vehículos familiares'),('SUV','Vehículos utilitarios deportivos')
ON CONFLICT (nombre) DO NOTHING;
INSERT INTO clientes (nombre_completo,direccion,fecha_nacimiento,telefono)
SELECT v.* FROM (VALUES ('Maria Elena','Huehuetoca Edomex',DATE '2000-08-19','5500000002'),('Carlos Pérez','Dirección ficticia',DATE '1990-08-20','5500000003')) AS v(nombre,direccion,nacimiento,telefono)
WHERE NOT EXISTS (SELECT 1 FROM clientes c WHERE c.telefono=v.telefono);
INSERT INTO vehiculos (categoria_id,marca,modelo,anio,placa,tarifa_diaria,estado)
SELECT c.id,v.marca,v.modelo,v.anio,v.placa,v.tarifa,v.estado FROM (VALUES
('Sedán','Nissan','Versa',2025,'DEMO-001',650.00,'DISPONIBLE'),
('Económico','Kia','Rio',2024,'DEMO-002',450.00,'DISPONIBLE'),
('SUV','Mazda','CX-5',2025,'DEMO-003',950.00,'MANTENIMIENTO')) AS v(categoria,marca,modelo,anio,placa,tarifa,estado)
JOIN categorias c ON c.nombre=v.categoria
ON CONFLICT (placa) DO NOTHING;
COMMIT;

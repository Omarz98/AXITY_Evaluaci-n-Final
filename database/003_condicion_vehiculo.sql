BEGIN;

ALTER TABLE vehiculos
ADD COLUMN IF NOT EXISTS condicion_actual VARCHAR(500)
NOT NULL DEFAULT 'Pendiente de inspección';

ALTER TABLE rentas
ADD COLUMN IF NOT EXISTS condicion_entrega VARCHAR(500)
NOT NULL DEFAULT 'Sin registro histórico';

ALTER TABLE devoluciones
ADD COLUMN IF NOT EXISTS condicion_recepcion VARCHAR(500)
NOT NULL DEFAULT 'Sin registro histórico';

COMMIT;
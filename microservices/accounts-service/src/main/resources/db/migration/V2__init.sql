-- Cambiar PK y FKs a BIGINT en cuentas/movimientos

-- 1) CUENTA.id → BIGINT
ALTER TABLE cuenta
  ALTER COLUMN id TYPE BIGINT;

-- 2) MOVIMIENTO.id → BIGINT
ALTER TABLE movimiento
  ALTER COLUMN id TYPE BIGINT;

-- 3) MOVIMIENTO.cuenta_id → BIGINT (recrear FK)
ALTER TABLE movimiento DROP CONSTRAINT IF EXISTS movimiento_cuenta_id_fkey;

ALTER TABLE movimiento
  ALTER COLUMN cuenta_id TYPE BIGINT;

ALTER TABLE movimiento
  ADD CONSTRAINT movimiento_cuenta_id_fkey
  FOREIGN KEY (cuenta_id) REFERENCES cuenta(id) ON DELETE CASCADE;

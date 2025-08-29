-- Cambiar PK y FKs a BIGINT

-- 1) PERSONA.id → BIGINT
ALTER TABLE persona
  ALTER COLUMN id TYPE BIGINT;

-- 2) CLIENTE.id → BIGINT
ALTER TABLE cliente
  ALTER COLUMN id TYPE BIGINT;

-- 3) CLIENTE.persona_id → BIGINT (hay que recrear FK)
ALTER TABLE cliente DROP CONSTRAINT IF EXISTS cliente_persona_id_fkey;

ALTER TABLE cliente
  ALTER COLUMN persona_id TYPE BIGINT;

ALTER TABLE cliente
  ADD CONSTRAINT cliente_persona_id_fkey
  FOREIGN KEY (persona_id) REFERENCES persona(id) ON DELETE CASCADE;

-- V1__init.sql
CREATE TABLE IF NOT EXISTS cuenta (
    id SERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(32) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('AHORRO','AHORROS','CORRIENTE')),
    saldo_inicial NUMERIC(18,2) NOT NULL DEFAULT 0,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    cliente_uuid UUID NOT NULL,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS movimiento (
    id SERIAL PRIMARY KEY,
    cuenta_id INT NOT NULL REFERENCES cuenta(id) ON DELETE CASCADE,
    fecha TIMESTAMP NOT NULL DEFAULT NOW(),
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('DEPOSITO','RETIRO')),
    valor NUMERIC(18,2) NOT NULL,
    saldo NUMERIC(18,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS outbox_event (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMP NULL
);

CREATE INDEX IF NOT EXISTS idx_movimiento_cuenta_fecha ON movimiento(cuenta_id, fecha DESC);
CREATE INDEX IF NOT EXISTS idx_outbox_unprocessed ON outbox_event(processed_at) WHERE processed_at IS NULL;

CREATE OR REPLACE FUNCTION trg_set_updated_at_accounts()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END; $$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_cuenta_updated ON cuenta;
CREATE TRIGGER trg_cuenta_updated BEFORE UPDATE ON cuenta
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at_accounts();

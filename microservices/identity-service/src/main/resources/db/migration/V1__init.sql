-- V1__init.sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS persona (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    genero VARCHAR(20) CHECK (genero IN ('MASCULINO','FEMENINO','OTRO')),
    edad INT CHECK (edad >= 0),
    identificacion VARCHAR(50) UNIQUE NOT NULL,
    direccion VARCHAR(250),
    telefono VARCHAR(40),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS cliente (
    id SERIAL PRIMARY KEY,
    persona_id INT NOT NULL UNIQUE REFERENCES persona(id) ON DELETE CASCADE,
    cliente_uuid UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    contrasena VARCHAR(255) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION trg_set_updated_at_identity()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END; $$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_persona_updated ON persona;
CREATE TRIGGER trg_persona_updated BEFORE UPDATE ON persona
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at_identity();

DROP TRIGGER IF EXISTS trg_cliente_updated ON cliente;
CREATE TRIGGER trg_cliente_updated BEFORE UPDATE ON cliente
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at_identity();

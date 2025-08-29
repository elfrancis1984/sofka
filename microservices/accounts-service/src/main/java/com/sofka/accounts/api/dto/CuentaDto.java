package com.sofka.accounts.api.dto;

import java.util.UUID;
import java.math.BigDecimal;

public class CuentaDto {
    public Long id;
    public String numeroCuenta;
    public String tipoCuenta;
    public BigDecimal saldoInicial;
    public Boolean estado;
    public UUID clienteUuid;
}


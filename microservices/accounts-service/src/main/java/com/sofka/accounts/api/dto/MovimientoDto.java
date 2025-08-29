package com.sofka.accounts.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class MovimientoDto {
    public Long id;
    public String numeroCuenta;
    public String tipoMovimiento; // DEPOSITO | RETIRO
    public BigDecimal valor;
    public BigDecimal saldo;
    public OffsetDateTime fecha;
}

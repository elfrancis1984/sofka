package com.sofka.accounts.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public class CreateCuentaRequest {
    @NotBlank public String numeroCuenta;
    @NotBlank public String tipoCuenta; // AHORRO | AHORROS | CORRIENTE
    @NotNull @DecimalMin("0.00") public BigDecimal saldoInicial;
    @NotNull public Boolean estado;
    @NotNull public UUID clienteUuid;
}
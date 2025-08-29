package com.sofka.accounts.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreateMovimientoRequest {
    @NotBlank public String numeroCuenta;
    @NotBlank public String tipoMovimiento; // DEPOSITO | RETIRO
    @NotNull @DecimalMin("0.01") public BigDecimal valor; // positivo
}

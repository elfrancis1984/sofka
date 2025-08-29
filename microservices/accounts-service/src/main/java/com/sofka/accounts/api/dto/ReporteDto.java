package com.sofka.accounts.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class ReporteDto {
    public String clienteUuid;
    public String desde;
    public String hasta;
    public List<ItemCuenta> cuentas;

    public static class ItemCuenta {
        public String numeroCuenta;
        public String tipoCuenta;
        public BigDecimal saldoInicial;
        public List<ItemMovimiento> movimientos;
        public BigDecimal saldoFinal;
    }

    public static class ItemMovimiento {
        public OffsetDateTime fecha;
        public String tipoMovimiento;
        public BigDecimal valor;
        public BigDecimal saldo;
    }
}

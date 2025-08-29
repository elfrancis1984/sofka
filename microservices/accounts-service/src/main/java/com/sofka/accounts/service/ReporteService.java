package com.sofka.accounts.service;

import com.sofka.accounts.api.dto.ReporteDto;
import com.sofka.accounts.domain.Cuenta;
import com.sofka.accounts.domain.Movimiento;
import com.sofka.accounts.repository.CuentaRepository;
import com.sofka.accounts.repository.MovimientoRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReporteService {
    private final CuentaRepository cuentaRepo;
    private final MovimientoRepository movRepo;

    public ReporteService(CuentaRepository cuentaRepo, MovimientoRepository movRepo) {
        this.cuentaRepo = cuentaRepo; this.movRepo = movRepo;
    }

    public ReporteDto generar(UUID clienteUuid, String desde, String hasta) {
        OffsetDateTime d = OffsetDateTime.parse(desde + "T00:00:00Z");
        OffsetDateTime h = OffsetDateTime.parse(hasta + "T23:59:59Z");
        List<Cuenta> cuentas = cuentaRepo.findAll().stream()
                .filter(c -> c.getClienteUuid().equals(clienteUuid))
                .toList();

        ReporteDto r = new ReporteDto();
        r.clienteUuid = clienteUuid.toString();
        r.desde = desde;
        r.hasta = hasta;
        r.cuentas = new ArrayList<>();

        for (Cuenta c : cuentas) {
            ReporteDto.ItemCuenta ic = new ReporteDto.ItemCuenta();
            ic.numeroCuenta = c.getNumeroCuenta();
            ic.tipoCuenta = c.getTipoCuenta();
            ic.saldoInicial = c.getSaldoInicial();

            List<Movimiento> movs = movRepo.findByCuentaInRange(c, d, h);
            ic.movimientos = movs.stream().map(m -> {
                ReporteDto.ItemMovimiento im = new ReporteDto.ItemMovimiento();
                im.fecha = m.getFecha().withOffsetSameInstant(ZoneOffset.UTC);
                im.tipoMovimiento = m.getTipoMovimiento();
                im.valor = m.getValor();
                im.saldo = m.getSaldo();
                return im;
            }).toList();

            ic.saldoFinal = movs.isEmpty() ? c.getSaldoInicial() : movs.get(movs.size()-1).getSaldo();
            r.cuentas.add(ic);
        }
        return r;
    }
}


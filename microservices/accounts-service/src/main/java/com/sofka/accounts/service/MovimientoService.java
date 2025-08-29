package com.sofka.accounts.service;

import com.sofka.accounts.api.dto.CreateMovimientoRequest;
import com.sofka.accounts.api.dto.MovimientoDto;
import com.sofka.accounts.domain.Cuenta;
import com.sofka.accounts.domain.Movimiento;
import com.sofka.accounts.domain.OutboxEvent;
import com.sofka.accounts.repository.CuentaRepository;
import com.sofka.accounts.repository.MovimientoRepository;
import com.sofka.accounts.repository.OutboxEventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class MovimientoService {
    private final CuentaRepository cuentaRepo;
    private final MovimientoRepository movRepo;
    private final OutboxEventRepository outboxRepo;

    public MovimientoService(CuentaRepository cuentaRepo, MovimientoRepository movRepo, OutboxEventRepository outboxRepo) {
        this.cuentaRepo = cuentaRepo; this.movRepo = movRepo; this.outboxRepo = outboxRepo;
    }

    @Transactional
    public MovimientoDto crearMovimiento(CreateMovimientoRequest req) {
        Cuenta cuenta = cuentaRepo.findByNumeroCuenta(req.numeroCuenta)
                .orElseThrow(() -> new EntityNotFoundException("Cuenta no encontrada"));

        // obtener saldo actual
        List<Movimiento> historial = movRepo.findByCuentaOrderByFechaDescIdDesc(cuenta);
        BigDecimal saldoActual = historial.stream().max(Comparator.comparing(Movimiento::getFecha).thenComparing(Movimiento::getId))
                .map(Movimiento::getSaldo).orElse(cuenta.getSaldoInicial());

        BigDecimal nuevoSaldo;
        if ("DEPOSITO".equalsIgnoreCase(req.tipoMovimiento)) {
            nuevoSaldo = saldoActual.add(req.valor);
        } else if ("RETIRO".equalsIgnoreCase(req.tipoMovimiento)) {
            if (saldoActual.compareTo(req.valor) < 0) {
                throw new SaldoInsuficienteException("Saldo no disponible");
            }
            nuevoSaldo = saldoActual.subtract(req.valor);
        } else {
            throw new IllegalArgumentException("Tipo de movimiento inválido");
        }

        Movimiento m = new Movimiento();
        m.setCuenta(cuenta);
        m.setTipoMovimiento(req.tipoMovimiento.toUpperCase());
        m.setValor(req.valor);
        m.setSaldo(nuevoSaldo);
        movRepo.save(m);

        // outbox
        OutboxEvent evt = new OutboxEvent();
        evt.setAggregateType("movimiento");
        evt.setAggregateId(cuenta.getNumeroCuenta());
        evt.setEventType("MovimientoRegistrado");
        evt.setPayload(Map.of(
                "numeroCuenta", cuenta.getNumeroCuenta(),
                "tipo",         m.getTipoMovimiento(),
                "valor",        m.getValor(),
                "saldo",        m.getSaldo(),
                "fecha",        m.getFecha().toString()
        ));
        outboxRepo.save(evt);

        MovimientoDto dto = new MovimientoDto();
        dto.id = m.getId();
        dto.numeroCuenta = cuenta.getNumeroCuenta();
        dto.tipoMovimiento = m.getTipoMovimiento();
        dto.valor = m.getValor();
        dto.saldo = m.getSaldo();
        dto.fecha = m.getFecha();
        return dto;
    }

    public static class SaldoInsuficienteException extends RuntimeException {
        public SaldoInsuficienteException(String msg) { super(msg); }
    }
}


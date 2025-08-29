package com.sofka.accounts.service;

import com.sofka.accounts.api.dto.CuentaDto;
import com.sofka.accounts.api.dto.CreateCuentaRequest;
import com.sofka.accounts.domain.Cuenta;
import com.sofka.accounts.domain.OutboxEvent;
import com.sofka.accounts.repository.CuentaRepository;
import com.sofka.accounts.repository.OutboxEventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class CuentaService {
    private final CuentaRepository repo;
    private final OutboxEventRepository outboxRepo;

    public CuentaService(CuentaRepository repo, OutboxEventRepository outboxRepo) {
        this.repo = repo; this.outboxRepo = outboxRepo;
    }

    @Transactional
    public CuentaDto create(CreateCuentaRequest req) {
        Cuenta c = new Cuenta();
        c.setNumeroCuenta(req.numeroCuenta);
        c.setTipoCuenta(req.tipoCuenta);
        c.setSaldoInicial(req.saldoInicial);
        c.setEstado(req.estado);
        c.setClienteUuid(req.clienteUuid);
        repo.save(c);

        // Outbox
        OutboxEvent evt = new OutboxEvent();
        evt.setAggregateType("cuenta");
        evt.setAggregateId(c.getNumeroCuenta());
        evt.setEventType("CuentaAbierta");
        evt.setPayload(Map.of(
                "numeroCuenta", c.getNumeroCuenta(),
                "clienteUuid",  c.getClienteUuid().toString(),
                "tipoCuenta",   c.getTipoCuenta()
        ));
        outboxRepo.save(evt);

        return toDto(c);
    }

    public List<CuentaDto> list() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public CuentaDto getByNumero(String numero) {
        Cuenta c = repo.findByNumeroCuenta(numero).orElseThrow(() -> new EntityNotFoundException("Cuenta no encontrada"));
        return toDto(c);
    }

    @Transactional
    public void deleteByNumero(String numero) {
        Cuenta c = repo.findByNumeroCuenta(numero).orElseThrow(() -> new EntityNotFoundException("Cuenta no encontrada"));
        repo.delete(c);
    }

    private CuentaDto toDto(Cuenta c) {
        CuentaDto dto = new CuentaDto();
        dto.id = c.getId();
        dto.numeroCuenta = c.getNumeroCuenta();
        dto.tipoCuenta = c.getTipoCuenta();
        dto.saldoInicial = c.getSaldoInicial();
        dto.estado = c.getEstado();
        dto.clienteUuid = c.getClienteUuid();
        return dto;
    }
}


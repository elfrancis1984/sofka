package com.sofka.accounts.api;

import com.sofka.accounts.api.dto.CuentaDto;
import com.sofka.accounts.api.dto.CreateCuentaRequest;
import com.sofka.accounts.service.CuentaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/cuentas")
public class CuentasController {
    private final CuentaService service;
    public CuentasController(CuentaService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<CuentaDto> create(@Valid @RequestBody CreateCuentaRequest req) {
        CuentaDto dto = service.create(req);
        return ResponseEntity.created(URI.create("/api/cuentas/" + dto.numeroCuenta)).body(dto);
    }

    @GetMapping
    public List<CuentaDto> list() { return service.list(); }

    @GetMapping("/{numero}")
    public CuentaDto get(@PathVariable String numero) { return service.getByNumero(numero); }

    @DeleteMapping("/{numero}")
    public ResponseEntity<Void> delete(@PathVariable String numero) {
        service.deleteByNumero(numero);
        return ResponseEntity.noContent().build();
    }
}


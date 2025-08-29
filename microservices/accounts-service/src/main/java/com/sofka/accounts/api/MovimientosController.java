package com.sofka.accounts.api;

import com.sofka.accounts.api.dto.CreateMovimientoRequest;
import com.sofka.accounts.api.dto.MovimientoDto;
import com.sofka.accounts.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movimientos")
public class MovimientosController {
    private final MovimientoService service;

    public MovimientosController(MovimientoService service) { this.service = service; }

    @PostMapping
    public MovimientoDto crear(@Valid @RequestBody CreateMovimientoRequest req) {
        return service.crearMovimiento(req);
    }
}
package com.sofka.accounts.api;

import com.sofka.accounts.api.dto.ReporteDto;
import com.sofka.accounts.service.ReporteService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reportes")
public class ReportesController {
    private final ReporteService service;

    public ReportesController(ReporteService service) {
        this.service = service;
    }

    @GetMapping
    public ReporteDto reporte(@RequestParam("cliente") UUID clienteUuid,
                              @RequestParam("desde") String desde,
                              @RequestParam("hasta") String hasta) {
        return service.generar(clienteUuid, desde, hasta);
    }
}


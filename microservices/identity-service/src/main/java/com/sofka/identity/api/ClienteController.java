package com.sofka.identity.api;

import com.sofka.identity.api.dto.CreateClienteRequest;
import com.sofka.identity.api.dto.ClienteDto;
import com.sofka.identity.api.dto.UpdateClienteRequest;
import com.sofka.identity.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ClienteDto> create(@Valid @RequestBody CreateClienteRequest req) {
        ClienteDto created = service.create(req);
        return ResponseEntity.created(URI.create("/api/clientes/" + created.id)).body(created);
    }

    @GetMapping
    public List<ClienteDto> list() { return service.list(); }

    @GetMapping("/{id}")
    public ClienteDto get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public ClienteDto update(@PathVariable Long id, @RequestBody UpdateClienteRequest req) { return service.update(id, req); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}


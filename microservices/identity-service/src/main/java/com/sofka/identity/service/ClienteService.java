package com.sofka.identity.service;

import com.sofka.identity.api.dto.CreateClienteRequest;
import com.sofka.identity.api.dto.ClienteDto;
import com.sofka.identity.api.dto.PersonaDto;
import com.sofka.identity.api.dto.UpdateClienteRequest;
import com.sofka.identity.domain.Cliente;
import com.sofka.identity.domain.Persona;
import com.sofka.identity.repository.ClienteRepository;
import com.sofka.identity.repository.PersonaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepo;
    private final PersonaRepository personaRepo;

    public ClienteService(ClienteRepository clienteRepo, PersonaRepository personaRepo) {
        this.clienteRepo = clienteRepo;
        this.personaRepo = personaRepo;
    }

    @Transactional
    public ClienteDto create(CreateClienteRequest req) {
        Persona p = new Persona();
        p.setNombre(req.persona.nombre);
        p.setGenero(req.persona.genero);
        p.setEdad(req.persona.edad);
        p.setIdentificacion(req.persona.identificacion);
        p.setDireccion(req.persona.direccion);
        p.setTelefono(req.persona.telefono);
        personaRepo.save(p);

        Cliente c = new Cliente();
        c.setPersona(p);
        c.setContrasena(hash(req.contrasena));
        c.setEstado(req.estado != null ? req.estado : Boolean.TRUE);
        clienteRepo.save(c);

        return toDto(c);
    }

    public List<ClienteDto> list() {
        return clienteRepo.findAll().stream().map(this::toDto).toList();
    }

    public ClienteDto get(Long id) {
        return toDto(clienteRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado")));
    }

    @Transactional
    public ClienteDto update(Long id, UpdateClienteRequest req) {
        Cliente c = clienteRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado"));
        if (req.estado != null) c.setEstado(req.estado);
        return toDto(c);
    }

    @Transactional
    public void delete(Long id) {
        clienteRepo.deleteById(id);
    }

    private String hash(String s) {
        // Simple SHA-256 (demo only, not for prod auth)
        try {
            var md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private ClienteDto toDto(Cliente c) {
        ClienteDto dto = new ClienteDto();
        dto.id = c.getId();
        dto.clienteUuid = c.getClienteUuid();
        dto.estado = c.getEstado();
        dto.persona = new PersonaDto();
        dto.persona.id = c.getPersona().getId();
        dto.persona.nombre = c.getPersona().getNombre();
        dto.persona.genero = c.getPersona().getGenero();
        dto.persona.edad = c.getPersona().getEdad();
        dto.persona.identificacion = c.getPersona().getIdentificacion();
        dto.persona.direccion = c.getPersona().getDireccion();
        dto.persona.telefono = c.getPersona().getTelefono();
        return dto;
    }
}

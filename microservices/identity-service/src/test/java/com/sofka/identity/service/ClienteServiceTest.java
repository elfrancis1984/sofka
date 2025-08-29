package com.sofka.identity.service;

import com.sofka.identity.api.dto.CreateClienteRequest;
import com.sofka.identity.api.dto.CreateClienteRequest.PersonaRequest;
import com.sofka.identity.domain.Cliente;
import com.sofka.identity.domain.Persona;
import com.sofka.identity.repository.ClienteRepository;
import com.sofka.identity.repository.PersonaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ClienteServiceTest {

    private ClienteRepository clienteRepo;
    private PersonaRepository personaRepo;
    private ClienteService service;

    @BeforeEach
    void setUp() {
        clienteRepo = mock(ClienteRepository.class);
        personaRepo = mock(PersonaRepository.class);
        service = new ClienteService(clienteRepo, personaRepo);
    }

    @Test
    void create_cliente_persiste_persona_y_cliente_y_hash_password() {
        CreateClienteRequest req = new CreateClienteRequest();
        PersonaRequest pr = new PersonaRequest();
        pr.nombre = "Jose Lema";
        pr.genero = "MASCULINO";
        pr.edad = 40;
        pr.identificacion = "ID-JL-001";
        pr.direccion = "Otavalo";
        pr.telefono = "098";
        req.persona = pr;
        req.contrasena = "1234";
        req.estado = Boolean.TRUE;

        when(personaRepo.save(any(Persona.class))).thenAnswer(inv -> {
            Persona p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(clienteRepo.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(10L);
            c.setClienteUuid(UUID.randomUUID());
            return c;
        });

        var dto = service.create(req);

        assertNotNull(dto);
        assertEquals(10L, dto.id);
        assertNotNull(dto.clienteUuid);
        assertTrue(dto.estado);
        assertEquals("Jose Lema", dto.persona.nombre);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepo).save(captor.capture());
        assertNotEquals("1234", captor.getValue().getContrasena());  // se hashéo
        assertEquals(64, captor.getValue().getContrasena().length()); // SHA-256 hex
    }

    @Test
    void list_devuelve_lista_vacia_si_no_hay_clientes() {
        when(clienteRepo.findAll()).thenReturn(List.of());
        var result = service.list();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}

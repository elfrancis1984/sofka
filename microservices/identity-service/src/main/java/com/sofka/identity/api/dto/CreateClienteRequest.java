package com.sofka.identity.api.dto;

import jakarta.validation.constraints.*;

public class CreateClienteRequest {
    @NotNull public PersonaRequest persona;
    @NotBlank public String contrasena;
    public Boolean estado = Boolean.TRUE;

    public static class PersonaRequest {
        @NotBlank public String nombre;
        public String genero;
        @Min(0) public Integer edad;
        @NotBlank public String identificacion;
        public String direccion;
        public String telefono;
    }
}

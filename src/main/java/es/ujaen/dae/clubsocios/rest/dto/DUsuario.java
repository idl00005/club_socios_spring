package es.ujaen.dae.clubsocios.rest.dto;

import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DUsuario (
        String nombre,
        String apellidos,
        String email,
        String telefono,
        String password,
        boolean rol,
        boolean cuotaPagada
) {}

package es.ujaen.dae.clubsocios.rest.dto;

public record DUsuario (
        String nombre,
        String apellidos,
        String email,
        String telefono,
        String password,
        boolean rol,
        boolean cuotaPagada
) {}

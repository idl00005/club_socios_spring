package es.ujaen.dae.clubsocios.rest.dto;
import java.time.LocalDateTime;

public record DSolicitud (
    long id,
    int nAcompaniantes,
    LocalDateTime fechaSolicitud,
    int plazasConcedidas,
    DUsuario solicitante,
    DActividad actividad
) {}

package es.ujaen.dae.clubsocios.rest.dto;

import jakarta.persistence.Version;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record DActividad (
    long id,
    String titulo,
    String descripcion,
    int precio,
    int temporada,
    int plazasDisponibles,
    LocalDate fechaCelebracion,
    LocalDate fechaIniInscripcion,
    LocalDate fechaFinInscripcion
) {}

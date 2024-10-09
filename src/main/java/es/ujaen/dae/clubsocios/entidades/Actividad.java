package es.ujaen.dae.clubsocios.entidades;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Actividad {
    @PositiveOrZero
    private long id;

    @NotEmpty
    private String titulo;

    private String descripcion;
    @PositiveOrZero
    private int precio;
    @Positive
    private int temporada;

    @PositiveOrZero
    private int plazasDisponibles;

    @Future
    private LocalDate fechaCelebracion;

    @FutureOrPresent
    private LocalDate fechaIniInscripcion;

    @Future
    private LocalDate fechaFinInscripcion;
    private Map<Long,Solicitud> solicitudes;

    public Actividad(long id, String titulo, String descripcion, int precio, int temporada, int plazasDisponibles,
            LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.temporada = temporada;
        this.plazasDisponibles = plazasDisponibles;
        this.fechaCelebracion = fechaCelebracion;
        this.fechaIniInscripcion = fechaIniInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
        this.solicitudes = new HashMap<>();
    }

    public Solicitud crearSolicitud(int nAcompaniantes, Usuario solicitante){
        Solicitud newSolicitud = new Solicitud(nAcompaniantes, solicitante, this);
        solicitudes.put(newSolicitud.getId(),newSolicitud);
        return newSolicitud;
    }

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public int getTemporada() {
        return temporada;
    }

    public void setTemporada(int temporada) {
        this.temporada = temporada;
    }

    public int getPlazasDisponibles() {
        return plazasDisponibles;
    }

    public void setPlazasDisponibles(int plazasDisponibles) {
        this.plazasDisponibles = plazasDisponibles;
    }

    public LocalDate getFechaCelebracion() {
        return fechaCelebracion;
    }

    public void setFechaCelebracion(LocalDate fechaCelebracion) {
        this.fechaCelebracion = fechaCelebracion;
    }

    public LocalDate getFechaIniInscripcion() {
        return fechaIniInscripcion;
    }

    public void setFechaIniInscripcion(LocalDate fechaIniInscripcion) {
        this.fechaIniInscripcion = fechaIniInscripcion;
    }

    public LocalDate getFechaFinInscripcion() {
        return fechaFinInscripcion;
    }

    public void setFechaFinInscripcion(LocalDate fechaFinInscripcion) {
        this.fechaFinInscripcion = fechaFinInscripcion;
    }

    public ArrayList<Solicitud> getSolicitudes() {
        return solicitudes.values().stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}

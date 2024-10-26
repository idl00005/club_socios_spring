package es.ujaen.dae.clubsocios.entidades;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @OneToMany
    private List<Solicitud> solicitudes = new ArrayList<>();

    public Actividad(String titulo, String descripcion, int precio, int temporada, int plazasDisponibles,
                     LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.temporada = temporada;
        this.plazasDisponibles = plazasDisponibles;
        this.fechaCelebracion = fechaCelebracion;
        this.fechaIniInscripcion = fechaIniInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
    }

    public Actividad() {
        // Constructor vacío requerido por JPA
    }

    public Solicitud crearSolicitud(int nAcompaniantes, Usuario solicitante){
        Solicitud newSolicitud = new Solicitud(nAcompaniantes, solicitante, this);
        solicitudes.add(newSolicitud);
        return newSolicitud;
    }

    public void aniadirSolicitud(Solicitud solicitud){
        solicitudes.add(solicitud);
    }

    public void eliminarSolicitud(Solicitud solicitud) {
        solicitudes.remove(solicitud);
    }

    public boolean esValida() {
        return fechaIniInscripcion.isBefore(fechaFinInscripcion) && fechaCelebracion.isAfter(fechaFinInscripcion);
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

    public List<Solicitud> getSolicitudes() {
        return new ArrayList<>(solicitudes);
    }

    public List<Solicitud> getSolicitudesPorUsuario(Usuario usuario) {
        return solicitudes.stream()
                .filter(solicitud -> solicitud.getSolicitante().equals(usuario))
                .collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Actividad actividad = (Actividad) o;
        return id == actividad.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
